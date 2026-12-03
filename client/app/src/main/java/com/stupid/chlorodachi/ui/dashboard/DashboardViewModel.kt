package com.stupid.chlorodachi.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stupid.chlorodachi.data.ChlorodachiRepository
import com.stupid.chlorodachi.model.Zone
import com.stupid.chlorodachi.ui.zone.toUiModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.update

class DashboardViewModel(
    private val repository: ChlorodachiRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.greenhouse.filterNotNull().collectLatest { greenhouse ->
                val zones = withContext(Dispatchers.Default) {
                    greenhouse.zones.map(Zone::toUiModel)
                }
                _uiState.update { it.copy(isLoading = false, zones = zones) }
            }
        }
    }
}