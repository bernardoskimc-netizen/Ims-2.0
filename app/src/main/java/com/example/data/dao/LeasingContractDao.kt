package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.entity.LeasingContractEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LeasingContractDao {
    @Query("SELECT * FROM leasing_contracts ORDER BY clientName ASC")
    fun getAllContracts(): Flow<List<LeasingContractEntity>>

    @Query("SELECT * FROM leasing_contracts WHERE id = :id")
    fun getContractById(id: String): Flow<LeasingContractEntity?>

    @Query("SELECT * FROM leasing_contracts WHERE id = :id")
    suspend fun getContractByIdDirect(id: String): LeasingContractEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContract(contract: LeasingContractEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(contracts: List<LeasingContractEntity>)

    @Update
    suspend fun updateContract(contract: LeasingContractEntity)

    @Query("DELETE FROM leasing_contracts WHERE id = :id")
    suspend fun deleteContract(id: String)
}
