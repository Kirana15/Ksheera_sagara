package com.example.ksheera_sagara.ui.expense

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AddExpenseUiState(
    val selectedCategory: String = "Fodder",
    val categories: List<String> = listOf("Fodder", "Medical", "Labor", "Electricity", "Other"),
    val selectedDate: String = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date()),
    val amount: String = "",
    val notes: String = ""
)