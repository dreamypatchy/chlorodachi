package com.stupid.chlorodachi.ui.history

import com.stupid.chlorodachi.model.Event
import com.stupid.chlorodachi.model.Zone
import com.stupid.chlorodachi.ui.device.DeviceUiModel
import com.stupid.chlorodachi.ui.device.toUiModel

fun Event.toUiModel(zones: List<Zone>): EventUiModel {
    val zoneById = zones.firstOrNull { it.id == zoneId }
    val deviceInZone = zoneById?.devices?.firstOrNull { it.serialNumber == deviceSerial }
    val matchingZoneAndDevice = zones.firstNotNullOfOrNull { zone ->
        zone.devices.firstOrNull { it.serialNumber == deviceSerial }?.let { zone to it }
    }
    val zone = zoneById ?: matchingZoneAndDevice?.first
    val device = deviceInZone ?: matchingZoneAndDevice?.second
    val deviceUiModel = device?.toUiModel(zoneName = zone?.name) ?: DeviceUiModel(
        serialNumber = deviceSerial,
        name = deviceSerial,
        deviceType = null,
        activated = false,
        activationDate = null,
        lastValue = null,
        lastUpdate = null,
        enabled = null,
        level = null,
        zoneName = zone?.name
    )

    return EventUiModel(
        id = id,
        level = level,
        time = time,
        zoneName = zone?.name ?: zoneId,
        device = deviceUiModel,
        metric = device?.sensorConfig?.metric,
        value = value,
        state = state
    )
}

fun List<Event>.toUiModels(zones: List<Zone>): List<EventUiModel> =
    map { it.toUiModel(zones) }
