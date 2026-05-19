package com.example.ksheera_sagara.data.repository

import com.example.ksheera_sagara.data.local.dao.CowDao
import com.example.ksheera_sagara.data.local.entity.CowEntity
import kotlinx.coroutines.flow.Flow

class CowRepository(
    private val cowDao: CowDao
) {
    fun getAllCows(): Flow<List<CowEntity>> = cowDao.getAllCows()

    suspend fun insertCow(cow: CowEntity) {
        cowDao.insertCow(cow)
    }

    suspend fun deleteCowByName(name: String) {
        cowDao.deleteCowByName(name)
    }
    suspend fun deleteAllCows() {
        cowDao.deleteAllCows()
    }




}