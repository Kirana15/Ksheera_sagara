package com.example.ksheera_sagara.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cows")
data class CowEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val cowName: String
)