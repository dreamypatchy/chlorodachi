package com.stupid.chlorodachi.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stupid.chlorodachi.data.ChlorodachiRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class LoginViewModel(
    private val repository: ChlorodachiRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onServerAddressChange(value: String) = _uiState.update {
        it.copy(serverAddress = value, isConnected = false, connectionError = null)
    }
    fun onUsernameChange(value: String) = _uiState.update { it.copy(username = value) }
    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value) }

    fun onConnectClick() {
        if (_uiState.value.isConnecting) return

        viewModelScope.launch {
            val serverAddress = _uiState.value.serverAddress.trim()
            val username = _uiState.value.username.trim()
            _uiState.update {
                it.copy(isConnecting = true, isConnected = false, connectionError = null)
            }

            try {
                repository.connect(serverAddress, username)
                _uiState.update {
                    it.copy(isConnecting = false, isConnected = true)
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: IOException) {
                _uiState.update {
                    it.copy(
                        isConnecting = false,
                        connectionError = exception.message ?: "Неудачный сетевой запрос"
                    )
                }
            } catch (exception: HttpException) {
                _uiState.update {
                    it.copy(
                        isConnecting = false,
                        connectionError = "HTTP ${exception.code()}: ${exception.message()}"
                    )
                }
            } catch (exception: IllegalArgumentException) {
                _uiState.update {
                    it.copy(
                        isConnecting = false,
                        connectionError = exception.message ?: "Недопустимый адрес сервера"
                    )
                }
            }
        }
    }
}