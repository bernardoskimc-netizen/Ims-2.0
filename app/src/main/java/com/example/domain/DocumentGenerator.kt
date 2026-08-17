package com.example.domain

import android.content.Context
import android.content.Intent
import com.example.data.entity.LeasingContractEntity
import com.example.data.entity.PrinterAssetEntity
import com.example.data.entity.ServiceTicketEntity
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DocumentGenerator {
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
    private val currencyFormat = DecimalFormat("$#,##0.00")

    fun generateServiceActText(ticket: ServiceTicketEntity, printer: PrinterAssetEntity?): String {
        val dateStr = dateFormat.format(Date(ticket.serviceDate))
        val completedStr = ticket.completedDate?.let { dateFormat.format(Date(it)) } ?: "En proceso"
        val gpsStr = if (ticket.arrivalLatitude != null && ticket.arrivalLongitude != null) {
            "Lat: ${ticket.arrivalLatitude}, Long: ${ticket.arrivalLongitude} (Verificado en Sede)"
        } else {
            "No registrado"
        }

        return """
=====================================================
    PRINTOPS MANAGER PRO - ACTA DE SERVICIO TÉCNICO
         CONFORMIDAD DE ATENCIÓN EN TERRENO
=====================================================
N° ORDEN DE TRABAJO: ${ticket.ticketNumber}
FECHA INGRESO: $dateStr
FECHA CIERRE:  $completedStr
ESTADO: ${ticket.status} | PRIORIDAD: ${ticket.priority}

--- DATOS DEL CLIENTE Y ACTIVO ---
CLIENTE: ${ticket.clientName}
UBICACIÓN / SEDE: ${ticket.branchLocation}
IMPRESORA / MODELO: ${ticket.printerModel}
SERIE: ${printer?.serialNumber ?: "N/A"}
IP RED: ${printer?.ipAddress ?: "N/A"} | MAC: ${printer?.macAddress ?: "N/A"}

--- DETALLE DEL SERVICIO Y DIAGNÓSTICO ---
CATEGORÍA: ${ticket.incidentCategory}
CÓDIGO ERROR FABRICANTE: ${ticket.manufacturerErrorCode ?: "Sin código"}
FALLA REPORTADA:
"${ticket.reportedIssue}"

DIAGNÓSTICO TÉCNICO & SOLUCIÓN:
"${ticket.diagnosisNotes ?: "En diagnóstico técnico"}"

--- CHECKLIST TÉCNICO PREVENTIVO ---
[${if (ticket.checklistOpticsCleaned) "X" else " "}] 1. Limpieza óptica de cristales y escáner láser.
[${if (ticket.checklistRollersInspected) "X" else " "}] 2. Inspección y limpieza de rodillos pick-up / arrastre.
[${if (ticket.checklistFuserChecked) "X" else " "}] 3. Revisión de película térmica y rodillo de presión de fusor.
[${if (ticket.checklistCmykPatternPrinted) "X" else " "}] 4. Impresión de patrón de calibración y registro CMYK.

--- REPUESTOS / CONSUMIBLES UTILIZADOS ---
${if (ticket.replacedPartsJson != "[]") ticket.replacedPartsJson else "Ninguno requerido"}

--- GEOLOCALIZACIÓN Y CHECK-IN ---
GPS CHECK-IN: $gpsStr
TÉCNICO A CARGO: ${ticket.technicianName ?: "Técnico Asignado"} (ID: ${ticket.technicianId ?: "TECH-01"})

--- FIRMA Y CONFORMIDAD DEL CLIENTE ---
FIRMANTE: ${ticket.clientSignerName ?: "Pendiente"}
CARGO: ${ticket.signerRole ?: "Pendiente"}
DNI / RUT: ${ticket.signerDni ?: "Pendiente"}
ESTADO FIRMA: ${if (!ticket.clientSignatureBase64.isNullOrBlank()) "✓ FIRMADO DIGITALMENTE EN PANTALLA" else "PENDIENTE DE FIRMA"}

Documento formal generado automáticamente por PrintOps Manager Pro Enterprise MPS.
=====================================================
        """.trimIndent()
    }

    fun generateBillingProformaText(
        contract: LeasingContractEntity,
        printer: PrinterAssetEntity,
        calculation: BillingCalculationResult
    ): String {
        val dateStr = dateFormat.format(Date())
        return """
=====================================================
    PRINTOPS MANAGER PRO - PROFORMA DE LIQUIDACIÓN
         FACTURACIÓN MENSUAL DE ARRIENDO MPS
=====================================================
CONTRATO N°: ${contract.contractNumber}
CLIENTE: ${contract.clientName}
FECHA EMISIÓN: $dateStr
MODELO CONTRATADO: ${contract.billingModel}

--- ACTIVO ASOCIADO ---
EQUIPO: ${printer.brand} ${printer.model}
N° SERIE: ${printer.serialNumber}
DEPARTAMENTO / SEDE: ${printer.department} - ${printer.branchLocation}

--- AUDITORÍA Y LECTURA DE CONTADORES ---
• CONTADOR B&N:
  Actual: ${calculation.currentMono} | Anterior: ${calculation.previousMono}
  Páginas Reales: ${calculation.actualMonoPages} pág
  Franquicia Incluida: ${calculation.includedMono} pág
  Excedente Facturable: ${calculation.excessMonoPages} pág

• CONTADOR COLOR:
  Actual: ${calculation.currentColor} | Anterior: ${calculation.previousColor}
  Páginas Reales: ${calculation.actualColorPages} pág
  Franquicia Incluida: ${calculation.includedColor} pág
  Excedente Facturable: ${calculation.excessColorPages} pág

--- DETALLE FINANCIERO LIQUIDACIÓN ---
Renta Base Mensual:       ${currencyFormat.format(calculation.baseMonthlyFee)}
Costo Excedente B&N:      ${currencyFormat.format(calculation.excessMonoCost)}
Costo Excedente Color:    ${currencyFormat.format(calculation.excessColorCost)}
-----------------------------------------------------
SUBTOTAL NETO:            ${currencyFormat.format(calculation.subtotal)}
IVA (19%):                ${currencyFormat.format(calculation.taxAmount)}
=====================================================
TOTAL A FACTURAR:         ${currencyFormat.format(calculation.totalInvoice)}
=====================================================
${calculation.fraudMessage?.let { "\nADVERTENCIA DE AUDITORÍA:\n$it\n" } ?: "ESTADO DE AUDITORÍA: ✓ APROBADO SIN INCONSISTENCIAS"}

Emitido conforme a términos de SLA y Servicio Gestionado PrintOps Pro.
=====================================================
        """.trimIndent()
    }

    fun shareTextDocument(context: Context, title: String, content: String) {
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TITLE, title)
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, content)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, "Enviar Acta / Proforma vía WhatsApp o Email")
        shareIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(shareIntent)
    }
}
