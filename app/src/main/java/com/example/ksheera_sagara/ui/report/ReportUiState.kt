// ui/report/ReportUiState.kt
package com.example.ksheera_sagara.ui.report

data class PieChartItem(
    val label: String,
    val value: Float
)

data class MonthlyTrendItem(
    val month: String,
    val income: Float,
    val expense: Float
)

data class ReportUiState(
    val totalIncome: String = "₹0",
    val totalExpense: String = "₹0",

    val selectedIncomePeriod: ReportPeriod = ReportPeriod.ONE_MONTH,
    val selectedExpensePeriod: ReportPeriod = ReportPeriod.ONE_MONTH,

    val incomeByCow: List<PieChartItem> = emptyList(),
    val expenseShare: List<PieChartItem> = emptyList(),

    val monthlyTrends: List<MonthlyTrendItem> = emptyList()
)