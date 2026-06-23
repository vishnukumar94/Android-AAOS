package com.jgd.carapp.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary          = ElectricCyan,
    onPrimary        = DeepSpace,
    primaryContainer = Color(0xFF003B55),
    secondary        = PurpleAccent,
    onSecondary      = Color.White,
    tertiary         = NeonGreen,
    background       = DeepSpace,
    surface          = SurfaceDark,
    onBackground     = TextPrimary,
    onSurface        = TextPrimary,
    error            = DangerRed,
    outline          = DividerColor
)

@Composable
fun CarDashboardTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography  = CarTypography,
        content     = content
    )
}

// ── Reusable Modifiers ───────────────────────────────────────────────────────

fun Modifier.glassCard(cornerRadius: Dp = 16.dp): Modifier = this
    .clip(RoundedCornerShape(cornerRadius))
    .background(
        Brush.verticalGradient(
            colors = listOf(GlassHighlight, GlassFill)
        )
    )
    .border(
        width = 1.dp,
        brush = Brush.verticalGradient(
            colors = listOf(GlassBorder, Color(0x08FFFFFF))
        ),
        shape = RoundedCornerShape(cornerRadius)
    )

fun Modifier.glassCardAccent(accentColor: Color, cornerRadius: Dp = 16.dp): Modifier = this
    .clip(RoundedCornerShape(cornerRadius))
    .background(
        Brush.verticalGradient(
            colors = listOf(
                accentColor.copy(alpha = 0.12f),
                accentColor.copy(alpha = 0.05f)
            )
        )
    )
    .border(
        width = 1.dp,
        brush = Brush.verticalGradient(
            colors = listOf(
                accentColor.copy(alpha = 0.35f),
                accentColor.copy(alpha = 0.08f)
            )
        ),
        shape = RoundedCornerShape(cornerRadius)
    )
