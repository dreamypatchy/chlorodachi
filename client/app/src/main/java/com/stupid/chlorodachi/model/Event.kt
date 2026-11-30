package com.stupid.chlorodachi.model

enum class EventLevel { INFO, ERROR }

data class Event(
    val level: EventLevel,
    val time: Int,
    val zone: Zone,
    val device: Device,
    val value: Double?,
    val state: String?
)
