package com.stupid.chlorodachi.ui.notifications

import com.stupid.chlorodachi.model.EventLevel
import com.stupid.chlorodachi.ui.devices.AutomationUiModel
import com.stupid.chlorodachi.ui.history.EventUiModel

fun List<AutomationUiModel>.toBlockedAutomationNotifications(): List<NotificationUiModel> =
    filter { it.blockedReason != null }
        .map(NotificationUiModel::BlockedAutomation)

fun List<EventUiModel>.toErrorEventNotifications(): List<NotificationUiModel> =
    filter { it.level == EventLevel.ERROR }
        .map(NotificationUiModel::ErrorEvent)
