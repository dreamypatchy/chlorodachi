from typing import List, Literal
from enum import Enum
from beanie import Document, PydanticObjectId, Link
from pydantic import BaseModel, Field
from datetime import datetime

'''
Users is a document model that has one greenhouse in it, 
greenhouse contains multiple zones, zones contain information, 
informations is constantly changed.

Device is also document model that is linked to one particular zone.

There's also acceptable ranges for automatization purposes.

Dimensional values are used for the greenhouse canvas inside the mobile app.

Maybe separating schemas and functions in different files.
UPD: the're separated

TODO: 
+ functions that work with schemas
+ working information schema
- information change functions 
+ schemas connection with API
- acceptable ranges for autmoatization
'''


class TriggerType(str, Enum):
    less = "less"
    less_equal = "less_equal"
    equal = "equal"
    greater = "greater"
    greater_equal = "greater_equal"
    not_equal = "not_equal"

class Metric(str, Enum):
    temperature = "temperature"
    humidity = "humidity"
    moisture = "moisture"
    illuminance = "illuminance"

class DeviceRole(str, Enum):
    sensor = "sensor"
    actuator = "actuator"

class EventLevel(str, Enum):
    info = "info"
    error = "error"

class DeviceType(str, Enum):
    irrigation = "irrigation"
    termostat = "termostat"
    lamp = "lamp"
    humidifier = "humidifier"
    controller = "controller"

class UnregisteredDevices(Document):
    serial_number: str

class Event(Document):
    level: EventLevel
    time: int
    zone_id: PydanticObjectId
    device_serial: str
    value: float | None = None
    state: str

class Session(Document):
    id: str
    user_id: str
    is_revoked: bool = False
    created_at: int
    expires_at: int

class SensorConfig(BaseModel):
    metric: Metric
    last_value: float | None = None
    last_update: int | None = None

class ActuatorConfig(BaseModel):
    action_type: Literal["switch", "level"] = "switch"
    is_on: bool = False
    level: float = 0.0

class Device(Document):
    serial_number: str = Field(..., unique = True)
    name: str | None = None
    role: DeviceRole
    device_type: DeviceType | None = None
    is_activated: bool = False
    activation_date: int | None = None

    sensor: SensorConfig | None = None
    actuator: ActuatorConfig | None = None

    class Settings:
        name = "Device"

class Automation(BaseModel):
    name: str | None = None
    enabled: bool = True
    metric: Metric

    trigger_sensor: Link[Device]
    actuator: Link[Device] 

    trigger_value: float | None = None
    trigger_type: TriggerType | None = None
    target_value: float | None = None

    last_triggered: int | None = None 

class ZoneRange(BaseModel):
    max_humidity: float | None = None
    min_humidity: float | None = None
    max_temperature: float | None = None
    min_temperature: float | None = None
    max_moisture: float | None = None
    min_moisture: float | None = None
    max_illuminance: float | None = None
    min_illuminance: float | None = None

class ZoneInformation(BaseModel):
    plant: str | None = None
    temperature: float = 0.0
    humidity: float = 0.0
    moisture: float = 0.0
    illuminance: float = 0.0
    zone_range: ZoneRange | None = None
    automations: List[Automation] = Field(default_factory=list)

class Zone(BaseModel):
    id: PydanticObjectId = Field(default_factory=PydanticObjectId)
    name: str | None = None
    x: float
    y: float
    h: float
    w: float

    devices: list[Link[Device]] = Field(default_factory=list)
    zone_information: ZoneInformation = Field(default_factory=ZoneInformation)

class Greenhouse(BaseModel):
    name: str
    w: float
    h: float
    zones: List[Zone] = Field(default_factory=list)

class User(Document):
    username: str
    password: str
    greenhouse: Greenhouse | None = None

    class Settings:
        name = "User"        


#TODO rest of the functions. NO MORE