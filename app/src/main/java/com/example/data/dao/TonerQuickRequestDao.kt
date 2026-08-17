package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.entity.TonerQuickRequestEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TonerQuickRequestDao {
    @Query("SELECT * FROM toner_quick_requests ORDER BY requestDate DESC")
    fun getAllRequests(): Flow<List<TonerQuickRequestEntity>>

    @Query("SELECT * FROM toner_quick_requests WHERE status != 'ENTREGADO' ORDER BY requestDate DESC")
    fun getPendingRequests(): Flow<List<TonerQuickRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: TonerQuickRequestEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(requests: List<TonerQuickRequestEntity>)

    @Update
    suspend fun updateRequest(request: TonerQuickRequestEntity)

    @Query("UPDATE toner_quick_requests SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: String)

    @Query("DELETE FROM toner_quick_requests WHERE id = :id")
    suspend fun deleteRequest(id: String)
}
