package com.example.ksheera_sagara.ui.milk



import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AddMilkViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(AddMilkUiState())
    val uiState: StateFlow<AddMilkUiState> = _uiState

    fun selectSession(value: String) {
        _uiState.value = _uiState.value.copy(selectedSession = value)
    }
    fun addCow(cowName: String) {
        if (cowName.isBlank()) return
        val currentList = _uiState.value.cows.toMutableList()
        if (!currentList.contains(cowName.trim())) {
            currentList.add(cowName.trim())
            _uiState.value = _uiState.value.copy(
                cows = currentList,
                selectedCow = cowName.trim()
            )
        }
    }

    fun selectCow(cow: String) {
        _uiState.value = _uiState.value.copy(selectedCow = cow)
    }
    fun onDateSelected(value: String) {
        _uiState.value = _uiState.value.copy(date = value)
    }

    fun onLitersChange(value: String) {
        _uiState.value = _uiState.value.copy(liters = value)
    }

    fun onFatChange(value: String) {
        _uiState.value = _uiState.value.copy(fat = value)
    }
    fun onTotalAmountChange(value: String) {
        _uiState.value = _uiState.value.copy(totalAmount = value)
    }
}