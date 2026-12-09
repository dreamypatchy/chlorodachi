import json
import math
from bson.errors import InvalidId
from pymongo import AsyncMongoClient
from pymongo.errors import DuplicateKeyError, ServerSelectionTimeoutError
from beanie import init_beanie, PydanticObjectId
from pydantic import TypeAdapter, ValidationError

from app.core.config import settings
from app.schemas.models import *
from app.core.security import verify_password, hash_password

from app.core.exceptions import *

'''
Something for the DB, not sure for now

All of the database queries and updates should be handled here.
'''

async def init_db():
    global client
    client = AsyncMongoClient(settings.mongodb_uri, serverSelectionTimeoutMS=5000)
    db = client[settings.mongodb_name]
    max_attempts = 5 
    for attempt in range (1, max_attempts):
        try:
            await init_beanie(database=db, document_models=[User, Device, Session, UnregisteredDevices, Event])
            break
        except ServerSelectionTimeoutError:
            print(f"DB initialization failed. Attempt: {attempt}/{max_attempts}. Trying again.")
            if attempt == max_attempts:
                print(f"Connection with {settings.mongodb_name} not established.")
                break

async def close_db():
    if client:
        client.close() 

async def get_user_id(username: str):
    fi_user = await find_user(username)
    if fi_user:
        return str(fi_user.id)
    raise UserDoesntExists

'''
Creating parts of the database
'''
async def create_scratch_user(username: str, password: str):
    fi_user = await find_user(username)
    if not fi_user:
        user = User(username=username, password=hash_password(password))
        try:
            await user.insert()
            return user
        except DuplicateKeyError as exc:
            raise UserAlreadyExists from exc
        except Exception as exc:
            raise UserCreationError from exc
    else:
        raise UserAlreadyExists

async def create_scratch_greenhouse(username: str, greenhouse_name: str, w: float, h: float):
    fi_user = await find_user(username)
    if fi_user:
        try:
            greenhouse = Greenhouse(name = greenhouse_name, w = w, h = h)
            await fi_user.set({User.greenhouse: greenhouse})
            await fi_user.save()
        except:
            raise GreenhouseCreationError
    else:
        raise UserDoesntExists

async def create_scratch_zone(username: str, x: float, y: float, h: float, w: float):
    fi_user = await find_user(username)
    if fi_user:
        try:
            zone = Zone(x = x, y = y, h = h, w = w)
            await fi_user.set({User.greenhouse.zones: zone})
        except:
            raise ZoneCreationError
    else:
        raise UserDoesntExists

async def create_scratch_device(serial: str, role: str):
    fi_device = await find_device(serial=serial)
    if not fi_device:
        try:
            if role == DeviceRole.sensor:
                role = DeviceRole.sensor
            elif role == DeviceRole.actuator:
                role = DeviceRole.actuator

            device = Device(serial_number=serial, role=role)

            await device.insert()
        except:
            raise DeviceCreationError
    else:
        raise DeviceAlreadyExists

async def put_unregistered(serial_number: str):
    if not UnregisteredDevices.find_one({"serial_number": serial_number}):
        device = UnregisteredDevices(serial_number=serial_number)
        device.insert()
    else:
        raise DeviceAlreadyExists

'''
Configuring parts of the database
'''

async def change_zoneinfo_values(attr: str, new_value, zone_id: str):
    target_id = PydanticObjectId(zone_id)
    user = await User.find_one({"greenhouse.zones.id": target_id})

    if not user:
        raise UserDoesntExists

    zone = next((z for z in user.greenhouse.zones if z.id == target_id), None)

    if not zone:
        raise ZoneNotFound
    
    if not zone.zone_information:
        raise NotFound

    field = ZoneInformation.model_fields.get(attr)
    if field is None:
        raise AttributeError

    if attr in {"zone_range", "automations"} and isinstance(new_value, str):
        try:
            new_value = json.loads(new_value)
        except json.JSONDecodeError:
            raise AttributeError

    try:
        new_value = TypeAdapter(field.annotation).validate_python(new_value)
    except ValidationError:
        raise AttributeError

    setattr(zone.zone_information, attr, new_value)
    await user.save()

async def change_device_values(attr: str, new_value, device_serial: str) -> Device:
    fi_device = await find_device(device_serial)

    if not fi_device:
        raise DeviceNotFound

    field = Device.model_fields.get(attr)
    if field is None:
        raise AttributeError

    if attr in {"sensor", "actuator"}:
        raise CantBeDone

    try:
        new_value = TypeAdapter(field.annotation).validate_python(new_value)
    except ValidationError:
        raise AttributeError

    return await _update_device_control(fi_device, {attr: new_value})

async def _update_device_control(device: Device, fields: dict[str, object]) -> Device:
    result = await Device.get_pymongo_collection().update_one(
        {"_id": device.id},
        {"$set": fields},
    )
    if result.matched_count != 1:
        raise DeviceNotFound

    updated_device = await find_device(device.serial_number)
    if not updated_device:
        raise DeviceNotFound
    await _sync_embedded_device_copies(updated_device, fields)
    return updated_device

async def _sync_embedded_device_copies(
    device: Device,
    fields: dict[str, object],
) -> None:
    users = await User.find(
        {
            "$or": [
                {"greenhouse.zones.devices.serial_number": device.serial_number},
                {
                    "greenhouse.zones.zone_information.automations."
                    "trigger_sensor.serial_number": device.serial_number
                },
                {
                    "greenhouse.zones.zone_information.automations."
                    "actuator.serial_number": device.serial_number
                },
            ]
        }
    ).to_list()

    for user in users:
        if user.greenhouse is None:
            continue

        updated = False
        for zone in user.greenhouse.zones:
            snapshots = list(zone.devices)
            for automation in zone.zone_information.automations:
                snapshots.extend((automation.trigger_sensor, automation.actuator))

            for snapshot in snapshots:
                if (
                    isinstance(snapshot, Device)
                    and snapshot.serial_number == device.serial_number
                ):
                    for field in fields:
                        setattr(snapshot, field, getattr(device, field))
                    updated = True

        if updated:
            await user.save()

async def change_device_state(device_serial: str, is_on: bool):
    fi_device = await find_device(device_serial)

    if not fi_device:
        raise DeviceNotFound

    if fi_device.role == DeviceRole.sensor:
        return await _update_device_control(fi_device, {"is_activated": is_on})
    elif fi_device.role == DeviceRole.actuator:
        actuator = fi_device.actuator or ActuatorConfig()
        actuator.action_type = "switch"
        actuator.is_on = is_on
        return await _update_device_control(
            fi_device,
            {"actuator": actuator.model_dump()},
        )
    else:
        raise CantBeDone

async def change_device_level(device_serial: str, level: float):
    fi_device = await find_device(device_serial)

    if not fi_device:
        raise DeviceNotFound

    if fi_device.role != DeviceRole.actuator:
        raise CantBeDone

    level = float(level)
    if not math.isfinite(level):
        raise AttributeError

    if fi_device.actuator is None:
        fi_device.actuator = ActuatorConfig(action_type="level")
    fi_device.actuator.action_type = "level"
    fi_device.actuator.level = level
    fi_device.actuator.is_on = level != 0

    return await _update_device_control(
        fi_device,
        {"actuator": fi_device.actuator.model_dump()},
    )

async def link_device_zone(zone_id: str, device_serial: str):
    device = await Device.find_one({"serial_number": device_serial})
    if not device:
        raise DeviceNotFound()

    target_id = PydanticObjectId(zone_id)

    user = await User.find_one({"greenhouse.zones.id": PydanticObjectId(target_id)})
    
    if not user:
        raise UserDoesntExists("User for this zone doesn't exists")

    zone = next((z for z in user.greenhouse.zones if z.id == target_id), None)

    if not zone:
        raise ZoneNotFound("Zone was not found")

    if not zone.devices:
        zone.devices = []

    zone.devices.append(device)
    await user.save()

'''
Queries
'''
async def find_events():
    found_events = await Event.find_all().to_list()
    return found_events

async def find_user(name: str, *, fetch_links: bool = False):
    found_user = await User.find_one({"username": name}, fetch_links=fetch_links)
    if found_user:
        return found_user
    else:
        return None

async def find_user_by_id(user_id: str, *, fetch_links: bool = False):
    try:
        user_id = PydanticObjectId(user_id)
    except (InvalidId, TypeError, ValueError):
        return None
    return await User.get(user_id, fetch_links=fetch_links)

async def find_device(serial: str):
    found_device = await Device.find_one({"serial_number": serial})
    if found_device:
        return found_device
    else:
        return None

async def find_session(sid: str):
    found_session = await Session.find_one({"_id": sid})
    if found_session:
        return found_session
    else:
        return None

async def get_unregistered():
    device_list = []
    for device in await UnregisteredDevices.serial_number.find_one({}):
        device_list.append(device)
    
    return device_list

async def find_zone(zone_id: str):
    user = await User.find_one({"greenhouse.zones.id": PydanticObjectId(zone_id)})

    if user:
        fi_zone = next((z for z in user.greenhouse.zones if z.id == PydanticObjectId(zone_id)), None)
        return fi_zone
    else:
        return None

async def find_automations(zone_id: str):
    fi_zone = await find_zone(username=username, zone_id=zone_id)
    
    return fi_zone.zoneinformation.automations

'''
Deletions
'''

async def delete_user(name: str):
    user = await find_user(name)
    if user:
        try:
            await user.delete()
        except: 
            raise NotDeleted

    else:
        raise UserAlreadyExists



'''
Rta 6 test queries

Mostly deprecated
'''

async def create_test_user():
    fi_user = await find_user("test")
    if not fi_user["user"]:
        try:
            test_zoneranges = ZoneRange(maxhumidity = 85, minhumidity = 40, maxtemperature = 40, mintemperature = 14.5, maxmoisture = 90, minmoisture = 60, maxilluminance = 8000, minilluminance = 80000)
            test_zoneinformation = ZoneInformation(plant = "potaTOES", temperature = 36.6, humidity = 60.0, moisture = 85.5, illuminance = 14000, ranges = test_zoneranges)
            test_zones = Zone(x = 1, y = 1, h = 1, w = 1, zoneinformation = test_zoneinformation)
            test_greenhouse = Greenhouse(name = "test_greenhouse", w = 1, h = 1, zones = [test_zones])
            test_user = User(username = "test", password = hash_password("123123"), greenhouse = test_greenhouse)
            await test_user.insert()

            return {"Succes": "User created succesfuly"}

        except:
            raise UserCreationError
    else:
        raise UserAlreadyExists

async def create_test_device(serial: str, name: str = None):
    try:
        test_device = Device(serial_number = serial, name = name)
        await test_device.insert()
    except:
        raise DeviceCreationError
    

