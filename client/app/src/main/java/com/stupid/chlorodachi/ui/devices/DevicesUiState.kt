package com.stupid.chlorodachi.ui.devices

import com.stupid.chlorodachi.ui.device.DeviceUiModel

data class DevicesUiState(
    val isLoading: Boolean = true,
    val devices: List<DeviceUiModel> = emptyList(),
    val automations: List<AutomationUiModel> = emptyList()
)
