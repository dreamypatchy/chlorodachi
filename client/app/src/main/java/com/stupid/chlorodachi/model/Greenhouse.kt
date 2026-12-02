package com.stupid.chlorodachi.model

data class Greenhouse(
    val name: String,
    val w: Double,
    val h: Double,
    val zones: List<Zone>
)
