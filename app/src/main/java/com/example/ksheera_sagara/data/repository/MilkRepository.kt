package com.example.ksheera_sagara.data.repository

import com.example.ksheera_sagara.data.local.dao.MilkDao
import com.example.ksheera_sagara.data.local.entity.MilkEntry
import kotlinx.coroutines.flow.Flow

class MilkRepository(
    private val milkDao: MilkDao
) {

    suspend fun insertMilkEntry(milkEntry: MilkEntry) {
        milkDao.insertMilkEntry(milkEntry)
    }

    suspend fun updateMilkEntry(milkEntry: MilkEntry) {
        milkDao.updateMilkEntry(milkEntry)
    }

    suspend fun deleteMilkEntry(milkEntry: MilkEntry) {
        milkDao.deleteMilkEntry(milkEntry)
    }

    fun getAllMilkEntries(): Flow<List<MilkEntry>> {
        return milkDao.getAllMilkEntries()
    }

    fun getMilkEntryById(id: Int): Flow<MilkEntry?> {
        return milkDao.getMilkEntryById(id)
    }

    fun getTotalMilkIncome(): Flow<Double> {
        return milkDao.getTotalMilkIncome()
    }
    suspend fun deleteAllMilkEntries() {
        milkDao.deleteAllMilkEntries()
    }
}