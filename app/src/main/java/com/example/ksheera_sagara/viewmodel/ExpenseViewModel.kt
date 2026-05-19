package com.example.ksheera_sagara.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ksheera_sagara.data.local.entity.ExpenseEntry
import com.example.ksheera_sagara.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ExpenseViewModel(
    private val expenseRepository: ExpenseRepository
) : ViewModel() {

    private val _expenseEntries = MutableStateFlow<List<ExpenseEntry>>(emptyList())
    val expenseEntries: StateFlow<List<ExpenseEntry>> = _expenseEntries.asStateFlow()

    private val _totalExpenses = MutableStateFlow(0.0)
    val totalExpenses: StateFlow<Double> = _totalExpenses.asStateFlow()

    init {
        loadExpenseEntries()
        loadTotalExpenses()
    }

    private fun loadExpenseEntries() {
        viewModelScope.launch {
            expenseRepository.getAllExpenseEntries().collect { entries ->
                _expenseEntries.value = entries
            }
        }
    }

    private fun loadTotalExpenses() {
        viewModelScope.launch {
            expenseRepository.getTotalExpenses().collect { total ->
                _totalExpenses.value = total ?: 0.0
            }
        }
    }

    fun insertExpenseEntry(expenseEntry: ExpenseEntry) {
        viewModelScope.launch {
            expenseRepository.insertExpenseEntry(expenseEntry)
        }
    }

    fun updateExpenseEntry(expenseEntry: ExpenseEntry) {
        viewModelScope.launch {
            expenseRepository.updateExpenseEntry(expenseEntry)
        }
    }

    fun deleteExpenseEntry(expenseEntry: ExpenseEntry) {
        viewModelScope.launch {
            expenseRepository.deleteExpenseEntry(expenseEntry)
        }
    }
}