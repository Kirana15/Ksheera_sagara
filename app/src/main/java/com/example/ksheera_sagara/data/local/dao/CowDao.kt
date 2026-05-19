
package com.example.ksheera_sagara.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.ksheera_sagara.data.local.entity.CowEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CowDao {

    @Query("SELECT * FROM cows")
    fun getAllCows(): Flow<List<CowEntity>>

    @Insert
    suspend fun insertCow(cow: CowEntity)

    @Query("DELETE FROM cows WHERE cowName = :name")
    suspend fun deleteCowByName(name: String)
    @Query("DELETE FROM cows")
    suspend fun deleteAllCows()


}