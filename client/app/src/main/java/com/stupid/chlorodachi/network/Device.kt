package com.stupid.chlorodachi.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SensorConfig(
    val metric: String,

    @SerialName(value = "last_value")
    val lastValue: Double,

    @SerialName(value = "last_update")
    val lastUpdate: Int
)

@Serializable
data class ActuatorConfig(
    @SerialName(value = "action_type")
    val actionType: String,

    @SerialName(value = "is_on")
    val isOn: Boolean,

    val level: Double
)

@Serializable
data class Device(
    val id: String,

    @SerialName(value = "serial_number")
    val serialNumber: String,

    val name: String,
    val role: String,

    @SerialName(value = "device_type")
    val deviceType: String,

    @SerialName(value = "is_activated")
    val isActivated: Boolean,

    @SerialName(value = "activation_date")
    val activationDate: Int?,

    val sensor: SensorConfig? = null,
    val actuator: ActuatorConfig? = null
)
