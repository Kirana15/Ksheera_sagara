package com.example.ksheera_sagara.ui.milk

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AddMilkUiState(
    val selectedSession: String = "Morning",
    val cows: List<String> = listOf("Ganga", "Yamuna", "Godavari"),
    val selectedCow: String = "",
    val date: String = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date()),
    val liters: String = "",
    val fat: String = "",
    val totalAmount: String = ""
)