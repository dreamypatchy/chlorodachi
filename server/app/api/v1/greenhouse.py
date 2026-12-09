from fastapi import APIRouter, HTTPException, status, Request
from fastapi import Depends
from app.core.auth import require_access_token
from app.core.security import token_decode, token_encode
from app.core.database import find_user, find_user_by_id, find_device, get_unregistered, put_unregistered, find_zone, find_automations, change_zoneinfo_values, change_device_values, change_device_state, change_device_level
from app.core.exceptions import *
import time

from pydantic import BaseModel
from app.schemas.models import Session

'''
Router for the greeenhouse
'''

class PayloadSensos(BaseModel):
    serial_number: str
    value: float
    timestamp: int | None = None

class DeviceStatePayload(BaseModel):
    is_on: bool

class DeviceLevelPayload(BaseModel):
    level: float

router = APIRouter(
    prefix="/api/v1/greenhouse",
    tags=["Greenhouse"],
    dependencies=[Depends(require_access_token)],
)

@router.get("")
async def get_greenhouse(session: Session = Depends(require_access_token)):
    user = await find_user_by_id(session.user_id, fetch_links=True)
    if user is None:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="User not found")
    return {"greenhouse": user.greenhouse}

@router.get("/zones")
async def get_zones(session: Session = Depends(require_access_token)):
    user = await find_user_by_id(session.user_id, fetch_links=True)
    if user is None:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="User not found")
    zones = user.greenhouse.zones if user.greenhouse else []
    return {"zones": zones}

@router.post("/telemetry")
async def get_telemetry(payload: PayloadSensos, request: Request):
    try:
        pass
    except ValueError:
        raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST)


@router.post("/unregistered/post", status_code=status.HTTP_200_OK)
async def post_unregistered_devices(token: str):
    try:
        token = token_decode(token=token)
        serial = token["sub"]
        if token["typ"] == "registration" and token["exp"] > time.time():
            put_unregistered(serial_number=serial_number)
        else:
            raise InvalidOrExpiredToken
    except InvalidOrExpiredToken:
        raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED)
    except DeviceAlreadyExists:
        raise HTTPException(status_code=status.HTTP_409_CONFLICT)

@router.post("/zone/info/change", status_code=status.HTTP_200_OK)
async def set_zoneinfo_attr(attr: str, value, zone_id: str):
    try:
        await change_zoneinfo_values(attr=attr, new_value=value, zone_id=zone_id)
    except AttributeError:
        raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail="Wrong attr")
    except:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND)

@router.post("/device/change", status_code=status.HTTP_200_OK)
async def set_device_values(attr: str, value, device_serial: str):
    try:
        device = await change_device_values(
            attr=attr,
            new_value=value,
            device_serial=device_serial,
        )
    except AttributeError:
        raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail="Wrong attr")
    except:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND)
    return device

@router.post(
    "/device/state",
    status_code=status.HTTP_200_OK,
)
async def set_device_state(payload: DeviceStatePayload, device_serial: str):
    try:
        device = await change_device_state(
            device_serial=device_serial,
            is_on=payload.is_on,
        )
    except DeviceNotFound:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Device not found")
    except CantBeDone:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
        )
    return {
        "serial_number": device.serial_number,
        "is_activated": device.is_activated,
        "actuator": device.actuator.model_dump() if device.actuator else None,
    }

@router.post(
    "/device/level",
    status_code=status.HTTP_200_OK,
)
async def set_device_level(payload: DeviceLevelPayload, device_serial: str):
    try:
        device = await change_device_level(
            device_serial=device_serial,
            level=payload.level,
        )
    except DeviceNotFound:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Device not found")
    except CantBeDone:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
        )
    except AttributeError as exc:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
        ) from exc
    return {
        "serial_number": device.serial_number,
        "actuator": device.actuator.model_dump(),
    }
    
@router.get("/unregistered/get")
async def get_unregistered_devices():
    return {"devices": get_unregistered()}

@router.post("/zone", status_code=status.HTTP_200_OK)
async def get_zone(zone_id: str):
    return await find_zone(zone_id=zone_id)

@router.post("/automations", status_code=status.HTTP_200_OK)
async def get_automations(zone_id: str):
    return await find_automations(zone_id=zone_id)