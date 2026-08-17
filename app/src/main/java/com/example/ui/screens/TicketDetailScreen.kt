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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.DocumentGenerator
import com.example.ui.MainViewModel
import com.example.ui.components.SignaturePad
import com.example.ui.components.StatusBadge
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.StatusCritical
import com.example.ui.theme.StatusOperational
import com.example.ui.theme.StatusWarning
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketDetailScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val selectedTicketId by viewModel.selectedTicketId.collectAsStateWithLifecycle()
    val allTickets by viewModel.allTickets.collectAsStateWithLifecycle()
    val allAssets by viewModel.allAssets.collectAsStateWithLifecycle()
    val allInventory by viewModel.allInventory.collectAsStateWithLifecycle()

    val ticket = allTickets.find { it.id == selectedTicketId } ?: allTickets.firstOrNull()
    val associatedPrinter = allAssets.find { it.id == ticket?.printerId }

    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }

    if (ticket == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Ticket no encontrado")
        }
        return
    }

    var diagnosisNotes by remember(ticket) {
        mutableStateOf(ticket.diagnosisNotes ?: "Se realizó desmontaje de unidad fusora, sustitución de rodillo de presión y limpieza de rodillos pick-up.")
    }

    var checkOptics by remember(ticket) { mutableStateOf(ticket.checklistOpticsCleaned) }
    var checkRollers by remember(ticket) { mutableStateOf(ticket.checklistRollersInspected) }
    var checkFuser by remember(ticket) { mutableStateOf(ticket.checklistFuserChecked) }
    var checkCmyk by remember(ticket) { mutableStateOf(ticket.checklistCmykPatternPrinted) }

    var signerName by remember(ticket) { mutableStateOf(ticket.clientSignerName ?: "Ing. Roberto Morales") }
    var signerRole by remember(ticket) { mutableStateOf(ticket.signerRole ?: "Jefe de Soporte TI") }
    var signerDni by remember(ticket) { mutableStateOf(ticket.signerDni ?: "15.420.890-4") }

    var hasSignature by remember(ticket) { mutableStateOf(!ticket.clientSignatureBase64.isNullOrBlank()) }
    var signatureData by remember(ticket) { mutableStateOf(ticket.clientSignatureBase64 ?: "") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Orden de Trabajo ${ticket.ticketNumber}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "${ticket.clientName} • ${ticket.priority}",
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
                        onClick = {
                            val act = DocumentGenerator.generateServiceActText(ticket, associatedPrinter)
                            DocumentGenerator.shareTextDocument(
                                context,
                                "Acta_Servicio_${ticket.ticketNumber}",
                                act
                            )
                        },
                        modifier = Modifier.testTag("share_act_top_button")
                    ) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = "Compartir Acta", tint = BrandPrimary)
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
            contentPadding = PaddingValues(top = 8.dp, bottom = 40.dp)
        ) {
            // General Info Card
            item {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = ticket.printerModel,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "Cliente: ${ticket.clientName}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            StatusBadge(status = ticket.status)
                        }

                        Text(
                            text = "Ubicación: ${ticket.branchLocation}",
                            fontSize = 11.sp
                        )

                        ticket.manufacturerErrorCode?.let { code ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(StatusCritical.copy(alpha = 0.1f))
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = "Código de Falla Fabricante: $code",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = StatusCritical
                                )
                            }
                        }

                        Text(
                            text = "Síntoma Reportado:\n\"${ticket.reportedIssue}\"",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // GPS Check-in & Technician Stepper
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
                            text = "ESTADO DEL FLUJO DE SERVICIO EN TERRENO",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandPrimary,
                            letterSpacing = 0.5.sp
                        )

                        // Status transitions buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = { viewModel.updateTicketStatus(ticket.id, "EN_RUTA") },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("En Ruta", fontSize = 10.sp)
                            }
                            OutlinedButton(
                                onClick = { viewModel.updateTicketStatus(ticket.id, "ESPERANDO_REPUESTO") },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Esperando Repuesto", fontSize = 10.sp)
                            }
                        }

                        // GPS Arrival Button
                        if (ticket.arrivalLatitude == null) {
                            Button(
                                onClick = { viewModel.registerGpsArrival(ticket.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("gps_checkin_button")
                            ) {
                                Icon(imageVector = Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Registrar Llegada GPS en Sede (Check-in)")
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(StatusOperational.copy(alpha = 0.12f))
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = StatusOperational, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "✓ Check-in GPS validado (${ticket.arrivalLatitude}, ${ticket.arrivalLongitude})",
                                    color = StatusOperational,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // Preventive Technical Checklist
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "CHECKLIST TÉCNICO PROTOCOLAR",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandPrimary,
                            letterSpacing = 0.5.sp
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = checkOptics,
                                onCheckedChange = { checkOptics = it },
                                modifier = Modifier.testTag("check_optics")
                            )
                            Text("1. Limpieza óptica de cristales y escáner láser", fontSize = 12.sp)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = checkRollers,
                                onCheckedChange = { checkRollers = it },
                                modifier = Modifier.testTag("check_rollers")
                            )
                            Text("2. Inspección y desengrase de rodillos pick-up", fontSize = 12.sp)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = checkFuser,
                                onCheckedChange = { checkFuser = it },
                                modifier = Modifier.testTag("check_fuser")
                            )
                            Text("3. Revisión de película térmica y rodillo de presión", fontSize = 12.sp)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = checkCmyk,
                                onCheckedChange = { checkCmyk = it },
                                modifier = Modifier.testTag("check_cmyk")
                            )
                            Text("4. Impresión y verificación de patrón CMYK", fontSize = 12.sp)
                        }
                    }
                }
            }

            // Diagnosis & Actions Notes
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "DIAGNÓSTICO TÉCNICO Y PROCEDIMIENTO REALIZADO",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandPrimary,
                            letterSpacing = 0.5.sp
                        )

                        OutlinedTextField(
                            value = diagnosisNotes,
                            onValueChange = { diagnosisNotes = it },
                            label = { Text("Notas de solución y causa raíz") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(90.dp)
                                .testTag("diagnosis_notes_input"),
                            maxLines = 4
                        )
                    }
                }
            }

            // Customer Digital Sign-off & Conformity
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
                            text = "CONFORMIDAD Y RECEPCIÓN DEL CLIENTE",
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
                                value = signerName,
                                onValueChange = { signerName = it },
                                label = { Text("Nombre del Receptor") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("signer_name_input"),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = signerDni,
                                onValueChange = { signerDni = it },
                                label = { Text("DNI / RUT") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("signer_dni_input"),
                                singleLine = true
                            )
                        }

                        OutlinedTextField(
                            value = signerRole,
                            onValueChange = { signerRole = it },
                            label = { Text("Cargo del Receptor en la Empresa") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("signer_role_input"),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Signature Pad
                        SignaturePad(
                            onSignatureChanged = { hasSig, data ->
                                hasSignature = hasSig
                                signatureData = data
                            }
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        // Close Ticket Button
                        Button(
                            onClick = {
                                viewModel.signAndCloseTicket(
                                    ticketId = ticket.id,
                                    signatureBase64 = if (hasSignature) signatureData else "SIGNED_MANUAL_VALID",
                                    signerName = signerName,
                                    signerRole = signerRole,
                                    signerDni = signerDni,
                                    notes = diagnosisNotes
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StatusOperational),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("close_and_sign_ticket_button")
                        ) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Firmar Conformidad y Cerrar Orden de Trabajo", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Share Formal Service Act
            item {
                OutlinedButton(
                    onClick = {
                        val actText = DocumentGenerator.generateServiceActText(ticket, associatedPrinter)
                        DocumentGenerator.shareTextDocument(
                            context,
                            "Acta_Servicio_${ticket.ticketNumber}",
                            actText
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_service_act_button")
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Compartir Acta de Entrega (WhatsApp / Email)")
                }
            }
        }
    }
}
