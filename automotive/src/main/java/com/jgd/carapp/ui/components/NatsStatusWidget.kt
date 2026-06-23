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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jgd.carapp.ui.theme.*

@Composable
fun NatsStatusWidget(
    isConnected: Boolean,
    messageRate: Int,
    lastTopic: String,
    speed: Float,
    rpm: Float,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "natsAnim")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "natsAlpha"
    )
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f, targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "natsScale"
    )
    val streamOffset by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing)),
        label = "streamOffset"
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        // Header + connection status
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .scale(if (isConnected) pulseScale else 1f)
                        .background(
                            if (isConnected) NeonGreen.copy(alpha = if (isConnected) pulseAlpha else 0.3f)
                            else DangerRed.copy(alpha = 0.5f),
                            CircleShape
                        )
                )
                Text(
                    text = "NATS",
                    style = TextStyle(
                        color = TextMuted,
                        fontSize = 10.sp,
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
            Text(
                text = if (isConnected) "LIVE" else "OFFLINE",
                style = TextStyle(
                    color = if (isConnected) NeonGreen.copy(alpha = pulseAlpha) else DangerRed.copy(alpha = 0.6f),
                    fontSize = 9.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }

        if (isConnected) {
            // Message rate
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "$messageRate",
                    style = TextStyle(
                        color = PurpleAccent,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-1).sp
                    )
                )
                Text(
                    text = "msg/s",
                    style = TextStyle(
                        color = TextMuted,
                        fontSize = 10.sp,
                        letterSpacing = 1.sp
                    )
                )
            }

            // Live signal feed
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                NatsSignalRow(
                    topic = "signals.speed",
                    value = "${"%.1f".format(speed)} km/h",
                    accentColor = ElectricCyan
                )
                NatsSignalRow(
                    topic = "signals.rpm",
                    value = "${rpm.toInt()} rpm",
                    accentColor = NeonGreen
                )
                NatsSignalRow(
                    topic = lastTopic.substringAfterLast("."),
                    value = "active",
                    accentColor = PurpleAccent
                )
            }
        } else {
            Text(
                text = "Reconnecting to\nnats://10.0.2.2:4222",
                style = TextStyle(
                    color = TextMuted,
                    fontSize = 10.sp,
                    lineHeight = 15.sp
                )
            )
        }
    }
}

@Composable
private fun NatsSignalRow(
    topic: String,
    value: String,
    accentColor: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(accentColor.copy(alpha = 0.06f))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = "▶ $topic",
            style = TextStyle(
                color = accentColor.copy(alpha = 0.7f),
                fontSize = 9.sp,
                letterSpacing = 0.5.sp,
                fontFamily = FontFamily.Monospace
            )
        )
        Text(
            text = value,
            style = TextStyle(
                color = TextSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = FontFamily.Monospace
            )
        )
    }
}
