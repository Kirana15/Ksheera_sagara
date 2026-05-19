package com.example.ksheera_sagara.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expense_entries")
data class ExpenseEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val category: String, // Fodder, Medical, Labour
    val date: Long, // store as millis
    val amount: Double,
    val notes: String
)