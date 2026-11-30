package com.stupid.chlorodachi.ui.history

import com.stupid.chlorodachi.model.EventLevel
import com.stupid.chlorodachi.ui.device.DeviceUiModel

data class EventUiModel(
    val level: EventLevel,
    val time: Int,
    val zoneName: String,
    val device: DeviceUiModel,
    val value: Double?,
    val state: String?
)
