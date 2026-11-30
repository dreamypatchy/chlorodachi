package com.stupid.chlorodachi.ui.deviceControl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.stupid.chlorodachi.data.Datasource
import com.stupid.chlorodachi.model.Device
import com.stupid.chlorodachi.ui.device.toUiModel
import com.stupid.chlorodachi.ui.device.toUiModels
import com.stupid.chlorodachi.ui.devices.toUiModels
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DeviceControlViewModel(
    private val datasource: Datasource
) : ViewModel() {
    private val _uiState = MutableStateFlow(DeviceControlUiState())
    val uiState: StateFlow<DeviceControlUiState> = _uiState.asStateFlow()

    init {
        loadDevices()
    }

    private fun loadDevices() {
        viewModelScope.launch {
            val (devices, _) = withContext(Dispatchers.Default) {
                val zones = datasource.loadDemoZones()
                datasource.loadDemoDevices().toUiModels(zones) to
                        datasource.loadDemoAutomations().toUiModels(zones)
            }
            _uiState.update {
                it.copy(isLoading = false, devices = devices)
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { DeviceControlViewModel(Datasource()) }
        }
    }
}