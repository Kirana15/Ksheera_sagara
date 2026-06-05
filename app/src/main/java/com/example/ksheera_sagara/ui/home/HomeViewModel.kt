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
import com.example.ksheera_sagara.data.local.entity.ExpenseEntry
import com.example.ksheera_sagara.data.local.entity.MilkEntry
import com.example.ksheera_sagara.ui.activity.buildRecentActivityFeed
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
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
                expenseRepository.getTotalExpenses(),
                userProfileRepository.observeProfile(),
                milkRepository.getAllMilkEntries(),
                expenseRepository.getAllExpenseEntries()
            ) { income, expense, profile, milkEntries, expenseEntries ->

                val totalIncome = income ?: 0.0
                val totalExpense = expense ?: 0.0
                val balance = totalIncome - totalExpense

                val recentFeed = buildRecentActivityFeed(milkEntries, expenseEntries)
                val todayTotal = milkEntries
                    .filter { it.date.isSameDay(System.currentTimeMillis()) }
                    .sumOf { it.totalAmountReceived }

                HomeUiState(
                    userName = profile?.userName ?: "Kiran",
                    currentMonth = SimpleDateFormat("MMM", Locale.getDefault())
                        .format(Date())
                        .uppercase(Locale.getDefault()),
                    income = "₹%.2f".format(totalIncome),
                    expense = "₹%.2f".format(totalExpense),
                    balance = "₹%.2f".format(balance),
                    todayCollection = "₹%.2f".format(todayTotal),
                    recentEmptyTitle = if (recentFeed.isEmpty()) "No transactions yet" else "Recent transactions",
                    recentEmptySubtitle = if (recentFeed.isEmpty()) {
                        "Add milk or expense to get started"
                    } else {
                        "Latest activity synced from storage"
                    },
                    recentTransactions = recentFeed.take(2)
                )
            }.collect { updatedState ->
                _uiState.value = updatedState
            }
        }
    }

    private fun Long.isSameDay(otherMillis: Long): Boolean {
        val cal1 = Calendar.getInstance().apply { timeInMillis = this@isSameDay }
        val cal2 = Calendar.getInstance().apply { timeInMillis = otherMillis }
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }
}