package com.stupid.chlorodachi.ui.devices

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stupid.chlorodachi.data.ChlorodachiRepository
import com.stupid.chlorodachi.ui.device.toUiModels
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.update

class DevicesViewModel(
    private val repository: ChlorodachiRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(DevicesUiState())
    val uiState: StateFlow<DevicesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.greenhouse.filterNotNull().collectLatest { greenhouse ->
                val (devices, automations) = withContext(Dispatchers.Default) {
                    val zones = greenhouse.zones
                    val devices = zones.flatMap { it.devices }.toUiModels(zones)
                    val automations = zones.flatMap { it.zoneInformation?.automation.orEmpty() }
                        .toUiModels(zones)
                    devices to automations
                }
                _uiState.update {
                    it.copy(isLoading = false, devices = devices, automations = automations)
                }
            }
        }
    }
}