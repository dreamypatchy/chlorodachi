package com.stupid.chlorodachi.ui.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stupid.chlorodachi.data.ChlorodachiRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

data class SessionUiState(
    val refreshError: String? = null,
    val logoutError: String? = null
)

class SessionViewModel(
    private val repository: ChlorodachiRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(SessionUiState())
    val uiState: StateFlow<SessionUiState> = _uiState.asStateFlow()
    private var pollingJob: Job? = null
    private var logoutJob: Job? = null

    fun startPolling() {
        if (pollingJob?.isActive == true || !repository.isConnected.value) return

        pollingJob = viewModelScope.launch {
            while (isActive) {
                delay(POLL_INTERVAL_MILLIS)
                try {
                    repository.refresh()
                    _uiState.update { it.copy(refreshError = null) }
                } catch (exception: CancellationException) {
                    throw exception
                } catch (exception: IOException) {
                    reportRefreshError(exception.message ?: "Network refresh failed")
                } catch (exception: HttpException) {
                    reportRefreshError("HTTP ${exception.code()}: ${exception.message()}")
                } catch (exception: SerializationException) {
                    reportRefreshError(exception.message ?: "Invalid server response")
                } catch (exception: IllegalArgumentException) {
                    reportRefreshError(exception.message ?: "Invalid server response")
                }
            }
        }
    }

    fun stopPolling() {
        pollingJob?.cancel()
        pollingJob = null
    }

    fun logout(onLoggedOut: () -> Unit) {
        if (logoutJob?.isActive == true) return
        stopPolling()
        logoutJob = viewModelScope.launch {
            try {
                repository.logout()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(logoutError = exception.localizedMessage ?: "Logout request failed")
                }
                repository.resetSession()
            } finally {
                onLoggedOut()
            }
        }
    }

    fun clearLogoutError() {
        _uiState.update { it.copy(logoutError = null) }
    }

    fun clearRefreshError() {
        _uiState.update { it.copy(refreshError = null) }
    }

    private fun reportRefreshError(message: String) {
        _uiState.update { it.copy(refreshError = message) }
    }

    private companion object {
        const val POLL_INTERVAL_MILLIS = 2_000L
    }
}
