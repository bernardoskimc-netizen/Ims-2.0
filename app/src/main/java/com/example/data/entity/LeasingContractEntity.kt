package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "leasing_contracts")
data class LeasingContractEntity(
    @PrimaryKey val id: String,
    val contractNumber: String,
    val clientId: String,
    val clientName: String,
    val billingModel: String, // RENTA_MAS_EXCEDENTES, COSTO_POR_CLIC, BOLSA_COMPARTIDA
    val baseMonthlyFee: Double,
    val includedMonoPages: Int,
    val includedColorPages: Int,
    val costPerExcessMono: Double,
    val costPerExcessColor: Double,
    val billingDayOfMonth: Int,
    val slaHours: Int,
    val startDate: Long,
    val endDate: Long,
    val status: String // ACTIVO, POR_VENCER, SUSPENDIDO
)
