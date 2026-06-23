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
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jgd.carapp.ui.theme.*
import kotlin.math.*

private const val START_ANGLE = 135f
private const val SWEEP_ANGLE = 270f

@Composable
fun SpeedometerGauge(
    speed: Float,
    maxSpeed: Float = 220f,
    modifier: Modifier = Modifier
) {
    val animatedSpeed by animateFloatAsState(
        targetValue = speed,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 80f),
        label = "speed"
    )

    val fraction = (animatedSpeed / maxSpeed).coerceIn(0f, 1f)
    val currentSweep = SWEEP_ANGLE * fraction

    val arcColor by animateColorAsState(
        targetValue = when {
            fraction < 0.55f -> ElectricCyan
            fraction < 0.75f -> AmberWarm
            else -> DangerRed
        },
        animationSpec = tween(600),
        label = "arcColor"
    )

    // Subtle pulse at high speed
    val infiniteTransition = rememberInfiniteTransition(label = "speedPulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )
    val effectiveGlowAlpha = if (fraction > 0.75f) pulseAlpha * 0.4f else 0.3f

    val textMeasurer = rememberTextMeasurer()

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.aspectRatio(1f)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val radius = size.minDimension * 0.41f
            val strokeW = size.minDimension * 0.055f
            val arcTopLeft = Offset(cx - radius, cy - radius)
            val arcSize = Size(radius * 2f, radius * 2f)

            // ── Background track ─────────────────────────────────────────
            drawArc(
                color = TrackColor,
                startAngle = START_ANGLE,
                sweepAngle = SWEEP_ANGLE,
                useCenter = false,
                style = Stroke(strokeW, cap = StrokeCap.Round),
                topLeft = arcTopLeft,
                size = arcSize
            )

            // ── Danger zone highlight (last 20%) ─────────────────────────
            drawArc(
                color = DangerRed.copy(alpha = 0.08f),
                startAngle = START_ANGLE + SWEEP_ANGLE * 0.80f,
                sweepAngle = SWEEP_ANGLE * 0.20f,
                useCenter = false,
                style = Stroke(strokeW * 1.1f, cap = StrokeCap.Round),
                topLeft = arcTopLeft,
                size = arcSize
            )

            if (currentSweep > 0.5f) {
                // ── Layered glow (pure Compose — works on software renderer) ──
                // Three concentric arcs with decreasing alpha + increasing width
                // simulate the blur/glow without needing a hardware canvas.
                listOf(
                    0.05f to 4.2f,
                    0.10f to 2.8f,
                    0.18f to 1.8f
                ).forEach { (alpha, widthMult) ->
                    drawArc(
                        color = arcColor.copy(alpha = alpha * (effectiveGlowAlpha / 0.3f)),
                        startAngle = START_ANGLE,
                        sweepAngle = currentSweep,
                        useCenter = false,
                        style = Stroke(strokeW * widthMult, cap = StrokeCap.Round),
                        topLeft = arcTopLeft,
                        size = arcSize
                    )
                }

                // ── Main filled arc ───────────────────────────────────────
                drawArc(
                    color = arcColor,
                    startAngle = START_ANGLE,
                    sweepAngle = currentSweep,
                    useCenter = false,
                    style = Stroke(strokeW, cap = StrokeCap.Round),
                    topLeft = arcTopLeft,
                    size = arcSize
                )

                // ── Specular highlight on top of arc ──────────────────────
                drawArc(
                    color = Color.White.copy(alpha = 0.28f),
                    startAngle = START_ANGLE,
                    sweepAngle = currentSweep,
                    useCenter = false,
                    style = Stroke(strokeW * 0.18f, cap = StrokeCap.Round),
                    topLeft = arcTopLeft,
                    size = arcSize
                )

                // ── Bright tip dot ────────────────────────────────────────
                val tipRad = Math.toRadians((START_ANGLE + currentSweep).toDouble())
                val tipX = cx + radius * cos(tipRad).toFloat()
                val tipY = cy + radius * sin(tipRad).toFloat()
                drawCircle(arcColor.copy(alpha = 0.5f), strokeW * 1.1f, Offset(tipX, tipY))
                drawCircle(Color.White, strokeW * 0.3f, Offset(tipX, tipY))
            }

            // ── Tick marks ────────────────────────────────────────────────
            val tickCount = 22
            for (i in 0..tickCount) {
                val f = i.toFloat() / tickCount
                val angle = START_ANGLE + SWEEP_ANGLE * f
                val rad = Math.toRadians(angle.toDouble())
                val isMajor = i % 2 == 0
                val outerR = radius - strokeW * 0.7f
                val tickLen = if (isMajor) outerR * 0.12f else outerR * 0.06f

                val tickColor = when {
                    f <= fraction && fraction >= 0.75f -> DangerRed.copy(alpha = 0.8f)
                    f <= fraction && fraction >= 0.55f -> AmberWarm.copy(alpha = 0.8f)
                    f <= fraction -> ElectricCyan.copy(alpha = 0.6f)
                    i > (tickCount * 0.80).toInt() -> DangerRed.copy(alpha = 0.18f)
                    else -> if (isMajor) Color(0xFF3A3E5C) else Color(0xFF22253A)
                }

                drawLine(
                    color = tickColor,
                    start = Offset(
                        (cx + outerR * cos(rad)).toFloat(),
                        (cy + outerR * sin(rad)).toFloat()
                    ),
                    end = Offset(
                        (cx + (outerR - tickLen) * cos(rad)).toFloat(),
                        (cy + (outerR - tickLen) * sin(rad)).toFloat()
                    ),
                    strokeWidth = if (isMajor) 3.5f else 1.5f
                )
            }

            // ── Arc numeric labels (0, 60, 120, 180, 220) ─────────────────
            listOf(0f, 60f, 120f, 180f, 220f).forEach { v ->
                val f = v / maxSpeed
                val angle = START_ANGLE + SWEEP_ANGLE * f
                val rad = Math.toRadians(angle.toDouble())
                val labelR = radius - strokeW * 1.9f
                val lx = cx + labelR * cos(rad).toFloat()
                val ly = cy + labelR * sin(rad).toFloat()
                val label = textMeasurer.measure(
                    v.toInt().toString(),
                    TextStyle(
                        color = if (f <= fraction) arcColor.copy(alpha = 0.9f) else Color(0xFF404460),
                        fontSize = (size.minDimension / density * 0.036f).sp,
                        fontWeight = FontWeight.Medium
                    )
                )
                drawText(
                    textLayoutResult = label,
                    topLeft = Offset(lx - label.size.width / 2f, ly - label.size.height / 2f)
                )
            }

            // ── Center decorative ring ────────────────────────────────────
            drawCircle(
                color = Color(0xFF151830),
                radius = radius * 0.46f,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = DividerColor.copy(alpha = 0.5f),
                radius = radius * 0.46f,
                center = Offset(cx, cy),
                style = Stroke(1.5f)
            )
        }

        // ── Overlay: digital speed readout ────────────────────────────────
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.offset(y = 6.dp)
        ) {
            Text(
                text = animatedSpeed.toInt().toString(),
                style = TextStyle(
                    color = Color.White,
                    fontSize = 66.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-3).sp
                )
            )
            Text(
                text = "km/h",
                style = TextStyle(
                    color = TextMuted,
                    fontSize = 12.sp,
                    letterSpacing = 4.sp,
                    fontWeight = FontWeight.Light
                )
            )
        }
    }
}
