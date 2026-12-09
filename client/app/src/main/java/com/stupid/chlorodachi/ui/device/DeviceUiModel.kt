package com.stupid.chlorodachi.ui.device

import com.stupid.chlorodachi.model.ActionType
import com.stupid.chlorodachi.model.Metric

data class DeviceUiModel(
    val serialNumber: String,
    val name: String,
    val deviceType: String?,
    val activated: Boolean,
    val activationDate: Int?,
    val lastValue: Double?,
    val lastUpdate: Int?,
    val metric: Metric? = null,
    val enabled: Boolean?,
    val level: Double?,
    val actionType: ActionType? = null,
    val zoneName: String? = null
)
