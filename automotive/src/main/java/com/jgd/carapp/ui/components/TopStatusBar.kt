package com.jgd.carapp.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jgd.carapp.ui.theme.*

@Composable
fun TopStatusBar(
    time: String,
    date: String,
    batteryLevel: Float,
    isNatsConnected: Boolean,
    uxMode: String,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A0B18), Color(0x00000000))
                )
            )
            .padding(horizontal = 20.dp)
    ) {
        // Left: App identity + UX mode
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "CARAPP",
                style = TextStyle(
                    color = ElectricCyan,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 4.sp
                )
            )
            UxModeChip(uxMode)
        }

        // Center: Time + Date
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = time,
                style = TextStyle(
                    color = TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp
                )
            )
            Text(
                text = date,
                style = TextStyle(
                    color = TextMuted,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp,
                    fontWeight = FontWeight.Light
                )
            )
        }

        // Right: Status icons
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // NATS connectivity dot
            NatsIndicatorDot(isNatsConnected)

            // WiFi
            Icon(
                imageVector = Icons.Rounded.Wifi,
                contentDescription = "WiFi",
                tint = TextSecondary,
                modifier = Modifier.size(16.dp)
            )

            // Battery
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.BatteryChargingFull,
                    contentDescription = "Battery",
                    tint = when {
                        batteryLevel > 50f -> NeonGreen
                        batteryLevel > 20f -> AmberWarm
                        else -> DangerRed
                    },
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${batteryLevel.toInt()}%",
                    style = TextStyle(
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }
    }
}

@Composable
private fun UxModeChip(mode: String) {
    val (label, color) = when (mode) {
        "DRIVING" -> "DRIVING" to ElectricCyan
        else -> "PARKED" to NeonGreen
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(5.dp)
                .background(color, CircleShape)
        )
        Text(
            text = label,
            style = TextStyle(color = color, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        )
    }
}

@Composable
private fun NatsIndicatorDot(connected: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "natsDot")
    val alpha by infiniteTransition.animateFloat(
        initialValue = if (connected) 0.4f else 0.2f,
        targetValue = if (connected) 1f else 0.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "natsAlpha"
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .background(
                    if (connected) NeonGreen.copy(alpha = alpha) else DangerRed.copy(alpha = alpha),
                    CircleShape
                )
        )
        Text(
            text = "NATS",
            style = TextStyle(
                color = if (connected) NeonGreen.copy(alpha = 0.8f) else DangerRed.copy(alpha = 0.6f),
                fontSize = 9.sp,
                letterSpacing = 1.sp,
                fontWeight = FontWeight.Medium
            )
        )
    }
}
