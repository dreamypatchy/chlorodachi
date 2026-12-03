package com.stupid.chlorodachi.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stupid.chlorodachi.data.ChlorodachiRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.update

class HistoryViewModel(
    private val repository: ChlorodachiRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                repository.greenhouse.filterNotNull(),
                repository.events
            ) { greenhouse, events ->
                greenhouse.zones to events
            }.collectLatest { (zones, events) ->
                val eventUiModels = withContext(Dispatchers.Default) {
                    events.toUiModels(zones)
                }
                _uiState.update {
                    it.copy(isLoading = false, events = eventUiModels)
                }
            }
        }
    }
}