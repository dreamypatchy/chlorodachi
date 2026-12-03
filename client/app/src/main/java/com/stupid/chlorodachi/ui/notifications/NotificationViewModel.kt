package com.stupid.chlorodachi.ui.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stupid.chlorodachi.data.ChlorodachiRepository
import com.stupid.chlorodachi.ui.devices.toUiModels
import com.stupid.chlorodachi.ui.history.toUiModels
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

class NotificationViewModel(
    private val repository: ChlorodachiRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(NotificationsUiState())
    val uiState: StateFlow<NotificationsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                repository.greenhouse.filterNotNull(),
                repository.events
            ) { greenhouse, events ->
                greenhouse to events
            }.collectLatest { (greenhouse, events) ->
                val notifications = withContext(Dispatchers.Default) {
                    val zones = greenhouse.zones
                    val blockedAutomations = zones
                        .flatMap { it.zoneInformation?.automation.orEmpty() }
                        .toUiModels(zones)
                        .toBlockedAutomationNotifications()
                    val errorEvents = events.toUiModels(zones)
                        .toErrorEventNotifications()
                    blockedAutomations + errorEvents
                }
                _uiState.update {
                    it.copy(isLoading = false, notifications = notifications)
                }
            }
        }
    }
}