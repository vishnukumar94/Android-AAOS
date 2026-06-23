package com.jgd.carapp.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jgd.carapp.ui.theme.*

@Composable
fun RpmGauge(
    rpm: Float,
    maxRpm: Float = 8000f,
    modifier: Modifier = Modifier
) {
    val animatedRpm by animateFloatAsState(
        targetValue = rpm,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 200f),
        label = "rpm"
    )
    val fraction = (animatedRpm / maxRpm).coerceIn(0f, 1f)

    val barColor by animateColorAsState(
        targetValue = when {
            fraction < 0.55f -> NeonGreen
            fraction < 0.80f -> AmberWarm
            else -> DangerRed
        },
        animationSpec = tween(400),
        label = "rpmColor"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
    ) {
        // Label
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "RPM",
                style = TextStyle(
                    color = TextMuted,
                    fontSize = 10.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Light
                )
            )
        }

        // Segmented bar
        Canvas(
            modifier = Modifier
                .weight(1f)
                .height(20.dp)
        ) {
            val segmentCount = 40
            val segmentWidth = (size.width - (segmentCount - 1) * 3f) / segmentCount
            val filledCount = (fraction * segmentCount).toInt()

            for (i in 0 until segmentCount) {
                val x = i * (segmentWidth + 3f)
                val isFilled = i < filledCount
                val segFraction = i.toFloat() / segmentCount

                val segColor = when {
                    !isFilled -> TrackColor
                    segFraction < 0.55f -> NeonGreen.copy(alpha = 0.85f)
                    segFraction < 0.80f -> AmberWarm.copy(alpha = 0.85f)
                    else -> DangerRed.copy(alpha = 0.85f)
                }

                // Glow on last filled segment
                if (isFilled && i == filledCount - 1) {
                    drawRect(
                        color = barColor.copy(alpha = 0.4f),
                        topLeft = Offset(x - 2f, -2f),
                        size = Size(segmentWidth + 4f, size.height + 4f)
                    )
                }

                drawRect(
                    color = segColor,
                    topLeft = Offset(x, 0f),
                    size = Size(segmentWidth, size.height)
                )
            }
        }

        // Numeric value
        Text(
            text = "${(animatedRpm / 1000f).let { "%.1f".format(it) }}k",
            style = TextStyle(
                color = barColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.5).sp
            )
        )
    }
}
