package com.jgd.carapp.ui.dashboard

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jgd.carapp.ui.components.*
import com.jgd.carapp.ui.theme.*

@Composable
fun DashboardScreen(vm: DashboardViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()

    // Animated background gradient
    val infiniteTransition = rememberInfiniteTransition(label = "bg")
    val bgShift by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(20000, easing = LinearEasing)),
        label = "bgShift"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF0A0D22),
                        Color(0xFF06070E)
                    ),
                    center = Offset(0.3f + bgShift * 0.05f, 0.4f),
                    radius = 1200f
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            // ── Status bar ───────────────────────────────────────────────
            TopStatusBar(
                time = state.time,
                date = state.date,
                batteryLevel = state.batteryLevel,
                isNatsConnected = state.isNatsConnected,
                uxMode = state.uxMode
            )

            // ── Main 3-zone layout ────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {

                // ── LEFT: Instrument cluster ─────────────────────────────
                InstrumentCluster(
                    state = state,
                    modifier = Modifier.weight(0.30f)
                )

                // ── CENTER: Hub ──────────────────────────────────────────
                CenterHub(
                    state = state,
                    onPlayPause = vm::onPlayPause,
                    onNext = vm::onNextTrack,
                    onPrevious = vm::onPreviousTrack,
                    modifier = Modifier.weight(0.42f)
                )

                // ── RIGHT: Status ────────────────────────────────────────
                StatusPanel(
                    state = state,
                    modifier = Modifier.weight(0.28f)
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// LEFT ZONE: Instrument Cluster
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun InstrumentCluster(
    state: DashboardUiState,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxHeight()
    ) {
        // Speedometer hero
        SpeedometerGauge(
            speed = state.speed,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )

        // RPM gauge
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .glassCard(12.dp)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            RpmGauge(rpm = state.rpm, modifier = Modifier.fillMaxWidth())
        }

        // Gear + Trip row
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            // Gear indicator
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(56.dp)
                    .glassCardAccent(ElectricCyan, 12.dp)
            ) {
                Text(
                    text = state.gear,
                    style = TextStyle(
                        color = ElectricCyan,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            // Trip + odometer
            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .glassCard(12.dp)
                    .padding(horizontal = 12.dp)
            ) {
                Text(
                    text = "${"%.1f".format(state.tripDistance)} km",
                    style = TextStyle(
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Text(
                    text = "TRIP A",
                    style = TextStyle(color = TextMuted, fontSize = 9.sp, letterSpacing = 1.5.sp)
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// CENTER ZONE: Hub
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun CenterHub(
    state: DashboardUiState,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxHeight()
    ) {
        // Media player card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .glassCard(16.dp)
                .padding(16.dp)
        ) {
            MediaWidget(
                title = state.currentTrack.title,
                artist = "${state.currentTrack.artist} · ${state.currentTrack.album}",
                progress = state.trackProgress,
                isPlaying = state.isPlaying,
                onPlayPause = onPlayPause,
                onPrevious = onPrevious,
                onNext = onNext
            )
        }

        // Quick actions grid
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            QuickActionButton(
                icon = Icons.Rounded.Navigation,
                label = "NAV",
                accentColor = ElectricCyan,
                modifier = Modifier.weight(1f)
            )
            QuickActionButton(
                icon = Icons.Rounded.Phone,
                label = "CALL",
                accentColor = NeonGreen,
                modifier = Modifier.weight(1f)
            )
            QuickActionButton(
                icon = Icons.Rounded.Apps,
                label = "APPS",
                accentColor = PurpleAccent,
                modifier = Modifier.weight(1f)
            )
            QuickActionButton(
                icon = Icons.Rounded.Home,
                label = "HOME",
                accentColor = AmberWarm,
                modifier = Modifier.weight(1f)
            )
        }

        // NATS live feed card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .glassCardAccent(PurpleAccent, 16.dp)
                .padding(14.dp)
        ) {
            NatsStatusWidget(
                isConnected = state.isNatsConnected,
                messageRate = state.natsMessageRate,
                lastTopic = state.lastSignalTopic,
                speed = state.speed,
                rpm = state.rpm
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// RIGHT ZONE: Status panel
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun StatusPanel(
    state: DashboardUiState,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxHeight()
    ) {
        // Battery / power card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .glassCardAccent(NeonGreen, 16.dp)
                .padding(14.dp)
        ) {
            BatteryStatusCard(
                level = state.batteryLevel,
                rangeKm = state.batteryRange,
                isCharging = state.isCharging
            )
        }

        // Climate card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .glassCardAccent(ElectricCyan, 16.dp)
                .padding(14.dp)
        ) {
            ClimateCard(
                insideTemp = state.insideTemp,
                outsideTemp = state.outsideTemp,
                fanSpeed = state.fanSpeed
            )
        }

        // Speed telemetry mini-card
        Spacer(modifier = Modifier.weight(1f))

        // Vehicle info footer
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .glassCard(12.dp)
                .padding(12.dp)
        ) {
            Text(
                text = "VEHICLE",
                style = TextStyle(
                    color = TextMuted,
                    fontSize = 9.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Medium
                )
            )
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                VehicleInfoItem(label = "VIN", value = "VIN123")
                VehicleInfoItem(label = "ODO", value = "24,187 km")
            }
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                VehicleInfoItem(
                    label = "OUTSIDE",
                    value = "${state.outsideTemp.toInt()}°C"
                )
                VehicleInfoItem(
                    label = "MODE",
                    value = state.uxMode,
                    valueColor = if (state.uxMode == "DRIVING") ElectricCyan else NeonGreen
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Shared sub-components
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun QuickActionButton(
    icon: ImageVector,
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .glassCard(12.dp)
            .clickable {}
            .padding(vertical = 12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = accentColor,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            style = TextStyle(
                color = TextMuted,
                fontSize = 9.sp,
                letterSpacing = 1.5.sp,
                fontWeight = FontWeight.Medium
            )
        )
    }
}

@Composable
private fun VehicleInfoItem(
    label: String,
    value: String,
    valueColor: Color = TextSecondary
) {
    Column {
        Text(
            text = label,
            style = TextStyle(color = TextMuted, fontSize = 8.sp, letterSpacing = 1.5.sp)
        )
        Text(
            text = value,
            style = TextStyle(
                color = valueColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace
            )
        )
    }
}
