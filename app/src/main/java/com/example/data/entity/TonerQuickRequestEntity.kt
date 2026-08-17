package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "toner_quick_requests")
data class TonerQuickRequestEntity(
    @PrimaryKey val id: String,
    val printerId: String,
    val printerModel: String,
    val clientName: String,
    val branchLocation: String,
    val requestedColors: String, // Ej: "K, Y", "K", "CMYK"
    val requestDate: Long,
    val urgency: String, // ALTA, NORMAL
    val status: String // PENDIENTE, DESPACHADO, ENTREGADO
)
