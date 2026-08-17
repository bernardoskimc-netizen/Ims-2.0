package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.BillingEngine
import com.example.domain.DocumentGenerator
import com.example.ui.MainViewModel
import com.example.ui.components.StatusBadge
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.StatusCritical
import com.example.ui.theme.StatusOperational
import com.example.ui.theme.StatusWarning
import java.text.DecimalFormat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillingCalculatorScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val allContracts by viewModel.allContracts.collectAsStateWithLifecycle()
    val allAssets by viewModel.allAssets.collectAsStateWithLifecycle()
    val selectedContractId by viewModel.selectedContractId.collectAsStateWithLifecycle()

    val currentContract = allContracts.find { it.id == selectedContractId } ?: allContracts.firstOrNull()
    val associatedPrinter = allAssets.find { it.contractId == currentContract?.id } ?: allAssets.firstOrNull()

    var inputMono by remember(associatedPrinter) {
        mutableStateOf((associatedPrinter?.currentMonoCounter ?: 150000L).toString())
    }
    var inputColor by remember(associatedPrinter) {
        mutableStateOf((associatedPrinter?.currentColorCounter ?: 65000L).toString())
    }
    var prevMono by remember(associatedPrinter) {
        mutableStateOf((associatedPrinter?.previousMonoCounter ?: 143200L).toString())
    }
    var prevColor by remember(associatedPrinter) {
        mutableStateOf((associatedPrinter?.previousColorCounter ?: 60950L).toString())
    }

    val currencyFormat = remember { DecimalFormat("$#,##0.00") }

    val billingResult by remember(currentContract, inputMono, inputColor, prevMono, prevColor) {
        derivedStateOf {
            if (currentContract != null) {
                val mono = inputMono.toLongOrNull() ?: 0L
                val color = inputColor.toLongOrNull() ?: 0L
                val pMono = prevMono.toLongOrNull() ?: 0L
                val pColor = prevColor.toLongOrNull() ?: 0L
                BillingEngine.calculateSettlement(currentContract, mono, color, pMono, pColor)
            } else null
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Liquidación y Facturación MPS",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "Cálculo de Clics, Excedentes y Auditoría Antifraude",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp)
        ) {
            // Contract Selector Chips
            item {
                Text(
                    text = "SELECCIONE CONTRATO LEASING / CLIENTE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(allContracts) { ctr ->
                        FilterChip(
                            selected = ctr.id == currentContract?.id,
                            onClick = {
                                viewModel.selectedContractId.value = ctr.id
                                val printer = allAssets.find { it.contractId == ctr.id }
                                if (printer != null) {
                                    viewModel.selectedAssetId.value = printer.id
                                }
                            },
                            label = { Text("${ctr.clientName} (${ctr.contractNumber})", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandPrimary.copy(alpha = 0.15f),
                                selectedLabelColor = BrandPrimary
                            ),
                            modifier = Modifier.testTag("contract_chip_${ctr.id}")
                        )
                    }
                }
            }

            if (currentContract != null) {
                // Contract Details Summary Card
                item {
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = currentContract.clientName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Text(
                                        text = "Contrato: ${currentContract.contractNumber} • SLA: ${currentContract.slaHours}h",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                StatusBadge(status = currentContract.status)
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Modelo de Facturación:", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = when (currentContract.billingModel) {
                                            "RENTA_MAS_EXCEDENTES" -> "Renta Fija + Clics Excedentes"
                                            "COSTO_POR_CLIC" -> "Costo por Clic Puro (Uso)"
                                            "BOLSA_COMPARTIDA" -> "Bolsa Compartida"
                                            else -> currentContract.billingModel
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = BrandPrimary
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Renta Base:", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        currencyFormat.format(currentContract.baseMonthlyFee),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Franquicia: ${currentContract.includedMonoPages} B&N / ${currentContract.includedColorPages} Color",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Excedente: ${currencyFormat.format(currentContract.costPerExcessMono)} B&N | ${currencyFormat.format(currentContract.costPerExcessColor)} Color",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                // Interactive Counter Inputs for Audit & Simulation
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "LECTURAS DE CONTADORES PARA LIQUIDACIÓN",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandPrimary,
                                letterSpacing = 0.5.sp
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = prevMono,
                                    onValueChange = { prevMono = it },
                                    label = { Text("B&N Anterior") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("input_prev_mono"),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = inputMono,
                                    onValueChange = { inputMono = it },
                                    label = { Text("B&N Actual") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("input_curr_mono"),
                                    singleLine = true
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = prevColor,
                                    onValueChange = { prevColor = it },
                                    label = { Text("Color Anterior") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("input_prev_color"),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = inputColor,
                                    onValueChange = { inputColor = it },
                                    label = { Text("Color Actual") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("input_curr_color"),
                                    singleLine = true
                                )
                            }
                        }
                    }
                }

                // Anti-Fraud & Inconsistency Warnings
                billingResult?.let { res ->
                    if (res.fraudWarningDecrease || res.fraudWarningHighSpike) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (res.fraudWarningDecrease) StatusCritical.copy(alpha = 0.15f) else StatusWarning.copy(alpha = 0.15f))
                                    .border(
                                        1.dp,
                                        if (res.fraudWarningDecrease) StatusCritical else StatusWarning,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .padding(14.dp)
                            ) {
                                Row(verticalAlignment = Alignment.Top) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = "Alerta",
                                        tint = if (res.fraudWarningDecrease) StatusCritical else StatusWarning,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = res.fraudMessage ?: "Inconsistencia de auditoría detectada",
                                        color = if (res.fraudWarningDecrease) StatusCritical else StatusWarning,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    } else {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(StatusOperational.copy(alpha = 0.10f))
                                    .border(1.dp, StatusOperational.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    .padding(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Audit OK",
                                        tint = StatusOperational,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "✓ Auditoría Antifraude Aprobada: Secuencia incremental coherente.",
                                        color = StatusOperational,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    // Financial Settlement Breakdown Card
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "DESGLOSE DE FACTURACIÓN MENSUAL",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = BrandPrimary,
                                        letterSpacing = 0.5.sp
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ReceiptLong,
                                        contentDescription = null,
                                        tint = BrandPrimary
                                    )
                                }

                                Text(
                                    text = res.formulaSummary,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                                // Mono detail row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Consumo B&N (${res.actualMonoPages} pág - Incluye ${res.includedMono}):", fontSize = 12.sp)
                                    Text(
                                        "${res.excessMonoPages} excedentes = ${currencyFormat.format(res.excessMonoCost)}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                // Color detail row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Consumo Color (${res.actualColorPages} pág - Incluye ${res.includedColor}):", fontSize = 12.sp)
                                    Text(
                                        "${res.excessColorPages} excedentes = ${currencyFormat.format(res.excessColorCost)}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                // Base fee row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Renta Base Mensual Fija:", fontSize = 12.sp)
                                    Text(currencyFormat.format(res.baseMonthlyFee), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }

                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                                // Subtotal
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Subtotal Neto:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Text(currencyFormat.format(res.subtotal), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }

                                // IVA 19%
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("IVA (19%):", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(currencyFormat.format(res.taxAmount), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }

                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                                // Total
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("TOTAL A FACTURAR:", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = BrandSecondary)
                                    Text(
                                        currencyFormat.format(res.totalInvoice),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = BrandPrimary
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Actions Share and Save
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            if (associatedPrinter != null) {
                                                val textDoc = DocumentGenerator.generateBillingProformaText(
                                                    currentContract,
                                                    associatedPrinter,
                                                    res
                                                )
                                                DocumentGenerator.shareTextDocument(
                                                    context,
                                                    "Proforma_Liquidacion_${currentContract.contractNumber}",
                                                    textDoc
                                                )
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("share_proforma_button")
                                    ) {
                                        Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Compartir Proforma", fontSize = 12.sp)
                                    }

                                    Button(
                                        onClick = {
                                            if (associatedPrinter != null) {
                                                viewModel.submitMeterReading(
                                                    printerId = associatedPrinter.id,
                                                    contractId = currentContract.id,
                                                    monoCounter = res.currentMono,
                                                    colorCounter = res.currentColor,
                                                    source = "CALCULADORA_MANUAL"
                                                ) {}
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = StatusOperational),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("save_settlement_reading_button")
                                    ) {
                                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Conciliar", fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
