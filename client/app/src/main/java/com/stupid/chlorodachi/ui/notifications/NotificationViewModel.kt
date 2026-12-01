package com.stupid.chlorodachi.ui.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.stupid.chlorodachi.data.Datasource
import com.stupid.chlorodachi.ui.devices.toUiModels
import com.stupid.chlorodachi.ui.history.toUiModels
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class NotificationViewModel(
    private val datasource: Datasource
) : ViewModel() {
    private val _uiState = MutableStateFlow(NotificationsUiState())
    val uiState: StateFlow<NotificationsUiState> = _uiState.asStateFlow()

    init {
        loadNotifications()
    }

    private fun loadNotifications() {
        viewModelScope.launch {
            val notifications = withContext(Dispatchers.Default) {
                val zones = datasource.loadDemoZones()
                val blockedAutomations = datasource.loadDemoAutomations()
                    .toUiModels(zones)
                    .toBlockedAutomationNotifications()
                val errorEvents = datasource.loadDemoEvents()
                    .toUiModels()
                    .toErrorEventNotifications()
                blockedAutomations + errorEvents
            }
            _uiState.update {
                it.copy(isLoading = false, notifications = notifications)
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { NotificationViewModel(Datasource()) }
        }
    }
}