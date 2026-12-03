package com.stupid.chlorodachi.ui.history

import com.stupid.chlorodachi.model.Metric
import com.stupid.chlorodachi.model.EventLevel
import com.stupid.chlorodachi.ui.device.DeviceUiModel

data class EventUiModel(
    val id: String,
    val level: EventLevel,
    val time: Int,
    val zoneName: String,
    val device: DeviceUiModel,
    val metric: Metric?,
    val value: Double?,
    val state: String?
)
