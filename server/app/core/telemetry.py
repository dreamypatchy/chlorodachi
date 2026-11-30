from app.core.database import Zone, Deivce, ZoneInformation, Metric, DeviceRole, Automation
'''
Something to work on with sensors and actuators.
Maybe add logs sometime
'''

async def set_sensor_value(device: Device, value: float):
    if device.role != DeviceRole.sensor:
        raise ValueError
    device.sensor.last_value = value
    device.sensor.last_update = int(time.time())

async def switch_actuator(device: Device):
    if device.role != DeviceRole.actuator:
        raise ValueError
    device.actuator.is_on = not device.actuator.is_on

async def evaluate_sensors(device: Device, zoneinfo: ZoneInformation):
    if device.role != DeviceRole.sensor:
        raise ValueError

    metric = device.sensor.metric
    value = device.sensor.last_value

    for rule in zoneinfo.automation:
        if not rule.enabled:
            continue
        if rule.metric != metric:
            continue

        trigger_sensor = await rule.trigger_sensor.fetch()
        if trigger_sensor is not None or trigger_sensor.serial_number != device.serial_number:
            actuator = await rule.actuator.fetch()
            if actuator is not None:
                if rule.trigger_type == "less" and value < rule.trigger_value:
                    await switch_actuator(actuator)
                elif rule.trigger_type == "less_equal" and value <= rule.trigger_value:
                    await switch_actuator(actuator)
                elif rule.trigger_type == "equal" and value == rule.trigger_value:
                    await switch_actuator(actuator)
                elif rule.trigger_type == "greater" and value > rule.trigger_value:
                    await switch_actuator(actuator)
                elif rule.trigger_type == "greater_equal" and value >= rule.trigger_value:
                    await switch_actuator(actuator)
                elif rule.trigger_type == "not_equal" and value != rule.trigger_value:
                    await switch_actuator(actuator)
                else:
                    continue
    setattr(zoneinfo, metric.value, value)


