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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jgd.carapp.ui.theme.*

@Composable
fun BatteryStatusCard(
    level: Float,
    rangeKm: Int,
    isCharging: Boolean,
    modifier: Modifier = Modifier
) {
    val levelColor = when {
        level > 50f -> NeonGreen
        level > 20f -> AmberWarm
        else -> DangerRed
    }

    val animatedLevel by animateFloatAsState(
        targetValue = level / 100f,
        animationSpec = tween(800),
        label = "battery"
    )

    // Charging pulse
    val infiniteTransition = rememberInfiniteTransition(label = "chargePulse")
    val chargePulse by infiniteTransition.animateFloat(
        initialValue = 0.6f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "chargePulse"
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.Battery5Bar,
                    contentDescription = null,
                    tint = levelColor.copy(alpha = if (isCharging) chargePulse else 1f),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "POWER",
                    style = TextStyle(
                        color = TextMuted,
                        fontSize = 10.sp,
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
            if (isCharging) {
                Text(
                    text = "CHARGING",
                    style = TextStyle(
                        color = NeonGreen.copy(alpha = chargePulse),
                        fontSize = 9.sp,
                        letterSpacing = 1.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        // Big percentage
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "${level.toInt()}",
                style = TextStyle(
                    color = levelColor,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-1).sp
                )
            )
            Column(modifier = Modifier.padding(bottom = 6.dp)) {
                Text(
                    text = "%",
                    style = TextStyle(
                        color = levelColor.copy(alpha = 0.7f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
            Spacer(Modifier.weight(1f))
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                Text(
                    text = "$rangeKm",
                    style = TextStyle(
                        color = TextSecondary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Text(
                    text = "km range",
                    style = TextStyle(color = TextMuted, fontSize = 9.sp, letterSpacing = 1.sp)
                )
            }
        }

        // Segmented battery bar
        Row(
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            val segCount = 20
            val filledCount = (animatedLevel * segCount).toInt()
            repeat(segCount) { i ->
                val isFilled = i < filledCount
                val segColor = when {
                    !isFilled -> TrackColor
                    i < segCount * 0.5 -> NeonGreen.copy(alpha = 0.85f)
                    i < segCount * 0.8 -> AmberWarm.copy(alpha = 0.85f)
                    else -> DangerRed.copy(alpha = 0.85f)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(segColor)
                )
            }
        }
    }
}

@Composable
fun ClimateCard(
    insideTemp: Float,
    outsideTemp: Float,
    fanSpeed: Int,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AcUnit,
                contentDescription = null,
                tint = ElectricCyan.copy(alpha = 0.8f),
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "CLIMATE",
                style = TextStyle(
                    color = TextMuted,
                    fontSize = 10.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Medium
                )
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Inside temp
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${insideTemp.toInt()}°",
                    style = TextStyle(
                        color = TextPrimary,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "CABIN",
                    style = TextStyle(color = TextMuted, fontSize = 9.sp, letterSpacing = 1.5.sp)
                )
            }

            // Fan speed dots
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Air,
                    contentDescription = null,
                    tint = ElectricCyan.copy(alpha = 0.6f),
                    modifier = Modifier.size(20.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(5) { i ->
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(
                                    if (i < fanSpeed) ElectricCyan else TrackColor,
                                    CircleShape
                                )
                        )
                    }
                }
                Text(
                    text = "AUTO",
                    style = TextStyle(color = ElectricCyan.copy(alpha = 0.6f), fontSize = 8.sp, letterSpacing = 1.sp)
                )
            }

            // Outside temp
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${outsideTemp.toInt()}°",
                    style = TextStyle(
                        color = TextSecondary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
                Text(
                    text = "OUTSIDE",
                    style = TextStyle(color = TextMuted, fontSize = 9.sp, letterSpacing = 1.sp)
                )
            }
        }
    }
}
