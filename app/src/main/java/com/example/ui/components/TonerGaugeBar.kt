package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.StatusCritical
import com.example.ui.theme.TonerBlack
import com.example.ui.theme.TonerCyan
import com.example.ui.theme.TonerMagenta
import com.example.ui.theme.TonerYellow

@Composable
fun CmykTonerRow(
    blackLevel: Int,
    cyanLevel: Int?,
    magentaLevel: Int?,
    yellowLevel: Int?,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SingleTonerBar(
            label = "K",
            percentage = blackLevel,
            color = TonerBlack,
            modifier = Modifier.weight(1f),
            compact = compact
        )
        if (cyanLevel != null) {
            SingleTonerBar(
                label = "C",
                percentage = cyanLevel,
                color = TonerCyan,
                modifier = Modifier.weight(1f),
                compact = compact
            )
        }
        if (magentaLevel != null) {
            SingleTonerBar(
                label = "M",
                percentage = magentaLevel,
                color = TonerMagenta,
                modifier = Modifier.weight(1f),
                compact = compact
            )
        }
        if (yellowLevel != null) {
            SingleTonerBar(
                label = "Y",
                percentage = yellowLevel,
                color = TonerYellow,
                modifier = Modifier.weight(1f),
                compact = compact
            )
        }
    }
}

@Composable
fun SingleTonerBar(
    label: String,
    percentage: Int,
    color: Color,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val animatedProgress by animateFloatAsState(
        targetValue = (percentage.coerceIn(0, 100) / 100f),
        label = "tonerProgress"
    )
    val isCritical = percentage < 15

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 11.sp else 13.sp,
                color = if (isCritical) StatusCritical else color
            )
            Text(
                text = "$percentage%",
                fontWeight = if (isCritical) FontWeight.ExtraBold else FontWeight.SemiBold,
                fontSize = if (compact) 10.sp else 12.sp,
                color = if (isCritical) StatusCritical else MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        // Progress Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (compact) 6.dp else 10.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedProgress)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (isCritical) StatusCritical else color)
            )
        }
    }
}
