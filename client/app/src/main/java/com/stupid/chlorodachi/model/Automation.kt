package com.stupid.chlorodachi.model

enum class AutomationBlockReason { NO_WATER }

data class Automation(
    val name: String = "",
    val enabled: Boolean = true,
    val metric: Metric,
    val triggerSensor: Device? = null,
    val actuator: Device? = null,
    val triggerValue: Double? = null,
    val targetValue: Double? = null,
    val lastRun: Int? = null,
    val blockedReason: AutomationBlockReason? = null
)
