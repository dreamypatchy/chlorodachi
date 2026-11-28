package com.stupid.chlorodachi.ui.zones

import com.stupid.chlorodachi.ui.zone.ZoneUiModel

data class ZonesUiState(
    val isLoading: Boolean = true,
    val zones: List<ZoneUiModel> = emptyList()
)