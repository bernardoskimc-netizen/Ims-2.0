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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.entity.PrinterAssetEntity
import com.example.ui.MainViewModel
import com.example.ui.components.CmykTonerRow
import com.example.ui.components.QrScannerDialog
import com.example.ui.components.QuickTonerModal
import com.example.ui.components.StatusBadge
import com.example.ui.navigation.Screen
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.StatusCritical
import com.example.ui.theme.StatusOperational
import com.example.ui.theme.StatusWarning

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onNavigateTo: (Screen) -> Unit,
    modifier: Modifier = Modifier
) {
    val assets by viewModel.allAssets.collectAsStateWithLifecycle()
    val tickets by viewModel.allTickets.collectAsStateWithLifecycle()
    val contracts by viewModel.allContracts.collectAsStateWithLifecycle()
    val pendingTonerRequests by viewModel.pendingTonerRequests.collectAsStateWithLifecycle()

    var showQrScanner by remember { mutableStateOf(false) }
    var selectedQuickTonerAsset by remember { mutableStateOf<PrinterAssetEntity?>(null) }

    val totalAssets = assets.size
    val operationalAssets = assets.count { it.status == "OPERATIVA" }
    val operationalRate = if (totalAssets > 0) (operationalAssets * 100) / totalAssets else 100
    val criticalAlerts = assets.count {
        it.status == "FALLA_CRITICA" || it.tonerLevelBlack < 15 ||
                (it.tonerLevelCyan != null && (it.tonerLevelCyan ?: 100) < 15) ||
                (it.tonerLevelMagenta != null && (it.tonerLevelMagenta ?: 100) < 15) ||
                (it.tonerLevelYellow != null && (it.tonerLevelYellow ?: 100) < 15) ||
                it.wasteTonerLevel >= 80
    }
    val activeTicketsCount = tickets.count { it.status != "CERRADO" }

    if (showQrScanner) {
        QrScannerDialog(
            allAssets = assets,
            onAssetSelected = { asset ->
                showQrScanner = false
                viewModel.selectedAssetId.value = asset.id
                onNavigateTo(Screen.AssetDetail)
            },
            onDismiss = { showQrScanner = false }
        )
    }

    selectedQuickTonerAsset?.let { asset ->
        QuickTonerModal(
            printer = asset,
            onDismiss = { selectedQuickTonerAsset = null },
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
                            text = "PrintOps Manager Pro",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "Centro de Operaciones MPS & Servicio en Terreno",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.triggerManualSync() },
                        modifier = Modifier.testTag("dashboard_sync_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Sync,
                            contentDescription = "Sincronizar Datos (WorkManager)",
                            tint = BrandPrimary
                        )
                    }
                    IconButton(
                        onClick = { showQrScanner = true },
                        modifier = Modifier.testTag("dashboard_qr_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = "Escanear QR Activo",
                            tint = BrandPrimary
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
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 24.dp, top = 8.dp)
        ) {
            // KPI Grid Cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiMetricCard(
                        title = "Flota Activa",
                        value = "$totalAssets",
                        subtitle = "Equipos MPS",
                        icon = Icons.Default.Print,
                        color = BrandPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    KpiMetricCard(
                        title = "Disponibilidad",
                        value = "$operationalRate%",
                        subtitle = "$operationalAssets Operativas",
                        icon = Icons.Default.CheckCircle,
                        color = StatusOperational,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiMetricCard(
                        title = "Alertas Tóner / PM",
                        value = "$criticalAlerts",
                        subtitle = "Requieren atención",
                        icon = Icons.Default.Warning,
                        color = if (criticalAlerts > 0) StatusCritical else StatusOperational,
                        modifier = Modifier.weight(1f)
                    )
                    KpiMetricCard(
                        title = "Tickets Terreno",
                        value = "$activeTicketsCount",
                        subtitle = "En ruta / atención",
                        icon = Icons.Default.Build,
                        color = StatusWarning,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Fast Actions Bar
            item {
                Text(
                    text = "ACCIONES RÁPIDAS DE CAMPO",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickActionButton(
                        title = "Escanear QR",
                        icon = Icons.Default.QrCodeScanner,
                        color = BrandPrimary,
                        modifier = Modifier.weight(1f),
                        onClick = { showQrScanner = true }
                    )
                    QuickActionButton(
                        title = "Lectura OCR",
                        icon = Icons.Default.CameraAlt,
                        color = Color(0xFF0284C7),
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateTo(Screen.MeterReading) }
                    )
                    QuickActionButton(
                        title = "Facturación",
                        icon = Icons.Default.MonetizationOn,
                        color = Color(0xFF0D9488),
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateTo(Screen.Billing) }
                    )
                    QuickActionButton(
                        title = "Camioneta",
                        icon = Icons.Default.LocalShipping,
                        color = Color(0xFF7C3AED),
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateTo(Screen.VanInventory) }
                    )
                }
            }

            // Critical Telemetry Alerts Section
            val machinesNeedingAttention = assets.filter {
                it.status != "OPERATIVA" || it.tonerLevelBlack < 15 ||
                        (it.tonerLevelCyan != null && (it.tonerLevelCyan ?: 100) < 15) ||
                        (it.tonerLevelMagenta != null && (it.tonerLevelMagenta ?: 100) < 15) ||
                        (it.tonerLevelYellow != null && (it.tonerLevelYellow ?: 100) < 15) ||
                        it.wasteTonerLevel >= 80
            }

            if (machinesNeedingAttention.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = StatusCritical,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "EQUIPOS CON TELEMETRÍA CRÍTICA (<15%)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = StatusCritical,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }

                items(machinesNeedingAttention) { asset ->
                    ElevatedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.selectedAssetId.value = asset.id
                                onNavigateTo(Screen.AssetDetail)
                            }
                            .testTag("critical_asset_card_${asset.id}"),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "${asset.brand} ${asset.model}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "${asset.clientName} • ${asset.department}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                StatusBadge(status = asset.status)
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            CmykTonerRow(
                                blackLevel = asset.tonerLevelBlack,
                                cyanLevel = asset.tonerLevelCyan,
                                magentaLevel = asset.tonerLevelMagenta,
                                yellowLevel = asset.tonerLevelYellow,
                                compact = true
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Depósito Residuos: ${asset.wasteTonerLevel}%",
                                    fontSize = 11.sp,
                                    color = if (asset.wasteTonerLevel >= 80) StatusCritical else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = if (asset.wasteTonerLevel >= 80) FontWeight.Bold else FontWeight.Normal
                                )

                                Text(
                                    text = "Pedir Tóner 1-Clic →",
                                    color = BrandPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable { selectedQuickTonerAsset = asset }
                                )
                            }
                        }
                    }
                }
            }

            // Pending Quick Toner Dispatch Requests
            if (pendingTonerRequests.isNotEmpty()) {
                item {
                    Text(
                        text = "SOLICITUDES 1-CLIC DE TÓNER PENDIENTES",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 0.5.sp
                    )
                }

                items(pendingTonerRequests) { req ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Cartuchos: ${req.requestedColors}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "${req.printerModel} • ${req.clientName}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "Despachar",
                                color = BrandPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BrandPrimary.copy(alpha = 0.1f))
                                    .clickable {
                                        viewModel.updateTonerRequestStatus(req.id, "DESPACHADO")
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Recent Service Tickets
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "TICKETS DE TERRENO ACTIVOS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "Ver todos",
                        fontSize = 11.sp,
                        color = BrandPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onNavigateTo(Screen.FieldTickets) }
                    )
                }
            }

            items(tickets.filter { it.status != "CERRADO" }.take(3)) { ticket ->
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
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = ticket.ticketNumber,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                StatusBadge(status = ticket.status)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${ticket.printerModel} • ${ticket.clientName}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            ticket.manufacturerErrorCode?.let { code ->
                                Text(
                                    text = "Código: $code",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = StatusCritical
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun KpiMetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun QuickActionButton(
    title: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .testTag("quick_action_${title.replace(" ", "_").lowercase()}"),
        color = color.copy(alpha = 0.10f),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.20f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = color,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}
