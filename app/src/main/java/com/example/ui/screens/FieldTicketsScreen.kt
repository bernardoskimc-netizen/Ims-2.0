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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.entity.ServiceTicketEntity
import com.example.ui.MainViewModel
import com.example.ui.components.CreateTicketDialog
import com.example.ui.components.StatusBadge
import com.example.ui.navigation.Screen
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.StatusCritical
import com.example.ui.theme.StatusOperational
import com.example.ui.theme.StatusWarning

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FieldTicketsScreen(
    viewModel: MainViewModel,
    onNavigateTo: (Screen) -> Unit,
    modifier: Modifier = Modifier
) {
    val allTickets by viewModel.allTickets.collectAsStateWithLifecycle()
    val allAssets by viewModel.allAssets.collectAsStateWithLifecycle()

    var statusFilter by remember { mutableStateOf("TODOS") }
    var showCreateDialog by remember { mutableStateOf(false) }

    val statusOptions = listOf(
        "TODOS" to "Todos (${allTickets.size})",
        "ACTIVOS" to "En Curso (${allTickets.count { it.status != "CERRADO" }})",
        "ABIERTO" to "Abiertos",
        "ASIGNADO" to "Asignados",
        "EN_ATENCION" to "En Atención",
        "CERRADO" to "Cerrados (${allTickets.count { it.status == "CERRADO" }})"
    )

    val filteredTickets = allTickets.filter { ticket ->
        when (statusFilter) {
            "TODOS" -> true
            "ACTIVOS" -> ticket.status != "CERRADO"
            else -> ticket.status == statusFilter
        }
    }

    if (showCreateDialog) {
        val defaultPrinter = allAssets.firstOrNull()
        if (defaultPrinter != null) {
            CreateTicketDialog(
                printer = defaultPrinter,
                onDismiss = { showCreateDialog = false },
                onSubmit = { priority, category, errorCode, reportedIssue ->
                    viewModel.createServiceTicket(defaultPrinter, priority, category, errorCode, reportedIssue)
                }
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Gestión de Servicio en Terreno",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "Órdenes de Trabajo, Check-in GPS y Reparación",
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
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = BrandPrimary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("field_fab_new_ticket")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Nuevo Ticket")
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Status Filter Chips
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(statusOptions) { (key, label) ->
                    FilterChip(
                        selected = statusFilter == key,
                        onClick = { statusFilter = key },
                        label = { Text(label, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandPrimary.copy(alpha = 0.15f),
                            selectedLabelColor = BrandPrimary
                        ),
                        modifier = Modifier.testTag("filter_ticket_$key")
                    )
                }
            }

            if (filteredTickets.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = StatusOperational,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No hay órdenes en esta categoría",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredTickets, key = { it.id }) { ticket ->
                        ServiceTicketCard(
                            ticket = ticket,
                            onClick = {
                                viewModel.selectedTicketId.value = ticket.id
                                onNavigateTo(Screen.TicketDetail)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ServiceTicketCard(
    ticket: ServiceTicketEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("ticket_card_${ticket.id}"),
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = ticket.ticketNumber,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = BrandPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    val priorityColor = when (ticket.priority) {
                        "URGENTE" -> StatusCritical
                        "ALTA" -> StatusWarning
                        else -> StatusOperational
                    }
                    Text(
                        text = "• ${ticket.priority}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = priorityColor
                    )
                }
                StatusBadge(status = ticket.status)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "${ticket.printerModel} • ${ticket.clientName}",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = ticket.branchLocation,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            ticket.manufacturerErrorCode?.let { code ->
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Código Fabricante: $code",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = StatusCritical
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = ticket.reportedIssue,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = ticket.technicianName ?: "Sin asignar",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Abrir OT",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandPrimary
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = BrandPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}
