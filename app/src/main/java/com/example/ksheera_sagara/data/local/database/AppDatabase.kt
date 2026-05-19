package com.example.ksheera_sagara.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.ksheera_sagara.data.local.dao.CowDao
import com.example.ksheera_sagara.data.local.dao.ExpenseDao
import com.example.ksheera_sagara.data.local.dao.MilkDao
import com.example.ksheera_sagara.data.local.entity.CowEntity
import com.example.ksheera_sagara.data.local.entity.ExpenseEntry
import com.example.ksheera_sagara.data.local.entity.MilkEntry
import com.example.ksheera_sagara.data.local.dao.UserProfileDao
import com.example.ksheera_sagara.data.local.entity.UserProfileEntity
@Database(
    entities = [
        MilkEntry::class,
        ExpenseEntry::class,
        CowEntity::class,
        UserProfileEntity::class
    ],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun milkDao(): MilkDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun cowDao(): CowDao
    abstract fun userProfileDao(): UserProfileDao
}