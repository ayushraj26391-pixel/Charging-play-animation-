package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.StatusBarBatteryStyle
import com.example.model.StatusBarNetworkStyle
import com.example.model.StatusBarTimeStyle
import com.example.ui.components.CustomStatusBarPreview
import com.example.viewmodel.ChargingPlayUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StatusBarScreen(
    uiState: ChargingPlayUiState,
    onSelectBatteryStyle: (StatusBarBatteryStyle) -> Unit,
    onSelectNetworkStyle: (StatusBarNetworkStyle) -> Unit,
    onSelectTimeStyle: (StatusBarTimeStyle) -> Unit,
    onToggleDynamicIsland: (Boolean) -> Unit,
    onToggleAutoPlay: (Boolean) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onLaunchFullScreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs = uiState.preferences
    val accent = uiState.activePreset.primaryColor

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Live Status Bar & Dynamic Island Interactive Showcase
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Live Status Bar HUD", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "Tap the Dynamic Island pill to expand telemetry",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    CustomStatusBarPreview(
                        telemetry = uiState.telemetry,
                        batteryStyle = prefs.batteryStyle,
                        networkStyle = prefs.networkStyle,
                        timeStyle = prefs.timeStyle,
                        dynamicIslandEnabled = prefs.dynamicIslandEnabled,
                        accentColor = accent
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onLaunchFullScreen,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("preview_status_bar_fullscreen"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(" Preview with Charging Play", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Dynamic Island Toggle
        item {
            ToggleCard(
                icon = Icons.Rounded.Tune,
                title = "Dynamic Island Capsule",
                subtitle = "Interactive top notch pill displaying live watts, charging source, and level",
                checked = prefs.dynamicIslandEnabled,
                onCheckedChange = onToggleDynamicIsland,
                testTag = "dynamic_island_switch"
            )
        }

        // Battery Icon Styles
        item {
            StyleSectionCard(
                icon = Icons.Rounded.BatteryChargingFull,
                title = "Battery Icon Style"
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusBarBatteryStyle.entries.forEach { style ->
                        FilterChip(
                            selected = prefs.batteryStyle == style,
                            onClick = { onSelectBatteryStyle(style) },
                            modifier = Modifier.testTag("battery_style_${style.name.lowercase()}"),
                            label = { Text(style.label) }
                        )
                    }
                }
            }
        }

        // Network 5G Styles
        item {
            StyleSectionCard(
                icon = Icons.Rounded.NetworkCheck,
                title = "5G & Signal Indicator"
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusBarNetworkStyle.entries.forEach { style ->
                        FilterChip(
                            selected = prefs.networkStyle == style,
                            onClick = { onSelectNetworkStyle(style) },
                            modifier = Modifier.testTag("network_style_${style.name.lowercase()}"),
                            label = { Text(style.label) }
                        )
                    }
                }
            }
        }

        // Time Styles
        item {
            StyleSectionCard(
                icon = Icons.Rounded.Schedule,
                title = "Clock & Time Style"
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusBarTimeStyle.entries.forEach { style ->
                        FilterChip(
                            selected = prefs.timeStyle == style,
                            onClick = { onSelectTimeStyle(style) },
                            modifier = Modifier.testTag("time_style_${style.name.lowercase()}"),
                            label = { Text(style.label) }
                        )
                    }
                }
            }
        }

        // Behavior & Studio Theme Toggles
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToggleCard(
                    icon = Icons.Rounded.Bolt,
                    title = "Auto-Play on Charger Connect",
                    subtitle = "Automatically launch full-screen Charging Play when cable connects while app is open",
                    checked = prefs.autoPlayOnConnect,
                    onCheckedChange = onToggleAutoPlay,
                    testTag = "auto_play_switch"
                )
                ToggleCard(
                    icon = Icons.Rounded.DarkMode,
                    title = "Obsidian Dark Studio",
                    subtitle = "High-contrast dark interface tailored for neon & OLED charging animations",
                    checked = prefs.darkTheme,
                    onCheckedChange = onToggleDarkTheme,
                    testTag = "dark_theme_switch"
                )
            }
        }
    }
}

@Composable
private fun StyleSectionCard(
    icon: ImageVector,
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(title, style = MaterialTheme.typography.titleMedium)
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
fun ToggleCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(testTag)
            )
        }
    }
}
