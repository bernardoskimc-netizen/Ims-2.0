package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.window.Dialog
import com.example.data.entity.PrinterAssetEntity
import com.example.ui.theme.BrandPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTicketDialog(
    printer: PrinterAssetEntity,
    onDismiss: () -> Unit,
    onSubmit: (priority: String, category: String, errorCode: String?, reportedIssue: String) -> Unit
) {
    var selectedPriority by remember { mutableStateOf("URGENTE") }
    var selectedCategory by remember { mutableStateOf("CODIGO_ERROR_FABRICANTE") }
    var selectedErrorCode by remember {
        mutableStateOf(
            when (printer.brand) {
                "Ricoh" -> "Ricoh SC-542 (Falla Fusor)"
                "Konica Minolta" -> "Konica C-2557 (Densidad Tóner)"
                "Xerox" -> "Xerox 010-327 (Inversor Fusor)"
                "HP" -> "HP 59.F0 (Falla Transferencia)"
                "Kyocera" -> "Kyocera C-6000 (Calentamiento)"
                else -> "Error Genérico"
            }
        )
    }
    var reportedIssue by remember {
        mutableStateOf("La impresora emite mensaje de bloqueo en pantalla y detiene la cola de trabajos en el departamento.")
    }

    var priorityExpanded by remember { mutableStateOf(false) }
    var categoryExpanded by remember { mutableStateOf(false) }

    val priorities = listOf("URGENTE", "ALTA", "NORMAL", "BAJA")
    val categories = listOf(
        "CODIGO_ERROR_FABRICANTE" to "Código de Error del Fabricante",
        "ATASCO_PAPEL" to "Atascos Frecuentes de Papel (Bandeja/ADF)",
        "CALIDAD_IMPRESION" to "Problemas de Calidad (Rayas, Manchas)",
        "MANTENIMIENTO_PREVENTIVO" to "Mantenimiento Preventivo Periódico",
        "REPOSICION_TONER" to "Reposición de Tóner / Residuos",
        "RED_CONECTIVIDAD" to "Falla de Red / IP / Conectividad"
    )

    val brandErrorCodes = when (printer.brand) {
        "Ricoh" -> listOf("Ricoh SC-542 (Falla Fusor)", "Ricoh SC-395 (Error Motor Láser)", "Ricoh SC-670 (Arranque de Motor)", "Ricoh SC-202 (Polígono Espejos)")
        "Konica Minolta" -> listOf("Konica C-2557 (Densidad Tóner)", "Konica C-D010 (Disco Duro)", "Konica C-3721 (Sensor Temperatura)", "Konica C-5102 (Unidad Limpieza)")
        "Xerox" -> listOf("Xerox 010-327 (Inversor Fusor)", "Xerox 062-380 (Lámpara Escáner)", "Xerox 093-912 (Tóner K no detectado)", "Xerox 042-326 (Falla Motor Y)")
        "HP" -> listOf("HP 59.F0 (Falla Transferencia)", "HP 13.00.00 (Atasco Bandeja 2)", "HP 50.4 (Error Fusor Fuser)", "HP 49.XXXX (Error Firmware)")
        "Kyocera" -> listOf("Kyocera C-6000 (Calentamiento)", "Kyocera C-7990 (Depósito Residual Lleno)", "Kyocera C-3100 (Sensor Escáner)")
        else -> listOf("Error Código Fabricante Estándar", "Falla Mecánica General", "Sensor de Papel Sucio")
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp)),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Build, contentDescription = "Ticket", tint = BrandPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Abrir Ticket de Soporte",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Cerrar")
                    }
                }

                Text(
                    text = "Equipo: ${printer.brand} ${printer.model}\nSerie: ${printer.serialNumber} | ${printer.clientName}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Priority Dropdown
                ExposedDropdownMenuBox(
                    expanded = priorityExpanded,
                    onExpandedChange = { priorityExpanded = !priorityExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedPriority,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Nivel de Prioridad") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = priorityExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                            .testTag("priority_dropdown")
                    )
                    ExposedDropdownMenu(
                        expanded = priorityExpanded,
                        onDismissRequest = { priorityExpanded = false }
                    ) {
                        priorities.forEach { p ->
                            DropdownMenuItem(
                                text = { Text(p) },
                                onClick = {
                                    selectedPriority = p
                                    priorityExpanded = false
                                }
                            )
                        }
                    }
                }

                // Category Dropdown
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = !categoryExpanded }
                ) {
                    OutlinedTextField(
                        value = categories.find { it.first == selectedCategory }?.second ?: selectedCategory,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Categoría del Incidente") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                            .testTag("category_dropdown")
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        categories.forEach { (catKey, catLabel) ->
                            DropdownMenuItem(
                                text = { Text(catLabel) },
                                onClick = {
                                    selectedCategory = catKey
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }

                // Manufacturer Error Code Quick Selector
                OutlinedTextField(
                    value = selectedErrorCode,
                    onValueChange = { selectedErrorCode = it },
                    label = { Text("Código de Error de Fabricante (${printer.brand})") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("error_code_input")
                )

                // Reported Issue Description
                OutlinedTextField(
                    value = reportedIssue,
                    onValueChange = { reportedIssue = it },
                    label = { Text("Descripción de la Falla / Síntomas") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .testTag("reported_issue_input"),
                    maxLines = 4
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancelar")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (reportedIssue.isNotBlank()) {
                                onSubmit(selectedPriority, selectedCategory, selectedErrorCode, reportedIssue)
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                        modifier = Modifier.testTag("submit_ticket_button")
                    ) {
                        Text("Despachar Ticket")
                    }
                }
            }
        }
    }
}
