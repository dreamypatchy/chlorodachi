package com.stupid.chlorodachi.ui.device

import com.stupid.chlorodachi.model.Device
import com.stupid.chlorodachi.model.Zone

fun Device.toUiModel(zoneName: String?): DeviceUiModel {
    return DeviceUiModel(
        serialNumber = serialNumber,
        name = name,
        deviceType = deviceType,
        activated = activated,
        activationDate = activationDate,
        lastValue = sensorConfig?.lastValue,
        lastUpdate = sensorConfig?.lastUpdate,
        metric = sensorConfig?.metric,
        enabled = actuatorConfig?.enabled,
        level = actuatorConfig?.level,
        actionType = actuatorConfig?.actionType,
        zoneName = zoneName
    )
}

fun List<Device>.toUiModels(zones: List<Zone>): List<DeviceUiModel> {
    val zoneBySerial: Map<String, String> = zones
        .flatMap { zone -> zone.devices.map { it.serialNumber to zone.name } }
        .toMap()

    return map { it.toUiModel(zoneName = zoneBySerial[it.serialNumber]) }
}