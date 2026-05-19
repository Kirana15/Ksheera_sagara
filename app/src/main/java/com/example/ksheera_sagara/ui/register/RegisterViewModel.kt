package com.example.ksheera_sagara.ui.register

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class RegisterViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState

    fun onFullNameChange(value: String) {
        _uiState.value = _uiState.value.copy(fullName = value)
    }

    fun onEmailChange(value: String) {
        _uiState.value = _uiState.value.copy(email = value)
    }

    fun onPhoneChange(value: String) {
        _uiState.value = _uiState.value.copy(phone = value)
    }

    fun onPasswordChange(value: String) {
        _uiState.value = _uiState.value.copy(password = value)
    }

    fun onOtpChange(value: String) {
        _uiState.value = _uiState.value.copy(otp = value)
    }

    fun addCow() {
        val updated = _uiState.value.cows.toMutableList()
        updated.add("")
        _uiState.value = _uiState.value.copy(cows = updated)
    }

    fun updateCow(index: Int, value: String) {
        val updated = _uiState.value.cows.toMutableList()
        updated[index] = value
        _uiState.value = _uiState.value.copy(cows = updated)
    }

    fun showOtpField() {
        _uiState.value = _uiState.value.copy(showOtpField = true)
    }
}