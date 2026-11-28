package com.stupid.chlorodachi.ui.dashboard

import com.stupid.chlorodachi.ui.zone.ZoneUiModel

data class DashboardUiState(
    val isLoading: Boolean = true,
    val zones: List<ZoneUiModel> = emptyList()
)