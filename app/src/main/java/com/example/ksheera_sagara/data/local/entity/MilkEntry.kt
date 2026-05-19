package com.example.ksheera_sagara.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "milk_entries")
data class MilkEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val session: String, // Morning or Evening
    val cowName: String,
    val date: Long, // store as millis
    val litreSupplied: Double,
    val fat: Double,
    val totalAmountReceived: Double
)