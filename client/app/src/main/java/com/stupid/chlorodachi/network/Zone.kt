package com.stupid.chlorodachi.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Zone(
    val id: String,
    val name: String?,
    val x: Double,
    val y: Double,
    val w: Double,
    val h: Double,
    val devices: List<Device>,

    @SerialName(value = "zone_information")
    val zoneInformation: ZoneInformation
)
