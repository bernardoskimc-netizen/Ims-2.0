package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.entity.PrinterAssetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PrinterAssetDao {
    @Query("SELECT * FROM printer_assets ORDER BY clientName ASC, model ASC")
    fun getAllAssets(): Flow<List<PrinterAssetEntity>>

    @Query("SELECT * FROM printer_assets WHERE id = :id")
    fun getAssetById(id: String): Flow<PrinterAssetEntity?>

    @Query("SELECT * FROM printer_assets WHERE id = :id")
    suspend fun getAssetByIdDirect(id: String): PrinterAssetEntity?

    @Query("SELECT * FROM printer_assets WHERE qrCodeHash = :qrHash OR serialNumber = :qrHash LIMIT 1")
    suspend fun getAssetByQrOrSerial(qrHash: String): PrinterAssetEntity?

    @Query("SELECT * FROM printer_assets WHERE status = :status")
    fun getAssetsByStatus(status: String): Flow<List<PrinterAssetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAsset(asset: PrinterAssetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(assets: List<PrinterAssetEntity>)

    @Update
    suspend fun updateAsset(asset: PrinterAssetEntity)

    @Query("UPDATE printer_assets SET currentMonoCounter = :mono, currentColorCounter = :color, previousMonoCounter = currentMonoCounter, previousColorCounter = currentColorCounter, lastReadingDate = :date WHERE id = :id")
    suspend fun updateCounters(id: String, mono: Long, color: Long, date: Long)

    @Query("UPDATE printer_assets SET tonerLevelBlack = :k, tonerLevelCyan = :c, tonerLevelMagenta = :m, tonerLevelYellow = :y, wasteTonerLevel = :waste WHERE id = :id")
    suspend fun updateTonerLevels(id: String, k: Int, c: Int?, m: Int?, y: Int?, waste: Int)

    @Query("UPDATE printer_assets SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: String)

    @Query("DELETE FROM printer_assets WHERE id = :id")
    suspend fun deleteAsset(id: String)
}
