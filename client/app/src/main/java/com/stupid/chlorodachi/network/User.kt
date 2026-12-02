package com.stupid.chlorodachi.network

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class User(
    @SerialName("_id")
    val id: String,
    val username: String,
    val greenhouse: Greenhouse
)
