package com.stupid.chlorodachi.ui.devices

import com.stupid.chlorodachi.model.AutomationBlockReason
import com.stupid.chlorodachi.model.Metric
import com.stupid.chlorodachi.model.TriggerType

data class AutomationUiModel(
    val name: String,
    val enabled: Boolean,
    val metric: Metric,
    val triggerType: TriggerType?,
    val lastRun: Int?,
    val blockedReason: AutomationBlockReason? = null,
    val zoneName: String? = null
)
