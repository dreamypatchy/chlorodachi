package com.stupid.chlorodachi.network

import kotlinx.serialization.Serializable

@Serializable
data class Greenhouse(
    val name: String,
    val w: Double,
    val h: Double,
    val zones: List<Zone>
)
