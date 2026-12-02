package com.stupid.chlorodachi.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Automation(
    val name: String,
    val enabled: Boolean,
    val metric: String,

    @SerialName(value = "trigger_sensor")
    val triggerSensor: Device,

    val actuator: Device,

    @SerialName(value = "trigger_value")
    val triggerValue: Double? = null,

    @SerialName(value = "trigger_type")
    val triggerType: String? = null,

    @SerialName(value = "target_value")
    val targetValue: Double? = null,

    @SerialName(value = "last_triggered")
    val lastTriggered: Int? = null
)
