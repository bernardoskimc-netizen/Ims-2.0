package com.example.domain

import com.example.data.entity.LeasingContractEntity
import java.text.DecimalFormat
import kotlin.math.max

data class BillingCalculationResult(
    val contractId: String,
    val contractNumber: String,
    val clientName: String,
    val billingModel: String,
    val previousMono: Long,
    val currentMono: Long,
    val actualMonoPages: Long,
    val previousColor: Long,
    val currentColor: Long,
    val actualColorPages: Long,
    val includedMono: Int,
    val includedColor: Int,
    val excessMonoPages: Long,
    val excessColorPages: Long,
    val baseMonthlyFee: Double,
    val excessMonoCost: Double,
    val excessColorCost: Double,
    val subtotal: Double,
    val taxAmount: Double, // IVA 19%
    val totalInvoice: Double,
    val fraudWarningDecrease: Boolean,
    val fraudWarningHighSpike: Boolean,
    val formulaSummary: String,
    val fraudMessage: String?
)

object BillingEngine {
    private val currencyFormat = DecimalFormat("$#,##0.00")

    fun calculateSettlement(
        contract: LeasingContractEntity,
        currentMono: Long,
        currentColor: Long,
        previousMono: Long,
        previousColor: Long,
        historicalMonthlyAverage: Long = 4000L
    ): BillingCalculationResult {
        val fraudWarningDecrease = currentMono < previousMono || currentColor < previousColor
        
        val actualMonoPages = max(0L, currentMono - previousMono)
        val actualColorPages = max(0L, currentColor - previousColor)
        val totalDelta = actualMonoPages + actualColorPages

        val fraudWarningHighSpike = if (historicalMonthlyAverage > 0) {
            totalDelta > (historicalMonthlyAverage * 3.0)
        } else false

        val fraudMessage = when {
            fraudWarningDecrease -> "⚠️ ALERTA ANTIFRAUDE: El contador actual es inferior al anterior. Posible manipulación de placa lógica o error de lectura."
            fraudWarningHighSpike -> "⚠️ ALERTA DE CONSUMO ATÍPICO: El volumen mensual excede en >300% el promedio histórico ($historicalMonthlyAverage pág/mes)."
            else -> null
        }

        var baseFee = 0.0
        var excessMonoPages = 0L
        var excessColorPages = 0L
        var excessMonoCost = 0.0
        var excessColorCost = 0.0
        var formulaSummary = ""

        when (contract.billingModel) {
            "RENTA_MAS_EXCEDENTES" -> {
                baseFee = contract.baseMonthlyFee
                excessMonoPages = max(0L, actualMonoPages - contract.includedMonoPages)
                excessColorPages = max(0L, actualColorPages - contract.includedColorPages)
                excessMonoCost = excessMonoPages * contract.costPerExcessMono
                excessColorCost = excessColorPages * contract.costPerExcessColor

                formulaSummary = "Renta Base (${currencyFormat.format(baseFee)}) + " +
                        "Excedente B&N ($excessMonoPages pág × ${currencyFormat.format(contract.costPerExcessMono)}) + " +
                        "Excedente Color ($excessColorPages pág × ${currencyFormat.format(contract.costPerExcessColor)})"
            }
            "COSTO_POR_CLIC" -> {
                baseFee = 0.0
                excessMonoPages = actualMonoPages
                excessColorPages = actualColorPages
                excessMonoCost = actualMonoPages * contract.costPerExcessMono
                excessColorCost = actualColorPages * contract.costPerExcessColor

                formulaSummary = "Costo por Clic Puro: " +
                        "B&N ($actualMonoPages pág × ${currencyFormat.format(contract.costPerExcessMono)}) + " +
                        "Color ($actualColorPages pág × ${currencyFormat.format(contract.costPerExcessColor)})"
            }
            "BOLSA_COMPARTIDA" -> {
                baseFee = contract.baseMonthlyFee
                excessMonoPages = max(0L, actualMonoPages - contract.includedMonoPages)
                excessColorPages = max(0L, actualColorPages - contract.includedColorPages)
                excessMonoCost = excessMonoPages * contract.costPerExcessMono
                excessColorCost = excessColorPages * contract.costPerExcessColor

                formulaSummary = "Bolsa Compartida: Franquicia Unificada " +
                        "(${contract.includedMonoPages} B&N / ${contract.includedColorPages} Color) + Base ${currencyFormat.format(baseFee)}"
            }
            else -> {
                baseFee = contract.baseMonthlyFee
                excessMonoCost = 0.0
                excessColorCost = 0.0
                formulaSummary = "Tarifa Plana Estándar"
            }
        }

        val subtotal = baseFee + excessMonoCost + excessColorCost
        val taxAmount = subtotal * 0.19 // 19% IVA estándar comercial
        val totalInvoice = subtotal + taxAmount

        return BillingCalculationResult(
            contractId = contract.id,
            contractNumber = contract.contractNumber,
            clientName = contract.clientName,
            billingModel = contract.billingModel,
            previousMono = previousMono,
            currentMono = currentMono,
            actualMonoPages = actualMonoPages,
            previousColor = previousColor,
            currentColor = currentColor,
            actualColorPages = actualColorPages,
            includedMono = contract.includedMonoPages,
            includedColor = contract.includedColorPages,
            excessMonoPages = excessMonoPages,
            excessColorPages = excessColorPages,
            baseMonthlyFee = baseFee,
            excessMonoCost = excessMonoCost,
            excessColorCost = excessColorCost,
            subtotal = subtotal,
            taxAmount = taxAmount,
            totalInvoice = totalInvoice,
            fraudWarningDecrease = fraudWarningDecrease,
            fraudWarningHighSpike = fraudWarningHighSpike,
            formulaSummary = formulaSummary,
            fraudMessage = fraudMessage
        )
    }
}
