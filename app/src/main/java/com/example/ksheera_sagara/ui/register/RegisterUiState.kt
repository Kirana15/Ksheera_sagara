package com.example.ksheera_sagara.ui.register

data class RegisterUiState(
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val cows: List<String> = listOf(""),
    val password: String = "",
    val showOtpField: Boolean = false,
    val otp: String = ""
)