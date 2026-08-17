package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.StatusCritical
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusOperational
import com.example.ui.theme.StatusRetired
import com.example.ui.theme.StatusWarehouse
import com.example.ui.theme.StatusWarning

@Composable
fun StatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor, label) = when (status) {
        "OPERATIVA" -> Triple(StatusOperational.copy(alpha = 0.15f), StatusOperational, "Operativa")
        "FALLA_CRITICA" -> Triple(StatusCritical.copy(alpha = 0.15f), StatusCritical, "Falla Crítica")
        "MANTENIMIENTO_PENDIENTE" -> Triple(StatusWarning.copy(alpha = 0.15f), StatusWarning, "Mantenimiento Pendiente")
        "TONER_BAJO" -> Triple(StatusWarning.copy(alpha = 0.15f), StatusWarning, "Tóner Bajo (<15%)")
        "EN_BODEGA" -> Triple(StatusWarehouse.copy(alpha = 0.15f), StatusWarehouse, "En Bodega")
        "DE_BAJA" -> Triple(StatusRetired.copy(alpha = 0.15f), StatusRetired, "De Baja")
        // Ticket statuses
        "ABIERTO" -> Triple(StatusCritical.copy(alpha = 0.15f), StatusCritical, "Abierto")
        "ASIGNADO" -> Triple(StatusInfo.copy(alpha = 0.15f), StatusInfo, "Asignado a Técnico")
        "EN_RUTA" -> Triple(StatusWarning.copy(alpha = 0.15f), StatusWarning, "En Ruta (GPS)")
        "EN_ATENCION" -> Triple(StatusInfo.copy(alpha = 0.20f), StatusInfo, "En Atención")
        "ESPERANDO_REPUESTO" -> Triple(StatusWarehouse.copy(alpha = 0.15f), StatusWarehouse, "Esperando Repuesto")
        "CERRADO" -> Triple(StatusOperational.copy(alpha = 0.15f), StatusOperational, "Cerrado / Firmado")
        // Contract statuses
        "ACTIVO" -> Triple(StatusOperational.copy(alpha = 0.15f), StatusOperational, "Contrato Activo")
        "POR_VENCER" -> Triple(StatusWarning.copy(alpha = 0.15f), StatusWarning, "Por Vencer")
        "SUSPENDIDO" -> Triple(StatusCritical.copy(alpha = 0.15f), StatusCritical, "Suspendido")
        else -> Triple(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant, status)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(textColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                color = textColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
