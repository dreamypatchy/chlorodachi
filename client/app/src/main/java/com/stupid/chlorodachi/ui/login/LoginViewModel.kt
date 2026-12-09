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
import kotlinx.serialization.SerializationException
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
    fun onRegistrationModeChange(isRegistration: Boolean) = _uiState.update {
        it.copy(isRegistration = isRegistration, isConnected = false, connectionError = null)
    }

    fun onConnectClick() {
        if (_uiState.value.isConnecting) return

        viewModelScope.launch {
            val serverAddress = _uiState.value.serverAddress.trim()
            val username = _uiState.value.username.trim()
            val password = _uiState.value.password
            val register = _uiState.value.isRegistration
            _uiState.update {
                it.copy(isConnecting = true, isConnected = false, connectionError = null)
            }

            try {
                repository.resetSession()
                repository.connect(serverAddress, username, password, register)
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
                val message = when (exception.code()) {
                    401 -> "Неверное имя пользователя или пароль."
                    409 -> "Имя пользователя уже занято."
                    501 -> "Сервер не поддерживает POST-запросы. Проверьте адрес API и настройку прокси: /api/v1/login должен направляться в приложение FastAPI."
                    422 -> if (register) {
                        "Проверьте имя пользователя и пароль. Пароль должен содержать не менее 8 символов."
                    } else {
                        "Проверьте имя пользователя и пароль."
                    }
                    else -> exception.response()?.errorBody()?.string()
                        ?: "HTTP ${exception.code()}: ${exception.message()}"
                }
                _uiState.update {
                    it.copy(
                        isConnecting = false,
                        connectionError = message
                    )
                }
            } catch (exception: SerializationException) {
                repository.resetSession()
                _uiState.update {
                    it.copy(
                        isConnecting = false,
                        connectionError = "Сервер вернул неожиданный ответ. Проверьте адрес сервера и доступность API."
                    )
                }
            } catch (exception: IllegalArgumentException) {
                repository.resetSession()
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