package com.stupid.chlorodachi.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DeviceStateRequest(
    @SerialName("is_on")
    val isOn: Boolean
)

@Serializable
data class DeviceLevelRequest(
    val level: Double
)

@Serializable
data class DeviceControlResponse(
    @SerialName("serial_number")
    val serialNumber: String? = null,
    @SerialName("is_activated")
    val isActivated: Boolean? = null,
    val actuator: ActuatorConfig? = null
)
