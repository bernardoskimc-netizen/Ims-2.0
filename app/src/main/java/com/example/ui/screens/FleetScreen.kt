package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FleetScreen(
    viewModel: MainViewModel,
    onNavigateTo: (Screen) -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredAssets by viewModel.filteredAssets.collectAsStateWithLifecycle()
    val allAssets by viewModel.allAssets.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedBrand by viewModel.selectedBrandFilter.collectAsStateWithLifecycle()
    val selectedStatus by viewModel.selectedStatusFilter.collectAsStateWithLifecycle()

    var showQrScanner by remember { mutableStateOf(false) }
    var selectedQuickTonerAsset by remember { mutableStateOf<PrinterAssetEntity?>(null) }

    val brands = listOf("TODOS", "Ricoh", "Xerox", "HP", "Kyocera", "Konica Minolta", "Brother", "Canon")
    val statuses = listOf(
        "TODOS" to "Todos",
        "OPERATIVA" to "Operativas",
        "FALLA_CRITICA" to "Falla Crítica",
        "TONER_BAJO" to "Tóner Bajo",
        "MANTENIMIENTO_PENDIENTE" to "Mantenimiento",
        "EN_BODEGA" to "Bodega"
    )

    if (showQrScanner) {
        QrScannerDialog(
            allAssets = allAssets,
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
                    Text(
                        text = "Parque de Impresoras y Activos",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                actions = {
                    IconButton(
                        onClick = { showQrScanner = true },
                        modifier = Modifier.testTag("fleet_qr_button")
                    ) {
                        Icon(imageVector = Icons.Default.QrCodeScanner, contentDescription = "Escanear QR", tint = BrandPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showQrScanner = true },
                containerColor = BrandPrimary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("fleet_fab_qr")
            ) {
                Icon(imageVector = Icons.Default.QrCodeScanner, contentDescription = "Escanear QR")
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.searchQuery.value = it },
                label = { Text("Buscar por serie, modelo, cliente, IP o área...") },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "Limpiar")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("fleet_search_input"),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            // Brand Filter Chips
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(brands) { brand ->
                    FilterChip(
                        selected = selectedBrand == brand,
                        onClick = { viewModel.selectedBrandFilter.value = brand },
                        label = { Text(brand, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandPrimary.copy(alpha = 0.15f),
                            selectedLabelColor = BrandPrimary
                        ),
                        modifier = Modifier.testTag("filter_brand_$brand")
                    )
                }
            }

            // Status Filter Chips
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(statuses) { (statKey, statLabel) ->
                    FilterChip(
                        selected = selectedStatus == statKey,
                        onClick = { viewModel.selectedStatusFilter.value = statKey },
                        label = { Text(statLabel, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("filter_status_$statKey")
                    )
                }
            }

            // Assets List
            if (filteredAssets.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Print,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No se encontraron impresoras",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "Intente cambiando los filtros de marca o la búsqueda.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(filteredAssets, key = { it.id }) { asset ->
                        PrinterAssetCard(
                            asset = asset,
                            onClick = {
                                viewModel.selectedAssetId.value = asset.id
                                onNavigateTo(Screen.AssetDetail)
                            },
                            onQuickTonerClick = { selectedQuickTonerAsset = asset },
                            onNewReadingClick = {
                                viewModel.selectedAssetId.value = asset.id
                                onNavigateTo(Screen.MeterReading)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PrinterAssetCard(
    asset: PrinterAssetEntity,
    onClick: () -> Unit,
    onQuickTonerClick: () -> Unit,
    onNewReadingClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("asset_card_${asset.id}"),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = asset.brand,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = BrandPrimary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "• ${asset.type}",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = asset.model,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Serie: ${asset.serialNumber}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusBadge(status = asset.status)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "${asset.clientName} • ${asset.branchLocation}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "Ubicación: ${asset.department} | IP: ${asset.ipAddress ?: "Sin IP configurada"}",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            // CMYK Toner Gauges
            CmykTonerRow(
                blackLevel = asset.tonerLevelBlack,
                cyanLevel = asset.tonerLevelCyan,
                magentaLevel = asset.tonerLevelMagenta,
                yellowLevel = asset.tonerLevelYellow,
                compact = true
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Counter Summary and Quick Actions Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Contador B&N: ${asset.currentMonoCounter}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (asset.type == "COLOR") {
                        Text(
                            text = "Contador Color: ${asset.currentColorCounter}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = onQuickTonerClick,
                        modifier = Modifier.testTag("card_quick_toner_${asset.id}")
                    ) {
                        Icon(imageVector = Icons.Default.LocalShipping, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Tóner", fontSize = 11.sp)
                    }

                    TextButton(
                        onClick = onNewReadingClick,
                        modifier = Modifier.testTag("card_new_reading_${asset.id}")
                    ) {
                        Icon(imageVector = Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Lectura", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
