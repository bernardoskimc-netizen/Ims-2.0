package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "meter_readings")
data class MeterReadingEntity(
    @PrimaryKey val id: String,
    val printerId: String,
    val contractId: String,
    val readingDate: Long,
    val monoCounter: Long,
    val colorCounter: Long,
    val source: String, // OCR_CAMERA, MANUAL_FOTO, SNMP_AUTO
    val photoUri: String?,
    val monoPagesDiff: Long,
    val colorPagesDiff: Long,
    val monoExcess: Long,
    val colorExcess: Long,
    val calculatedTotalCost: Double,
    val status: String, // BORRADOR, CONCILIADO, FACTURADO
    val auditFlag: String // OK, WARNING_DECREASE, WARNING_HIGH_SPIKE
)
