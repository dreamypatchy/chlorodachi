package com.stupid.chlorodachi.ui.zone

import com.stupid.chlorodachi.model.Zone
import com.stupid.chlorodachi.model.ZoneInformation

fun Zone.toUiModel() : ZoneUiModel {
    val info = zoneInformation
    return ZoneUiModel(
        id = id,
        name = name,
        gridX = x.toInt(),
        gridY = y.toInt(),
        gridWidth = w.toInt(),
        gridHeight = h.toInt(),
        temperature = info?.temperature,
        humidity = info?.humidity,
        illuminance = info?.illuminance,
        lastUpdate = devices.mapNotNull { it.sensorConfig?.lastUpdate }.maxOrNull(),
        soilStatus = info?.soilStatus() ?: SoilStatus.UNKNOWN,
        needsAttention = info?.hasReadingOutOfRange() ?: false,
        lastSyncedAt = lastSyncedAt
    )
}

private fun ZoneInformation.soilStatus(): SoilStatus {
    val moisture = moisture ?: return SoilStatus.UNKNOWN
    val ranges = ranges ?: return SoilStatus.UNKNOWN
    return when (moisture) {
        in ranges.dryMoisture -> SoilStatus.DRY
        in ranges.wetMoisture -> SoilStatus.WET
        in ranges.moistMoisture -> SoilStatus.MOIST
        else -> SoilStatus.UNKNOWN
    }
}

private fun ZoneInformation.hasReadingOutOfRange(): Boolean {
    val ranges = ranges ?: return false
    return outside(temperature, ranges.temperature) ||
            outside(humidity, ranges.humidity) ||
            outside(moisture, ranges.moisture) ||
            outside(illuminance, ranges.illuminance)
}

private fun outside(value: Double?, range: ClosedFloatingPointRange<Double>) = value != null && value !in range