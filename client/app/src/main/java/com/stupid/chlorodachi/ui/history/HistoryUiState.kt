package com.stupid.chlorodachi.ui.history

data class HistoryUiState(
    val isLoading: Boolean = true,
    val events: List<EventUiModel> = emptyList()
)
