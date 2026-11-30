package com.stupid.chlorodachi.ui.devices

import com.stupid.chlorodachi.model.Automation
import com.stupid.chlorodachi.model.Zone

fun Automation.toUiModel(zoneName: String?): AutomationUiModel {
    return AutomationUiModel(
        name = name,
        enabled = enabled,
        metric = metric,
        triggerType = triggerType,
        lastRun = lastRun,
        blockedReason = blockedReason,
        zoneName = zoneName
    )
}

fun List<Automation>.toUiModels(zones: List<Zone>): List<AutomationUiModel> {
    val zoneBySerial: Map<String, String> = zones
        .flatMap { zone -> zone.devices.map { it.serialNumber to zone.name } }
        .toMap()

    return map { automation ->
        val zoneName = automation.actuator?.serialNumber?.let(zoneBySerial::get)
            ?: automation.triggerSensor?.serialNumber?.let(zoneBySerial::get)
        automation.toUiModel(zoneName = zoneName)
    }
}