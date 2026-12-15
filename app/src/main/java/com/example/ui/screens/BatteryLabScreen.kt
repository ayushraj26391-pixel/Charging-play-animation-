package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.HealthStatus
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.VoltLime
import com.example.viewmodel.ChargingPlayUiState

@Composable
fun BatteryLabScreen(
    uiState: ChargingPlayUiState,
    onRefreshTelemetry: () -> Unit,
    onToggleLowPowerAnimation: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val telemetry = uiState.telemetry
    val statusColor = when {
        telemetry.health == HealthStatus.OVERHEAT -> NeonCoral
        telemetry.isCharging -> VoltLime
        else -> ElectricCyan
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Live Health & Charging Speed Hero
        item {
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${telemetry.levelPercent}%",
                                style = MaterialTheme.typography.displayLarge,
                                color = statusColor
                            )
                            Text(
                                text = "${telemetry.speedTierLabel} • ${telemetry.chargingSource.label}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            val etaText = telemetry.estimatedMinutesToFull?.let { mins ->
                                val h = mins / 60
                                val m = mins % 60
                                if (h > 0) "Est. ${h}h ${m}m to full" else "Est. ${m}m to full"
                            } ?: if (telemetry.isFull) "Battery Fully Charged" else "Unplugged • ${telemetry.technology}"
                            Text(
                                text = etaText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = onRefreshTelemetry,
                            modifier = Modifier.testTag("refresh_telemetry_button")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Refresh battery telemetry")
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Sparkline chart of charging wattage history
                    Text(
                        text = "Live Power Curve (${"%.1f".format(telemetry.powerWatts)} W)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    WattageSparkline(
                        values = telemetry.speedHistoryWatts,
                        lineColor = statusColor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(74.dp)
                    )
                }
            }
        }

        // 2x2 Hardware Telemetry Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TelemetryStatCard(
                        icon = Icons.Rounded.Speed,
                        label = "Charge Speed",
                        value = "${"%.1f".format(telemetry.powerWatts)} W",
                        subvalue = "${telemetry.currentMa} mA",
                        accent = VoltLime,
                        modifier = Modifier.weight(1f)
                    )
                    TelemetryStatCard(
                        icon = Icons.Rounded.Favorite,
                        label = "Battery Health",
                        value = telemetry.health.label,
                        subvalue = telemetry.technology,
                        accent = if (telemetry.health == HealthStatus.GOOD) ElectricCyan else NeonCoral,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TelemetryStatCard(
                        icon = Icons.Rounded.Thermostat,
                        label = "Temperature",
                        value = "${"%.1f".format(telemetry.temperatureCelsius)} °C",
                        subvalue = when {
                            telemetry.temperatureCelsius >= 42f -> "Warm — Cool down"
                            telemetry.temperatureCelsius <= 10f -> "Cold"
                            else -> "Optimal Thermal"
                        },
                        accent = if (telemetry.temperatureCelsius >= 40f) SolarAmber else ElectricCyan,
                        modifier = Modifier.weight(1f)
                    )
                    TelemetryStatCard(
                        icon = Icons.Rounded.Bolt,
                        label = "Voltage & Cap",
                        value = "${"%.2f".format(telemetry.voltageVolts)} V",
                        subvalue = "~${telemetry.capacityMahEstimate} mAh",
                        accent = SolarAmber,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // One-Click Battery Saver Panel
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Rounded.BatterySaver,
                            contentDescription = null,
                            tint = VoltLime,
                            modifier = Modifier.size(28.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("One-Click Battery Saver", style = MaterialTheme.typography.titleLarge)
                            Text(
                                if (telemetry.isSystemPowerSaveMode) {
                                    "Android Battery Saver is currently ACTIVE"
                                } else {
                                    "Reduce background drain or switch animations to eco mode"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (telemetry.isSystemPowerSaveMode) VoltLime else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            val candidates = listOf(
                                Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS),
                                Intent(Intent.ACTION_POWER_USAGE_SUMMARY),
                                Intent(Settings.ACTION_SETTINGS)
                            )
                            for (intent in candidates) {
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                if (intent.resolveActivity(context.packageManager) != null) {
                                    context.startActivity(intent)
                                    break
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("battery_saver_system_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VoltLime,
                            contentColor = Color(0xFF060911)
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.BatterySaver, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (telemetry.isSystemPowerSaveMode) "Manage System Battery Saver" else "Enable System Battery Saver",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // In-App Eco Animation Toggle
        item {
            ToggleCard(
                icon = Icons.Rounded.BatterySaver,
                title = "Eco Animation Mode",
                subtitle = "Halves animation particle density and speed to minimize GPU power draw",
                checked = uiState.preferences.lowPowerAnimationMode,
                onCheckedChange = onToggleLowPowerAnimation,
                testTag = "low_power_anim_switch"
            )
        }
    }
}

@Composable
private fun TelemetryStatCard(
    icon: ImageVector,
    label: String,
    value: String,
    subvalue: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(subvalue, style = MaterialTheme.typography.labelSmall, color = accent)
        }
    }
}

@Composable
private fun WattageSparkline(
    values: List<Float>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF060911)
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 10.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val data = if (values.size >= 2) values else listOf(0f, 0f)
                val maxVal = (data.maxOrNull() ?: 10f).coerceAtLeast(10f)
                val path = Path()
                val fillPath = Path()
                data.forEachIndexed { idx, v ->
                    val x = (idx.toFloat() / (data.size - 1).coerceAtLeast(1)) * size.width
                    val y = size.height - ((v / maxVal).coerceIn(0f, 1f) * (size.height * 0.85f)) - size.height * 0.05f
                    if (idx == 0) {
                        path.moveTo(x, y)
                        fillPath.moveTo(x, size.height)
                        fillPath.lineTo(x, y)
                    } else {
                        path.lineTo(x, y)
                        fillPath.lineTo(x, y)
                    }
                    if (idx == data.lastIndex) {
                        fillPath.lineTo(x, size.height)
                        fillPath.close()
                    }
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(listOf(lineColor.copy(alpha = 0.28f), Color.Transparent))
                )
                drawPath(
                    path = path,
                    color = lineColor,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
                val lastY = size.height - ((data.last() / maxVal).coerceIn(0f, 1f) * (size.height * 0.85f)) - size.height * 0.05f
                drawCircle(color = lineColor, radius = 4.5.dp.toPx(), center = Offset(size.width, lastY))
            }
        }
    }
}
