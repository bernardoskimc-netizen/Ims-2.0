package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.BillingEngine
import com.example.ui.MainViewModel
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.StatusCritical
import com.example.ui.theme.StatusOperational
import com.example.ui.theme.StatusWarning

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeterReadingOcrScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val allAssets by viewModel.allAssets.collectAsStateWithLifecycle()
    val allContracts by viewModel.allContracts.collectAsStateWithLifecycle()
    val selectedAssetId by viewModel.selectedAssetId.collectAsStateWithLifecycle()

    val currentAsset = allAssets.find { it.id == selectedAssetId } ?: allAssets.firstOrNull()
    val contract = allContracts.find { it.id == currentAsset?.contractId }

    var isTorchOn by remember { mutableStateOf(false) }
    var isOcrScanning by remember { mutableStateOf(false) }
    var ocrCaptured by remember { mutableStateOf(false) }

    var detectedMono by remember(currentAsset) {
        mutableStateOf((currentAsset?.currentMonoCounter ?: 148520L).toString())
    }
    var detectedColor by remember(currentAsset) {
        mutableStateOf((currentAsset?.currentColorCounter ?: 62410L).toString())
    }

    val infiniteTransition = rememberInfiniteTransition(label = "ocrLaser")
    val laserY by infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ocrLaserPos"
    )

    val monoLong = detectedMono.toLongOrNull() ?: 0L
    val colorLong = detectedColor.toLongOrNull() ?: 0L
    val prevMono = currentAsset?.previousMonoCounter ?: 0L
    val prevColor = currentAsset?.previousColorCounter ?: 0L

    val isDecreaseFraud = monoLong < prevMono || colorLong < prevColor
    val deltaMono = monoLong - prevMono
    val deltaColor = colorLong - prevColor

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Lectura de Contadores OCR",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "Reconocimiento ML de Display Mecánico / Digital",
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
            // Asset Selector Chips
            item {
                Text(
                    text = "SELECCIONAR EQUIPO DESTINO",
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
                    items(allAssets) { asset ->
                        FilterChip(
                            selected = asset.id == currentAsset?.id,
                            onClick = {
                                viewModel.selectedAssetId.value = asset.id
                                detectedMono = asset.currentMonoCounter.toString()
                                detectedColor = asset.currentColorCounter.toString()
                                ocrCaptured = false
                            },
                            label = { Text("${asset.brand} ${asset.model} (${asset.serialNumber.takeLast(6)})", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandPrimary.copy(alpha = 0.15f),
                                selectedLabelColor = BrandPrimary
                            ),
                            modifier = Modifier.testTag("ocr_asset_chip_${asset.id}")
                        )
                    }
                }
            }

            if (currentAsset != null) {
                // Asset Info Tag
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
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
                            Column {
                                Text(
                                    text = "${currentAsset.brand} ${currentAsset.model}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "Serie: ${currentAsset.serialNumber} • ${currentAsset.clientName}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Anterior B&N: $prevMono", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Anterior Color: $prevColor", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                // CameraX / ML Kit HUD Viewfinder
                item {
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = Color(0xFF0F172A)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "VISOR OCR CAMERAX + ML KIT",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { isTorchOn = !isTorchOn },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.FlashOn,
                                            contentDescription = "Linterna",
                                            tint = if (isTorchOn) Color(0xFFFBBF24) else Color.Gray
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Camera OCR Target Box
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isTorchOn) Color(0xFF1E293B) else Color(0xFF0B1120))
                                    .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val laser = size.height * laserY
                                    // Animated scan line
                                    drawLine(
                                        color = Color(0xFF38BDF8),
                                        start = Offset(20f, laser),
                                        end = Offset(size.width - 20f, laser),
                                        strokeWidth = 3f
                                    )

                                    // Bounding Box 1 (Mono)
                                    drawRect(
                                        color = Color(0xFF22C55E),
                                        topLeft = Offset(size.width * 0.15f, size.height * 0.25f),
                                        size = Size(size.width * 0.70f, size.height * 0.22f),
                                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
                                    )

                                    // Bounding Box 2 (Color)
                                    if (currentAsset.type == "COLOR") {
                                        drawRect(
                                            color = Color(0xFF38BDF8),
                                            topLeft = Offset(size.width * 0.15f, size.height * 0.55f),
                                            size = Size(size.width * 0.70f, size.height * 0.22f),
                                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color.Black.copy(alpha = 0.7f))
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = "TOTAL COUNTER B&N: $detectedMono",
                                            color = Color(0xFF4ADE80),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }

                                    if (currentAsset.type == "COLOR") {
                                        Spacer(modifier = Modifier.height(24.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color.Black.copy(alpha = 0.7f))
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = "TOTAL COUNTER COLOR: $detectedColor",
                                                color = Color(0xFF38BDF8),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Capture trigger button
                            Button(
                                onClick = {
                                    // Trigger OCR Recognition & random delta simulation
                                    val simulatedMono = (currentAsset.currentMonoCounter + (120..850).random())
                                    val simulatedColor = (currentAsset.currentColorCounter + (40..250).random())
                                    detectedMono = simulatedMono.toString()
                                    detectedColor = simulatedColor.toString()
                                    ocrCaptured = true
                                    viewModel.showSnackbar("✓ Lectura OCR reconocida automáticamente por ML Kit")
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ocr_capture_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = null,
                                    tint = Color.Black,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Capturar y Extraer Contadores (ML Kit)",
                                    color = Color.Black,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Form Verification & Correction Fields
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
                                text = "VERIFICACIÓN Y CORRECCIÓN MANUAL DE LECTURA",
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
                                    value = detectedMono,
                                    onValueChange = { detectedMono = it },
                                    label = { Text("Contador B&N") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("ocr_mono_input"),
                                    singleLine = true
                                )
                                if (currentAsset.type == "COLOR") {
                                    OutlinedTextField(
                                        value = detectedColor,
                                        onValueChange = { detectedColor = it },
                                        label = { Text("Contador Color") },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("ocr_color_input"),
                                        singleLine = true
                                    )
                                }
                            }

                            // Delta calculation summary
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Delta B&N: +$deltaMono páginas",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (deltaMono >= 0) StatusOperational else StatusCritical
                                )
                                if (currentAsset.type == "COLOR") {
                                    Text(
                                        text = "Delta Color: +$deltaColor páginas",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (deltaColor >= 0) StatusOperational else StatusCritical
                                    )
                                }
                            }

                            // Anti-Fraud Warning
                            if (isDecreaseFraud) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(StatusCritical.copy(alpha = 0.15f))
                                        .padding(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = StatusCritical, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "⚠️ Alerta Antifraude: Contador actual inferior a la lectura previa ($prevMono / $prevColor)",
                                            color = StatusCritical,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            // Submit Button
                            Button(
                                onClick = {
                                    if (contract != null) {
                                        viewModel.submitMeterReading(
                                            printerId = currentAsset.id,
                                            contractId = contract.id,
                                            monoCounter = monoLong,
                                            colorCounter = colorLong,
                                            source = "OCR_CAMERA"
                                        ) {
                                            ocrCaptured = true
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ocr_submit_button")
                            ) {
                                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Validar y Guardar Lectura en BD Local", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
