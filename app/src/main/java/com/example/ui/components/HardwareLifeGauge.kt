package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.ui.theme.StatusOperational
import com.example.ui.theme.StatusWarning

@Composable
fun HardwareLifeTelemetrySection(
    wasteTonerLevel: Int,
    drumLifeLevel: Int,
    fuserLifeLevel: Int,
    pickupRollerLifeLevel: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "TELEMETRÍA DE COMPONENTES DE DESGASTE",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = 0.5.sp
        )

        HardwareMeterItem(
            name = "Depósito Residuos (Waste Box)",
            percentage = wasteTonerLevel,
            isInverse = true // High is bad for waste box
        )

        HardwareMeterItem(
            name = "Vida Útil Tambor (Drum Unit)",
            percentage = drumLifeLevel,
            isInverse = false
        )

        HardwareMeterItem(
            name = "Módulo Fusor (Fuser Unit)",
            percentage = fuserLifeLevel,
            isInverse = false
        )

        HardwareMeterItem(
            name = "Rodillos de Arrastre (Pick-up Rollers)",
            percentage = pickupRollerLifeLevel,
            isInverse = false
        )
    }
}

@Composable
fun HardwareMeterItem(
    name: String,
    percentage: Int,
    isInverse: Boolean = false
) {
    val progress = (percentage.coerceIn(0, 100) / 100f)
    val isAlert = if (isInverse) percentage >= 80 else percentage < 20
    val isWarning = if (isInverse) percentage in 60..79 else percentage in 20..35

    val barColor = when {
        isAlert -> StatusCritical
        isWarning -> StatusWarning
        else -> StatusOperational
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = name,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "$percentage% ${if (isAlert) "⚠️ ALERTA" else ""}",
                fontSize = 12.sp,
                fontWeight = if (isAlert) FontWeight.Bold else FontWeight.Normal,
                color = if (isAlert) StatusCritical else MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = barColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}
