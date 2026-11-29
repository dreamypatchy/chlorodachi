package com.stupid.chlorodachi.ui.devices

import com.stupid.chlorodachi.model.AutomationBlockReason
import com.stupid.chlorodachi.model.Metric

data class AutomationUiModel(
    val name: String,
    val enabled: Boolean,
    val metric: Metric,
    val lastRun: Int?,
    val blockedReason: AutomationBlockReason? = null,
    val zoneName: String? = null
)
