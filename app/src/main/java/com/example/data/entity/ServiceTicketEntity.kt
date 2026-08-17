package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "service_tickets")
data class ServiceTicketEntity(
    @PrimaryKey val id: String,
    val ticketNumber: String,
    val printerId: String,
    val printerModel: String,
    val clientName: String,
    val branchLocation: String,
    val technicianId: String?,
    val technicianName: String?,
    val priority: String, // URGENTE, ALTA, NORMAL, BAJA
    val status: String, // ABIERTO, ASIGNADO, EN_RUTA, EN_ATENCION, ESPERANDO_REPUESTO, CERRADO
    val incidentCategory: String, // ATASCO_PAPEL, CALIDAD_IMPRESION, CODIGO_ERROR_FABRICANTE, MANTENIMIENTO_PREVENTIVO, REPOSICION_TONER, RED_CONECTIVIDAD
    val manufacturerErrorCode: String?, // Ej: Ricoh SC-542, Konica C-2557, Xerox 010-327, HP 59.F0
    val reportedIssue: String,
    val diagnosisNotes: String? = null,
    val checklistOpticsCleaned: Boolean = false,
    val checklistRollersInspected: Boolean = false,
    val checklistFuserChecked: Boolean = false,
    val checklistCmykPatternPrinted: Boolean = false,
    val replacedPartsJson: String = "[]",
    val clientSignatureBase64: String? = null,
    val clientSignerName: String? = null,
    val signerRole: String? = null,
    val signerDni: String? = null,
    val serviceDate: Long,
    val arrivedAtLocationDate: Long? = null,
    val completedDate: Long? = null,
    val arrivalLatitude: Double? = null,
    val arrivalLongitude: Double? = null
)
