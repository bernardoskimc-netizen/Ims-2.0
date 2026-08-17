package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "consumable_inventory")
data class ConsumableInventoryEntity(
    @PrimaryKey val id: String,
    val partCode: String,
    val name: String,
    val compatibleBrands: String,
    val category: String, // TONER, DRUM, FUSER, ROLLER, WASTE_BOX
    val stockCentralWarehouse: Int,
    val stockTechnicianVan: Int,
    val minimumAlertThreshold: Int,
    val unitCost: Double
)
