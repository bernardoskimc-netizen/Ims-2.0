package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.example.ui.theme.TonerBlack
import com.example.ui.theme.TonerCyan
import com.example.ui.theme.TonerMagenta
import com.example.ui.theme.TonerYellow

@Composable
fun QuickTonerModal(
    printer: PrinterAssetEntity,
    onDismiss: () -> Unit,
    onRequestSubmitted: (String) -> Unit
) {
    var reqBlack by remember { mutableStateOf(printer.tonerLevelBlack < 20) }
    var reqCyan by remember { mutableStateOf(printer.tonerLevelCyan != null && (printer.tonerLevelCyan ?: 100) < 20) }
    var reqMagenta by remember { mutableStateOf(printer.tonerLevelMagenta != null && (printer.tonerLevelMagenta ?: 100) < 20) }
    var reqYellow by remember { mutableStateOf(printer.tonerLevelYellow != null && (printer.tonerLevelYellow ?: 100) < 20) }
    var reqWasteBox by remember { mutableStateOf(printer.wasteTonerLevel >= 80) }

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
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.LocalShipping, contentDescription = "Tóner", tint = BrandPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Solicitud 1-Clic de Tóner",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Cerrar")
                    }
                }

                Text(
                    text = "Equipo: ${printer.brand} ${printer.model}\nUbicación: ${printer.clientName} - ${printer.department}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = "Seleccione los cartuchos o consumibles requeridos:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = reqBlack,
                        onCheckedChange = { reqBlack = it },
                        modifier = Modifier.testTag("check_toner_k")
                    )
                    Text("Tóner Negro (K) - Actual: ${printer.tonerLevelBlack}%", fontWeight = FontWeight.Medium, color = TonerBlack)
                }

                if (printer.type == "COLOR") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Checkbox(
                            checked = reqCyan,
                            onCheckedChange = { reqCyan = it },
                            modifier = Modifier.testTag("check_toner_c")
                        )
                        Text("Tóner Cian (C) - Actual: ${printer.tonerLevelCyan ?: 0}%", fontWeight = FontWeight.Medium, color = TonerCyan)
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Checkbox(
                            checked = reqMagenta,
                            onCheckedChange = { reqMagenta = it },
                            modifier = Modifier.testTag("check_toner_m")
                        )
                        Text("Tóner Magenta (M) - Actual: ${printer.tonerLevelMagenta ?: 0}%", fontWeight = FontWeight.Medium, color = TonerMagenta)
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Checkbox(
                            checked = reqYellow,
                            onCheckedChange = { reqYellow = it },
                            modifier = Modifier.testTag("check_toner_y")
                        )
                        Text("Tóner Amarillo (Y) - Actual: ${printer.tonerLevelYellow ?: 0}%", fontWeight = FontWeight.Medium, color = TonerYellow)
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = reqWasteBox,
                        onCheckedChange = { reqWasteBox = it },
                        modifier = Modifier.testTag("check_waste_box")
                    )
                    Text("Depósito Residuos (Waste Box) - ${printer.wasteTonerLevel}% lleno", fontWeight = FontWeight.Medium)
                }

                Spacer(modifier = Modifier.height(6.dp))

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
                            val items = mutableListOf<String>()
                            if (reqBlack) items.add("K")
                            if (reqCyan) items.add("C")
                            if (reqMagenta) items.add("M")
                            if (reqYellow) items.add("Y")
                            if (reqWasteBox) items.add("Waste Box")

                            if (items.isNotEmpty()) {
                                onRequestSubmitted(items.joinToString(", "))
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                        modifier = Modifier.testTag("submit_quick_toner_button")
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                        Text("Confirmar Pedido")
                    }
                }
            }
        }
    }
}
