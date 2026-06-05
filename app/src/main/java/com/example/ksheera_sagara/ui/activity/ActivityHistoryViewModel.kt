package com.example.ksheera_sagara.ui.activity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ksheera_sagara.data.repository.ExpenseRepository
import com.example.ksheera_sagara.data.repository.MilkRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class ActivityHistoryViewModel(
    milkRepository: MilkRepository,
    expenseRepository: ExpenseRepository
) : ViewModel() {

    val activities = combine(
        milkRepository.getAllMilkEntries(),
        expenseRepository.getAllExpenseEntries()
    ) { milkEntries, expenseEntries ->
        buildRecentActivityFeed(milkEntries, expenseEntries)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )
}