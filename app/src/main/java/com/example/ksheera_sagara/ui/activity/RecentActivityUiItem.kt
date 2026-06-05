package com.example.ksheera_sagara.ui.activity

import com.example.ksheera_sagara.data.local.entity.ExpenseEntry
import com.example.ksheera_sagara.data.local.entity.MilkEntry
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

enum class RecentActivityType {
    MILK,
    EXPENSE
}

data class RecentActivityUiItem(
    val id: Int,
    val type: RecentActivityType,
    val title: String,
    val subtitle: String,
    val amountText: String,
    val isIncome: Boolean,
    val dateMillis: Long
)

fun buildRecentActivityFeed(
    milkEntries: List<MilkEntry>,
    expenseEntries: List<ExpenseEntry>
): List<RecentActivityUiItem> {
    val milkItems = milkEntries.map { entry ->
        RecentActivityUiItem(
            id = entry.id,
            type = RecentActivityType.MILK,
            title = "${entry.cowName} · ${formatLiters(entry.litreSupplied)}L Milk",
            subtitle = "${entry.date.toDisplayDate()} · ${entry.session.lowercase()}",
            amountText = "+₹${formatMoney(entry.totalAmountReceived)}",
            isIncome = true,
            dateMillis = entry.date
        )
    }

    val expenseItems = expenseEntries.map { entry ->
        RecentActivityUiItem(
            id = entry.id,
            type = RecentActivityType.EXPENSE,
            title = entry.category,
            subtitle = entry.date.toDisplayDate(),
            amountText = "-₹${formatMoney(entry.amount)}",
            isIncome = false,
            dateMillis = entry.date
        )
    }

    return (milkItems + expenseItems)
        .sortedWith(
            compareByDescending<RecentActivityUiItem> { it.dateMillis }
                .thenByDescending { it.id }
        )
}

private fun Long.toDisplayDate(): String {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    return sdf.format(Date(this))
}

private fun formatMoney(value: Double): String {
    return if (value == value.toLong().toDouble()) {
        value.toLong().toString()
    } else {
        String.format(Locale.getDefault(), "%.2f", value)
    }
}

private fun formatLiters(value: Double): String {
    return if (value == value.toLong().toDouble()) {
        value.toLong().toString()
    } else {
        String.format(Locale.getDefault(), "%.1f", value)
    }
}