package com.example.ksheera_sagara.ui.home

import com.example.ksheera_sagara.ui.activity.RecentActivityUiItem

data class HomeUiState(
    val userName: String = "Kiran",
    val currentMonth: String = "MAY",
    val balance: String = "₹0",
    val income: String = "₹0",
    val expense: String = "₹0",
    val todayCollection: String = "₹0",
    val recentEmptyTitle: String = "No transactions yet",
    val recentEmptySubtitle: String = "Add milk or expense to get started",
    val recentTransactions: List<RecentActivityUiItem> = emptyList()
)