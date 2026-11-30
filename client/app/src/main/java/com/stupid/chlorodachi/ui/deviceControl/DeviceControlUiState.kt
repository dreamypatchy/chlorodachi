package com.stupid.chlorodachi.ui.deviceControl

import com.stupid.chlorodachi.ui.device.DeviceUiModel

data class DeviceControlUiState(
    val isLoading: Boolean = true,
    val devices: List<DeviceUiModel> = emptyList()
    )
