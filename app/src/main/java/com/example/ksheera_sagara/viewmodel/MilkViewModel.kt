package com.example.ksheera_sagara.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ksheera_sagara.data.local.entity.MilkEntry
import com.example.ksheera_sagara.data.repository.MilkRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MilkViewModel(
    private val milkRepository: MilkRepository
) : ViewModel() {

    private val _milkEntries = MutableStateFlow<List<MilkEntry>>(emptyList())
    val milkEntries: StateFlow<List<MilkEntry>> = _milkEntries.asStateFlow()

    private val _totalMilkIncome = MutableStateFlow(0.0)
    val totalMilkIncome: StateFlow<Double> = _totalMilkIncome.asStateFlow()

    init {
        loadMilkEntries()
        loadTotalIncome()
    }

    private fun loadMilkEntries() {
        viewModelScope.launch {
            milkRepository.getAllMilkEntries().collect { entries ->
                _milkEntries.value = entries
            }
        }
    }

    private fun loadTotalIncome() {
        viewModelScope.launch {
            milkRepository.getTotalMilkIncome().collect { total ->
                _totalMilkIncome.value = total
            }
        }
    }

    fun insertMilkEntry(milkEntry: MilkEntry) {
        viewModelScope.launch {
            milkRepository.insertMilkEntry(milkEntry)
        }
    }

    fun updateMilkEntry(milkEntry: MilkEntry) {
        viewModelScope.launch {
            milkRepository.updateMilkEntry(milkEntry)
        }
    }

    fun deleteMilkEntry(milkEntry: MilkEntry) {
        viewModelScope.launch {
            milkRepository.deleteMilkEntry(milkEntry)
        }
    }
}