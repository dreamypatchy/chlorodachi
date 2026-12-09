package com.stupid.chlorodachi.data

import com.stupid.chlorodachi.model.ActionType
import com.stupid.chlorodachi.model.ActuatorConfig
import com.stupid.chlorodachi.model.Automation
import com.stupid.chlorodachi.model.Device
import com.stupid.chlorodachi.model.DeviceRole
import com.stupid.chlorodachi.model.Event
import com.stupid.chlorodachi.model.EventLevel
import com.stupid.chlorodachi.model.Greenhouse
import com.stupid.chlorodachi.model.Metric
import com.stupid.chlorodachi.model.SensorConfig
import com.stupid.chlorodachi.model.TriggerType
import com.stupid.chlorodachi.model.Zone
import com.stupid.chlorodachi.model.ZoneInformation
import com.stupid.chlorodachi.model.ZoneRange

fun com.stupid.chlorodachi.network.NetworkEvent.toDomain() = Event(
    id = id,
    level = enumValueOf<EventLevel>(level.uppercase()),
    time = time,
    zoneId = zoneId,
    deviceSerial = deviceSerial,
    value = value,
    state = state
)

fun com.stupid.chlorodachi.network.Greenhouse.toDomain() = Greenhouse(
    name = name,
    w = w,
    h = h,
    zones = zones.map { it.toDomain() }
)

private fun com.stupid.chlorodachi.network.Zone.toDomain() = Zone(
    id = id,
    name = name ?: "Зона",
    x = x,
    y = y,
    w = w,
    h = h,
    devices = devices.map { it.toDomain() },
    zoneInformation = zoneInformation.toDomain()
)

private fun com.stupid.chlorodachi.network.Device.toDomain() = Device(
    serialNumber = serialNumber,
    deviceType = deviceType,
    name = name ?: deviceType ?: serialNumber,
    deviceRole = enumValueOf<DeviceRole>(role.uppercase()),
    activated = isActivated,
    activationDate = activationDate,
    sensorConfig = sensor?.let {
        SensorConfig(
            metric = enumValueOf<Metric>(it.metric.uppercase()),
            lastValue = it.lastValue,
            lastUpdate = it.lastUpdate
        )
    },
    actuatorConfig = actuator?.let {
        ActuatorConfig(
            actionType = enumValueOf<ActionType>(it.actionType.uppercase()),
            enabled = it.isOn,
            level = it.level
        )
    }
)

private fun com.stupid.chlorodachi.network.ZoneInformation.toDomain() = ZoneInformation(
    plant = plant.orEmpty(),
    temperature = temperature,
    humidity = humidity,
    moisture = moisture,
    illuminance = illuminance,
    ranges = zoneRange?.toDomain(),
    automation = automations.map { it.toDomain() }
)

private fun com.stupid.chlorodachi.network.ZoneRange.toDomain() = ZoneRange(
    temperature = minTemperature..maxTemperature,
    humidity = minHumidity..maxHumidity,
    moisture = minMoisture..maxMoisture,
    illuminance = minIlluminance..maxIlluminance
)

private fun com.stupid.chlorodachi.network.Automation.toDomain() = Automation(
    name = name,
    enabled = enabled,
    metric = enumValueOf<Metric>(metric.uppercase()),
    triggerSensor = triggerSensor.toDomain(),
    actuator = actuator.toDomain(),
    triggerType = triggerType?.let { enumValueOf<TriggerType>(it.uppercase()) },
    triggerValue = triggerValue,
    targetValue = targetValue,
    lastRun = lastTriggered
)
