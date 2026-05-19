package com.example.ksheera_sagara.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ksheera_sagara.data.local.entity.UserProfileEntity
import com.example.ksheera_sagara.data.repository.ExpenseRepository
import com.example.ksheera_sagara.data.repository.MilkRepository
import com.example.ksheera_sagara.data.repository.UserProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    private val milkRepository: MilkRepository,
    private val expenseRepository: ExpenseRepository,
    private val userProfileRepository: UserProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    val profile: StateFlow<UserProfileEntity?> =
        userProfileRepository.observeProfile()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        observeDashboardData()
    }

    private fun observeDashboardData() {

        viewModelScope.launch {

            combine(
                milkRepository.getTotalMilkIncome(),
                expenseRepository.getTotalExpenses()
            ) { income, expense ->

                val totalIncome = income ?: 0.0
                val totalExpense = expense ?: 0.0
                val balance = totalIncome - totalExpense

                HomeUiState(
                    userName = "Kiran",
                    currentMonth = "MAY",

                    income = "₹%.2f".format(totalIncome),

                    expense = "₹%.2f".format(totalExpense),

                    balance = "₹%.2f".format(balance),

                    todayCollection = "₹%.2f".format(totalIncome),

                    recentEmptyTitle =
                        if (totalIncome == 0.0 && totalExpense == 0.0)
                            "No transactions yet"
                        else
                            "Recent transactions available",

                    recentEmptySubtitle =
                        if (totalIncome == 0.0 && totalExpense == 0.0)
                            "Add milk or expense to get started"
                        else
                            "Dashboard updated successfully"
                )
            }.collect { updatedState ->

                _uiState.value = updatedState
            }
        }
    }
}