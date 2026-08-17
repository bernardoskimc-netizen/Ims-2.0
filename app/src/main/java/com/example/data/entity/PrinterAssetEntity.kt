package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "printer_assets")
data class PrinterAssetEntity(
    @PrimaryKey val id: String,
    val serialNumber: String,
    val brand: String, // Ricoh, Xerox, HP, Kyocera, Konica Minolta, Brother, Canon, Lexmark, Epson
    val model: String,
    val type: String, // COLOR, MONO
    val clientId: String,
    val clientName: String,
    val branchLocation: String,
    val department: String,
    val ipAddress: String?,
    val macAddress: String?,
    val status: String, // OPERATIVA, FALLA_CRITICA, MANTENIMIENTO_PENDIENTE, TONER_BAJO, EN_BODEGA, DE_BAJA
    val tonerLevelBlack: Int, // 0 - 100%
    val tonerLevelCyan: Int?, // 0 - 100% (null if MONO)
    val tonerLevelMagenta: Int?, // 0 - 100%
    val tonerLevelYellow: Int?, // 0 - 100%
    val wasteTonerLevel: Int, // 0 - 100%
    val drumLifeLevel: Int, // 0 - 100%
    val fuserLifeLevel: Int, // 0 - 100%
    val pickupRollerLifeLevel: Int, // 0 - 100%
    val currentMonoCounter: Long,
    val currentColorCounter: Long,
    val previousMonoCounter: Long,
    val previousColorCounter: Long,
    val lastReadingDate: Long,
    val contractId: String,
    val qrCodeHash: String,
    val latitude: Double? = null,
    val longitude: Double? = null
)
