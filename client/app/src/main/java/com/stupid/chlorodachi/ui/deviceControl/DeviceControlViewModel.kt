package com.stupid.chlorodachi.ui.deviceControl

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

class DeviceControlViewModel(
    private val repository: ChlorodachiRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(DeviceControlUiState())
    val uiState: StateFlow<DeviceControlUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.greenhouse.filterNotNull().collectLatest { greenhouse ->
                val devices = withContext(Dispatchers.Default) {
                    val zones = greenhouse.zones
                    zones.flatMap { it.devices }.toUiModels(zones)
                }
                _uiState.update {
                    it.copy(isLoading = false, devices = devices)
                }
            }
        }
    }
}