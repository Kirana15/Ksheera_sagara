package com.example.ksheera_sagara.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.ksheera_sagara.data.local.entity.ExpenseEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpenseEntry(expenseEntry: ExpenseEntry): Long

    @Update
    suspend fun updateExpenseEntry(expenseEntry: ExpenseEntry)

    @Delete
    suspend fun deleteExpenseEntry(expenseEntry: ExpenseEntry)

    @Query("SELECT * FROM expense_entries ORDER BY date DESC")
    fun getAllExpenseEntries(): Flow<List<ExpenseEntry>>

    @Query("SELECT * FROM expense_entries WHERE id = :id LIMIT 1")
    fun getExpenseEntryById(id: Int): Flow<ExpenseEntry?>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM expense_entries")
    fun getTotalExpenses(): Flow<Double>
    @Query("DELETE FROM expense_entries")
    suspend fun deleteAllExpenseEntries()
}