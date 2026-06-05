package com.example.ksheera_sagara.ui.report



import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ksheera_sagara.data.local.entity.ExpenseEntry
import com.example.ksheera_sagara.data.local.entity.MilkEntry
import com.example.ksheera_sagara.data.repository.ExpenseRepository
import com.example.ksheera_sagara.data.repository.MilkRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class ReportViewModel(
    private val milkRepository: MilkRepository,
    private val expenseRepository: ExpenseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()

    init {
        observeReports()
    }

    fun updateIncomePeriod(period: ReportPeriod) {
        _uiState.value = _uiState.value.copy(
            selectedIncomePeriod = period
        )
        observeReports()
    }

    fun updateExpensePeriod(period: ReportPeriod) {
        _uiState.value = _uiState.value.copy(
            selectedExpensePeriod = period
        )
        observeReports()
    }

    private fun observeReports() {

        viewModelScope.launch {

            combine(
                milkRepository.getAllMilkEntries(),
                expenseRepository.getAllExpenseEntries()
            ) { milkEntries, expenseEntries ->

                val totalIncome =
                    milkEntries.sumOf { it.totalAmountReceived }

                val totalExpense =
                    expenseEntries.sumOf { it.amount }

                val incomeFiltered = milkEntries.filterMilkByPeriod(
                    _uiState.value.selectedIncomePeriod
                )

                val expenseFiltered = expenseEntries.filterExpenseByPeriod(
                    _uiState.value.selectedExpensePeriod
                )

                val incomeByCow =
                    incomeFiltered
                        .groupBy { it.cowName }
                        .map { entry ->
                            PieChartItem(
                                label = entry.key,
                                value = entry.value.sumOf {
                                    it.totalAmountReceived
                                }.toFloat()
                            )
                        }

                val expenseShare =
                    expenseFiltered
                        .groupBy { it.category }
                        .map { entry ->
                            PieChartItem(
                                label = entry.key,
                                value = entry.value.sumOf {
                                    it.amount
                                }.toFloat()
                            )
                        }

                val monthlyTrends =
                    buildMonthlyTrends(
                        milkEntries,
                        expenseEntries
                    )

                ReportUiState(
                    totalIncome = "₹%.0f".format(totalIncome),
                    totalExpense = "₹%.0f".format(totalExpense),

                    selectedIncomePeriod =
                        _uiState.value.selectedIncomePeriod,

                    selectedExpensePeriod =
                        _uiState.value.selectedExpensePeriod,

                    incomeByCow = incomeByCow,
                    expenseShare = expenseShare,
                    monthlyTrends = monthlyTrends
                )
            }.collect {
                _uiState.value = it
            }
        }
    }
}
private fun List<MilkEntry>.filterMilkByPeriod(
    period: ReportPeriod
): List<MilkEntry> {
    val limit = period.toMillis()
    return filter {
        System.currentTimeMillis() - it.date <= limit
    }
}

private fun List<ExpenseEntry>.filterExpenseByPeriod(
    period: ReportPeriod
): List<ExpenseEntry> {
    val limit = period.toMillis()
    return filter {
        System.currentTimeMillis() - it.date <= limit
    }
}


private fun ReportPeriod.toMillis(): Long {

    return when (this) {

        ReportPeriod.ONE_MONTH ->
            30L * 24 * 60 * 60 * 1000

        ReportPeriod.THREE_MONTHS ->
            90L * 24 * 60 * 60 * 1000

        ReportPeriod.SIX_MONTHS ->
            180L * 24 * 60 * 60 * 1000

        ReportPeriod.ONE_YEAR ->
            365L * 24 * 60 * 60 * 1000
    }
}

private fun buildMonthlyTrends(
    milkEntries: List<MilkEntry>,
    expenseEntries: List<ExpenseEntry>
): List<MonthlyTrendItem> {

    val formatter =
        SimpleDateFormat("MMM", Locale.getDefault())

    val months = mutableListOf<MonthlyTrendItem>()

    for (i in 5 downTo 0) {

        val cal = Calendar.getInstance()
        cal.add(Calendar.MONTH, -i)

        val monthName =
            formatter.format(Date(cal.timeInMillis))

        val milk =
            milkEntries.filter {
                isSameMonth(it.date, cal.timeInMillis)
            }.sumOf {
                it.totalAmountReceived
            }

        val expense =
            expenseEntries.filter {
                isSameMonth(it.date, cal.timeInMillis)
            }.sumOf {
                it.amount
            }

        months.add(
            MonthlyTrendItem(
                month = monthName,
                income = milk.toFloat(),
                expense = expense.toFloat()
            )
        )
    }

    return months
}

private fun isSameMonth(
    millis1: Long,
    millis2: Long
): Boolean {

    val cal1 = Calendar.getInstance()
    cal1.timeInMillis = millis1

    val cal2 = Calendar.getInstance()
    cal2.timeInMillis = millis2

    return cal1.get(Calendar.YEAR) ==
            cal2.get(Calendar.YEAR)
            &&
            cal1.get(Calendar.MONTH) ==
            cal2.get(Calendar.MONTH)
}