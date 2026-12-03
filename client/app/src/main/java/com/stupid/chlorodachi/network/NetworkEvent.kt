package com.stupid.chlorodachi.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NetworkEvent(
    @SerialName("_id")
    val id: String,
    val level: String,
    val time: Int,

    @SerialName("zone_id")
    val zoneId: String,

    @SerialName("device_serial")
    val deviceSerial: String,

    val value: Double? = null,
    val state: String? = null
)
