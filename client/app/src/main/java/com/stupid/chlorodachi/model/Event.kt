package com.stupid.chlorodachi.model

enum class EventLevel { INFO, ERROR }

data class Event(
    val id: String,
    val level: EventLevel,
    val time: Int,
    val zoneId: String,
    val deviceSerial: String,
    val value: Double?,
    val state: String?
)
