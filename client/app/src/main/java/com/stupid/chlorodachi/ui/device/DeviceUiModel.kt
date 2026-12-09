package com.stupid.chlorodachi.ui.device

import com.stupid.chlorodachi.model.ActionType

data class DeviceUiModel(
    val serialNumber: String,
    val name: String,
    val deviceType: String?,
    val activated: Boolean,
    val activationDate: Int?,
    val lastValue: Double?,
    val lastUpdate: Int?,
    val enabled: Boolean?,
    val level: Double?,
    val actionType: ActionType? = null,
    val zoneName: String? = null
)
