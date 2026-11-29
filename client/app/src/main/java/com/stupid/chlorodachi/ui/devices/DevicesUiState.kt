package com.stupid.chlorodachi.ui.devices

data class DevicesUiState(
    val isLoading: Boolean = true,
    val devices: List<DeviceUiModel> = emptyList(),
    val automations: List<AutomationUiModel> = emptyList()
)
