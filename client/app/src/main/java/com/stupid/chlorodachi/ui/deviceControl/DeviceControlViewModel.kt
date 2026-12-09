package com.stupid.chlorodachi.ui.deviceControl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stupid.chlorodachi.data.ChlorodachiRepository
import com.stupid.chlorodachi.ui.device.toUiModels
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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

    fun setDeviceState(deviceSerial: String, isOn: Boolean) {
        runDeviceCommand { repository.setDeviceState(deviceSerial, isOn) }
    }

    fun setDeviceLevel(deviceSerial: String, level: Double) {
        runDeviceCommand { repository.setDeviceLevel(deviceSerial, level) }
    }

    fun clearControlError() {
        _uiState.update { it.copy(controlError = null) }
    }

    private fun runDeviceCommand(command: suspend () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isUpdatingDevice = true, controlError = null) }
            try {
                command()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(controlError = exception.localizedMessage ?: "")
                }
            } finally {
                _uiState.update { it.copy(isUpdatingDevice = false) }
            }
        }
    }
}
