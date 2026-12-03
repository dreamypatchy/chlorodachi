package com.stupid.chlorodachi.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ZoneInformation(
    val plant: String?,
    val temperature: Double,
    val humidity: Double,
    val moisture: Double,
    val illuminance: Double,

    @SerialName(value = "zone_range")
    val zoneRange: ZoneRange?,

    val automations: List<Automation>
)
