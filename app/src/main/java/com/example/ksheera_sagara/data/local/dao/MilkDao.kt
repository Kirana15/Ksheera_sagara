package com.example.ksheera_sagara.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.ksheera_sagara.data.local.entity.MilkEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface MilkDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMilkEntry(milkEntry: MilkEntry): Long

    @Update
    suspend fun updateMilkEntry(milkEntry: MilkEntry)

    @Delete
    suspend fun deleteMilkEntry(milkEntry: MilkEntry)

    @Query("SELECT * FROM milk_entries ORDER BY date DESC")
    fun getAllMilkEntries(): Flow<List<MilkEntry>>

    @Query("SELECT * FROM milk_entries WHERE id = :id LIMIT 1")
    fun getMilkEntryById(id: Int): Flow<MilkEntry?>

    @Query("SELECT COALESCE(SUM(totalAmountReceived), 0) FROM milk_entries")
    fun getTotalMilkIncome(): Flow<Double>
    @Query("DELETE FROM milk_entries")
    suspend fun deleteAllMilkEntries()

}