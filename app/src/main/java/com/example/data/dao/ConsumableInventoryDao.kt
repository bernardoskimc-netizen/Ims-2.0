package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.entity.ConsumableInventoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ConsumableInventoryDao {
    @Query("SELECT * FROM consumable_inventory ORDER BY category ASC, name ASC")
    fun getAllInventory(): Flow<List<ConsumableInventoryEntity>>

    @Query("SELECT * FROM consumable_inventory WHERE id = :id")
    fun getInventoryById(id: String): Flow<ConsumableInventoryEntity?>

    @Query("SELECT * FROM consumable_inventory WHERE stockTechnicianVan <= minimumAlertThreshold OR stockCentralWarehouse <= minimumAlertThreshold")
    fun getLowStockItems(): Flow<List<ConsumableInventoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: ConsumableInventoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ConsumableInventoryEntity>)

    @Update
    suspend fun updateItem(item: ConsumableInventoryEntity)

    @Query("UPDATE consumable_inventory SET stockCentralWarehouse = stockCentralWarehouse - :qty, stockTechnicianVan = stockTechnicianVan + :qty WHERE id = :id AND stockCentralWarehouse >= :qty")
    suspend fun transferToVan(id: String, qty: Int): Int

    @Query("UPDATE consumable_inventory SET stockTechnicianVan = stockTechnicianVan - :qty WHERE id = :id AND stockTechnicianVan >= :qty")
    suspend fun consumeFromVan(id: String, qty: Int): Int

    @Query("UPDATE consumable_inventory SET stockCentralWarehouse = stockCentralWarehouse + :qty WHERE id = :id")
    suspend fun restockCentral(id: String, qty: Int)

    @Query("DELETE FROM consumable_inventory WHERE id = :id")
    suspend fun deleteItem(id: String)
}
