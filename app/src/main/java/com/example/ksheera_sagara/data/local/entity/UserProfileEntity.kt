package com.example.ksheera_sagara.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(

    @PrimaryKey
    val id: Int = 1,

    val userName: String,

    val email: String,

    val phone: String,

    val profileImageUri: String? = null
)