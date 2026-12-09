package com.stupid.chlorodachi.ui.login

data class LoginUiState(
    val serverAddress: String = "",
    val username: String = "",
    val password: String = "",
    val isRegistration: Boolean = false,
    val isConnecting: Boolean = false,
    val isConnected: Boolean = false,
    val connectionError: String? = null
)