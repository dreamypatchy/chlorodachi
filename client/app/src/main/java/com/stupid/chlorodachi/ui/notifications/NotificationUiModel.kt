package com.stupid.chlorodachi.ui.notifications

import com.stupid.chlorodachi.ui.devices.AutomationUiModel
import com.stupid.chlorodachi.ui.history.EventUiModel

sealed interface NotificationUiModel {
    val key: String
    val zoneName: String?
    val title: String

    data class BlockedAutomation(
        val automation: AutomationUiModel
    ) : NotificationUiModel {
        override val key: String
            get() = "automation_${automation.zoneName}_${automation.name}"
        override val zoneName: String?
            get() = automation.zoneName
        override val title: String
            get() = automation.name
    }

    data class ErrorEvent(
        val event: EventUiModel
    ) : NotificationUiModel {
        override val key: String
            get() = "event_${event.device.serialNumber}_${event.time}"
        override val zoneName: String
            get() = event.zoneName
        override val title: String
            get() = event.device.name
    }
}
