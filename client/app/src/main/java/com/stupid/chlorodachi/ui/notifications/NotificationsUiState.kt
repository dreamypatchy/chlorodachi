package com.stupid.chlorodachi.ui.notifications

data class NotificationsUiState(
    val isLoading: Boolean = true,
    val notifications: List<NotificationUiModel> = emptyList()
)
