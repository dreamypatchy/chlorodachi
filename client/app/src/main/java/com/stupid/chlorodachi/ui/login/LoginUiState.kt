package com.stupid.chlorodachi.ui.login

data class LoginUiState(
    val serverAddress: String = "",
    val username: String = "",
    val password: String = "",
    val isConnecting: Boolean = false,
    val serverResponse: String? = null,
    val connectionError: String? = null
)