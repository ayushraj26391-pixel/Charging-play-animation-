package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BatteryTelemetry
import com.example.model.StatusBarBatteryStyle
import com.example.model.StatusBarNetworkStyle
import com.example.model.StatusBarTimeStyle
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.VoltLime
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CustomStatusBarPreview(
    telemetry: BatteryTelemetry,
    batteryStyle: StatusBarBatteryStyle,
    networkStyle: StatusBarNetworkStyle,
    timeStyle: StatusBarTimeStyle,
    dynamicIslandEnabled: Boolean,
    accentColor: Color = ElectricCyan,
    onIslandClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    var islandExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(timeStyle) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(if (timeStyle == StatusBarTimeStyle.WITH_SECONDS) 1000L else 15_000L)
        }
    }

    val timePattern = if (timeStyle == StatusBarTimeStyle.WITH_SECONDS) "HH:mm:ss" else "HH:mm"
    val timeText = remember(nowMillis, timePattern) {
        SimpleDateFormat(timePattern, Locale.getDefault()).format(Date(nowMillis))
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF090D18),
        tonalElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(22.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Time slot
                TimeBadge(timeText = timeText, style = timeStyle, accent = accentColor)

                // Dynamic Island compact pill (when enabled)
                if (dynamicIslandEnabled && !islandExpanded) {
                    DynamicIslandPill(
                        telemetry = telemetry,
                        accent = accentColor,
                        expanded = false,
                        onClick = {
                            islandExpanded = !islandExpanded
                            onIslandClick?.invoke()
                        }
                    )
                }

                // Right cluster: Network + Battery
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NetworkBadge(style = networkStyle, accent = accentColor)
                    BatteryBadge(
                        level = telemetry.levelPercent,
                        isCharging = telemetry.isCharging,
                        style = batteryStyle,
                        accent = accentColor
                    )
                }
            }

            // Expanded Dynamic Island View
            AnimatedVisibility(visible = dynamicIslandEnabled && islandExpanded) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    DynamicIslandPill(
                        telemetry = telemetry,
                        accent = accentColor,
                        expanded = true,
                        onClick = { islandExpanded = false }
                    )
                }
            }
        }
    }
}

@Composable
fun DynamicIslandPill(
    telemetry: BatteryTelemetry,
    accent: Color,
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeColor = if (telemetry.isCharging) VoltLime else accent
    Box(
        modifier = modifier
            .testTag("dynamic_island_pill")
            .clip(RoundedCornerShape(26.dp))
            .background(Color.Black)
            .border(1.dp, activeColor.copy(alpha = 0.55f), RoundedCornerShape(26.dp))
            .clickable(onClick = onClick)
            .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow))
            .padding(
                horizontal = if (expanded) 16.dp else 12.dp,
                vertical = if (expanded) 12.dp else 5.dp
            )
    ) {
        if (!expanded) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(activeColor)
                )
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = activeColor,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "${telemetry.levelPercent}%",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(activeColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BatteryChargingFull,
                            contentDescription = null,
                            tint = activeColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (telemetry.isCharging) telemetry.speedTierLabel else "Battery Ready",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                        Text(
                            text = "${telemetry.chargingSource.label} • ${"%.1f".format(telemetry.powerWatts)} W",
                            style = MaterialTheme.typography.labelSmall,
                            color = activeColor
                        )
                    }
                }
                Text(
                    text = "${telemetry.levelPercent}%",
                    style = MaterialTheme.typography.titleLarge,
                    color = activeColor
                )
            }
        }
    }
}

@Composable
private fun TimeBadge(timeText: String, style: StatusBarTimeStyle, accent: Color) {
    when (style) {
        StatusBarTimeStyle.BOLD_DIGITAL -> Text(
            text = timeText,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White
        )
        StatusBarTimeStyle.WITH_SECONDS -> Text(
            text = timeText,
            style = MaterialTheme.typography.labelLarge,
            color = accent
        )
        StatusBarTimeStyle.PILL_BADGE -> Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.18f))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text = timeText,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = accent
            )
        }
        StatusBarTimeStyle.MINIMAL_MONO -> Text(
            text = timeText,
            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.2.sp),
            color = Color.White.copy(alpha = 0.9f)
        )
    }
}

@Composable
private fun NetworkBadge(style: StatusBarNetworkStyle, accent: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        when (style) {
            StatusBarNetworkStyle.FIVE_G_ULTRA -> {
                Icon(Icons.Rounded.SignalCellularAlt, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                Text("5G UW", style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.Bold)
            }
            StatusBarNetworkStyle.FIVE_G_PLUS -> {
                Icon(Icons.Rounded.Wifi, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
                Text("5G+", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
            }
            StatusBarNetworkStyle.LTE_PRO -> {
                Icon(Icons.Rounded.SignalCellularAlt, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                Text("LTE", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
            }
            StatusBarNetworkStyle.SIGNAL_BARS -> {
                Icon(Icons.Rounded.SignalCellularAlt, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
                Icon(Icons.Rounded.Wifi, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
            }
            StatusBarNetworkStyle.MINIMAL_DOT -> {
                repeat(4) { idx ->
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(if (idx < 3) accent else Color.White.copy(alpha = 0.25f))
                    )
                }
            }
        }
    }
}

@Composable
private fun BatteryBadge(
    level: Int,
    isCharging: Boolean,
    style: StatusBarBatteryStyle,
    accent: Color
) {
    val fillColor = if (isCharging) VoltLime else accent
    when (style) {
        StatusBarBatteryStyle.PILL -> {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(fillColor.copy(alpha = 0.18f))
                    .border(1.dp, fillColor.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 7.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (isCharging) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, tint = fillColor, modifier = Modifier.size(12.dp))
                }
                Text("$level%", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
        StatusBarBatteryStyle.VERTICAL_BAR -> {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier
                        .width(10.dp)
                        .height(18.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(3.dp))
                        .padding(2.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((14 * (level / 100f)).dp.coerceAtLeast(2.dp))
                            .background(fillColor, RoundedCornerShape(2.dp))
                    )
                }
                Text("$level%", style = MaterialTheme.typography.labelSmall, color = Color.White)
            }
        }
        StatusBarBatteryStyle.RING -> {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .border(2.dp, fillColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("$level", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = Color.White)
            }
        }
        StatusBarBatteryStyle.NEON_BOLT -> {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Icon(Icons.Rounded.Bolt, contentDescription = null, tint = fillColor, modifier = Modifier.size(16.dp))
                Text("$level%", style = MaterialTheme.typography.labelSmall, color = fillColor, fontWeight = FontWeight.Bold)
            }
        }
        StatusBarBatteryStyle.PERCENT_CAPSULE -> {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(fillColor)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text("$level%", style = MaterialTheme.typography.labelSmall, color = Color(0xFF060911), fontWeight = FontWeight.Bold)
            }
        }
        StatusBarBatteryStyle.CLASSIC -> {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier
                        .width(24.dp)
                        .height(12.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.75f), RoundedCornerShape(3.dp))
                        .padding(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width((20 * (level / 100f)).dp.coerceAtLeast(2.dp))
                            .height(8.dp)
                            .background(fillColor, RoundedCornerShape(1.5.dp))
                    )
                }
                Text("$level%", style = MaterialTheme.typography.labelSmall, color = Color.White)
            }
        }
    }
}
