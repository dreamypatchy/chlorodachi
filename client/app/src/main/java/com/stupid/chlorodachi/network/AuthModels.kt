package com.stupid.chlorodachi.network

import kotlinx.serialization.Serializable

@Serializable
data class Credentials(
    val username: String,
    val password: String
)

@Serializable
data class SessionResponse(
    val user_id: String,
    val sid: String,
    val access_token: String,
    val refresh_token: String,
    val token_type: String,
    val expires_in: Int
)

@Serializable
data class RefreshRequest(
    val refresh_token: String
)

@Serializable
data class AccessTokenResponse(
    val access_token: String,
    val token_type: String,
    val expires_in: Int
)
