package com.example.ksheera_sagara.data.repository

import com.example.ksheera_sagara.data.local.dao.ExpenseDao
import com.example.ksheera_sagara.data.local.entity.ExpenseEntry
import kotlinx.coroutines.flow.Flow

class ExpenseRepository(
    private val expenseDao: ExpenseDao
) {

    suspend fun insertExpenseEntry(expenseEntry: ExpenseEntry) {
        expenseDao.insertExpenseEntry(expenseEntry)
    }

    suspend fun updateExpenseEntry(expenseEntry: ExpenseEntry) {
        expenseDao.updateExpenseEntry(expenseEntry)
    }

    suspend fun deleteExpenseEntry(expenseEntry: ExpenseEntry) {
        expenseDao.deleteExpenseEntry(expenseEntry)
    }

    fun getAllExpenseEntries(): Flow<List<ExpenseEntry>> {
        return expenseDao.getAllExpenseEntries()
    }

    fun getExpenseEntryById(id: Int): Flow<ExpenseEntry?> {
        return expenseDao.getExpenseEntryById(id)
    }

    fun getTotalExpenses(): Flow<Double> {
        return expenseDao.getTotalExpenses()
    }
    suspend fun deleteAllExpenseEntries() {
        expenseDao.deleteAllExpenseEntries()
    }
}