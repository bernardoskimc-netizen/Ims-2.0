package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.MainViewModel
import com.example.ui.components.CmykTonerRow
import com.example.ui.components.CreateTicketDialog
import com.example.ui.components.HardwareLifeTelemetrySection
import com.example.ui.components.QuickTonerModal
import com.example.ui.components.StatusBadge
import com.example.ui.navigation.Screen
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.StatusOperational
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssetDetailScreen(
    viewModel: MainViewModel,
    onNavigateTo: (Screen) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedAssetId by viewModel.selectedAssetId.collectAsStateWithLifecycle()
    val allAssets by viewModel.allAssets.collectAsStateWithLifecycle()
    val asset = allAssets.find { it.id == selectedAssetId } ?: allAssets.firstOrNull()

    val allTickets by viewModel.allTickets.collectAsStateWithLifecycle()
    val assetTickets = allTickets.filter { it.printerId == asset?.id }

    val allReadings by viewModel.allReadings.collectAsStateWithLifecycle()
    val assetReadings = allReadings.filter { it.printerId == asset?.id }

    val allContracts by viewModel.allContracts.collectAsStateWithLifecycle()
    val contract = allContracts.find { it.id == asset?.contractId }

    var showTicketDialog by remember { mutableStateOf(false) }
    var showQuickTonerModal by remember { mutableStateOf(false) }

    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    if (asset == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Activo no encontrado.")
        }
        return
    }

    if (showTicketDialog) {
        CreateTicketDialog(
            printer = asset,
            onDismiss = { showTicketDialog = false },
            onSubmit = { priority, category, errorCode, reportedIssue ->
                viewModel.createServiceTicket(asset, priority, category, errorCode, reportedIssue)
            }
        )
    }

    if (showQuickTonerModal) {
        QuickTonerModal(
            printer = asset,
            onDismiss = { showQuickTonerModal = false },
            onRequestSubmitted = { colors ->
                viewModel.requestQuickToner(asset, colors)
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "${asset.brand} ${asset.model}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Ficha Técnica MPS • ID: ${asset.id}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showQuickTonerModal = true },
                        modifier = Modifier.testTag("asset_detail_quick_toner_icon")
                    ) {
                        Icon(imageVector = Icons.Default.LocalShipping, contentDescription = "Pedir Tóner", tint = BrandPrimary)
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
            // General Header Info Card
            item {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = asset.brand.uppercase(),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    color = BrandPrimary,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = asset.model,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp
                                )
                                Text(
                                    text = "N° Serie: ${asset.serialNumber}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            StatusBadge(status = asset.status)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Location & Network Details
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Cliente: ${asset.clientName}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Sede: ${asset.branchLocation}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Departamento / Piso: ${asset.department}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(
                                        text = "IP: ${asset.ipAddress ?: "No asignada"}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "MAC: ${asset.macAddress ?: "N/A"}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // CMYK Toner Gauges
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "NIVELES DE TÓNER CMYK",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandPrimary,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "Pedir Tóner 1-Clic",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandPrimary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(BrandPrimary.copy(alpha = 0.1f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .clickable { showQuickTonerModal = true }
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        CmykTonerRow(
                            blackLevel = asset.tonerLevelBlack,
                            cyanLevel = asset.tonerLevelCyan,
                            magentaLevel = asset.tonerLevelMagenta,
                            yellowLevel = asset.tonerLevelYellow,
                            compact = false
                        )
                    }
                }
            }

            // Wear Telemetry Section
            item {
                HardwareLifeTelemetrySection(
                    wasteTonerLevel = asset.wasteTonerLevel,
                    drumLifeLevel = asset.drumLifeLevel,
                    fuserLifeLevel = asset.fuserLifeLevel,
                    pickupRollerLifeLevel = asset.pickupRollerLifeLevel
                )
            }

            // Live Counters & Audit Box
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Text(
                            text = "ESTADO DE CONTADORES MECÁNICOS / LÓGICOS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandPrimary,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Contador Actual B&N:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${asset.currentMonoCounter} pág", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("Anterior: ${asset.previousMonoCounter}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (asset.type == "COLOR") {
                                Column {
                                    Text("Contador Actual Color:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("${asset.currentColorCounter} pág", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text("Anterior: ${asset.previousColorCounter}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }

                        val monoDelta = asset.currentMonoCounter - asset.previousMonoCounter
                        val colorDelta = asset.currentColorCounter - asset.previousColorCounter
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Consumo Período Actual: +$monoDelta B&N | +$colorDelta Color",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = StatusOperational
                        )
                    }
                }
            }

            // Quick Operational Buttons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.selectedAssetId.value = asset.id
                            onNavigateTo(Screen.MeterReading)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("detail_btn_reading")
                    ) {
                        Icon(imageVector = Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Tomar Lectura", fontSize = 12.sp)
                    }

                    Button(
                        onClick = { showTicketDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("detail_btn_ticket")
                    ) {
                        Icon(imageVector = Icons.Default.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Abrir Ticket", fontSize = 12.sp)
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = {
                        if (contract != null) {
                            viewModel.selectedContractId.value = contract.id
                        }
                        viewModel.selectedAssetId.value = asset.id
                        onNavigateTo(Screen.Billing)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("detail_btn_billing")
                ) {
                    Icon(imageVector = Icons.Default.MonetizationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Calcular Liquidación / Factura del Contrato")
                }
            }

            // Service History Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "HISTORIAL DE TICKETS Y SERVICIO (${assetTickets.size})",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            if (assetTickets.isEmpty()) {
                item {
                    Text(
                        text = "Sin intervenciones técnicas registradas para este equipo.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(assetTickets) { ticket ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.selectedTicketId.value = ticket.id
                                onNavigateTo(Screen.TicketDetail)
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${ticket.ticketNumber} • ${ticket.incidentCategory}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                StatusBadge(status = ticket.status)
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = ticket.reportedIssue,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                        }
                    }
                }
            }

            // Meter Readings History
            item {
                Text(
                    text = "HISTORIAL DE LECTURAS Y AUDITORÍAS (${assetReadings.size})",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 0.5.sp
                )
            }

            items(assetReadings) { reading ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Lectura: ${reading.monoCounter} B&N / ${reading.colorCounter} Color",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Text(
                                text = "Fecha: ${dateFormat.format(Date(reading.readingDate))} • Vía ${reading.source}",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "+${reading.monoPagesDiff + reading.colorPagesDiff} pág",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = BrandPrimary
                        )
                    }
                }
            }
        }
    }
}
