package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.AlarmMediaScreen
import com.example.ui.screens.AnimationsScreen
import com.example.ui.screens.BatteryLabScreen
import com.example.ui.screens.FullScreenChargingPlay
import com.example.ui.screens.StatusBarScreen
import com.example.ui.theme.ChargingPlayTheme
import com.example.ui.theme.VoltLime
import com.example.viewmodel.AppTab
import com.example.viewmodel.ChargingPlayViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: ChargingPlayViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            ChargingPlayTheme(darkTheme = uiState.preferences.darkTheme) {
                ChargingPlayAppShell(
                    viewModel = viewModel,
                    uiState = uiState
                )
            }
        }
    }
}

private data class NavItemSpec(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChargingPlayAppShell(
    viewModel: ChargingPlayViewModel,
    uiState: com.example.viewmodel.ChargingPlayUiState
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusBannerMessage) {
        val message = uiState.statusBannerMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearBanner()
        }
    }

    if (!uiState.isFullScreenPlayOpen && uiState.selectedTab != AppTab.ANIMATIONS) {
        BackHandler {
            viewModel.selectTab(AppTab.ANIMATIONS)
        }
    }

    val navItems = remember {
        listOf(
            NavItemSpec(AppTab.ANIMATIONS, R.string.tab_animations, Icons.Filled.Animation, Icons.Outlined.Animation, "nav_animations"),
            NavItemSpec(AppTab.STATUS_BAR, R.string.tab_status_bar, Icons.Filled.Tune, Icons.Outlined.Tune, "nav_status_bar"),
            NavItemSpec(AppTab.ALARM_MEDIA, R.string.tab_alarm, Icons.Filled.NotificationsActive, Icons.Outlined.NotificationsActive, "nav_alarm"),
            NavItemSpec(AppTab.BATTERY_LAB, R.string.tab_battery, Icons.Filled.BatteryChargingFull, Icons.Outlined.BatteryChargingFull, "nav_battery")
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 680.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    TopAppBar(
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    tint = uiState.activePreset.primaryColor
                                )
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        actions = {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (uiState.telemetry.isCharging) {
                                    VoltLime.copy(alpha = 0.16f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (uiState.telemetry.isCharging) {
                                        Icon(
                                            imageVector = Icons.Rounded.Bolt,
                                            contentDescription = null,
                                            tint = VoltLime,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Text(
                                        text = "${uiState.telemetry.levelPercent}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (uiState.telemetry.isCharging) VoltLime else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            IconButton(
                                onClick = viewModel::openFullScreenPlay,
                                modifier = Modifier.testTag("top_bar_play_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = stringResource(R.string.cd_launch_play),
                                    tint = uiState.activePreset.primaryColor
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background
                        )
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            navItems.forEach { item ->
                                val selected = uiState.selectedTab == item.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(item.tab) },
                                    modifier = Modifier.testTag(item.testTag),
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = stringResource(item.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(item.labelRes)) }
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            modifier = Modifier.fillMaxHeight(),
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            navItems.forEach { item ->
                                val selected = uiState.selectedTab == item.tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(item.tab) },
                                    modifier = Modifier.testTag(item.testTag),
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = stringResource(item.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(item.labelRes)) }
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.fillMaxSize()) {
                        // Active Full Battery Alarm Banner when ringing outside full-screen overlay
                        AnimatedVisibility(visible = uiState.isAlarmRinging) {
                            Surface(
                                color = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Rounded.Alarm, contentDescription = null, tint = Color.White)
                                        Text(
                                            text = "Battery Alarm (${uiState.telemetry.levelPercent}%)",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White
                                        )
                                    }
                                    Button(
                                        onClick = viewModel::dismissAlarm,
                                        modifier = Modifier.testTag("banner_stop_alarm_button"),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color.White,
                                            contentColor = Color.Black
                                        )
                                    ) {
                                        Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Text(" Stop", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        when (uiState.selectedTab) {
                            AppTab.ANIMATIONS -> AnimationsScreen(
                                uiState = uiState,
                                onSelectCategory = viewModel::selectCategory,
                                onSearchChange = viewModel::updateSearchQuery,
                                onToggleFavoritesFilter = viewModel::toggleFavoritesFilter,
                                onSelectAnimation = viewModel::selectAnimation,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onLaunchFullScreen = viewModel::openFullScreenPlay
                            )
                            AppTab.STATUS_BAR -> StatusBarScreen(
                                uiState = uiState,
                                onSelectBatteryStyle = viewModel::setBatteryStyle,
                                onSelectNetworkStyle = viewModel::setNetworkStyle,
                                onSelectTimeStyle = viewModel::setTimeStyle,
                                onToggleDynamicIsland = viewModel::setDynamicIslandEnabled,
                                onToggleAutoPlay = viewModel::setAutoPlayOnConnect,
                                onToggleDarkTheme = viewModel::setDarkTheme,
                                onLaunchFullScreen = viewModel::openFullScreenPlay
                            )
                            AppTab.ALARM_MEDIA -> AlarmMediaScreen(
                                uiState = uiState,
                                onToggleAlarm = viewModel::setAlarmEnabled,
                                onThresholdChange = viewModel::setAlarmThreshold,
                                onToggleVibrate = viewModel::setAlarmVibrate,
                                onTestAlarm = viewModel::testFullBatteryAlarm,
                                onDismissAlarm = viewModel::dismissAlarm,
                                onSelectSound = viewModel::selectChargingSound,
                                onTestSound = viewModel::testCurrentSound,
                                onSelectBackdrop = viewModel::setBackdropOption,
                                onSelectCustomPhoto = viewModel::setCustomPhoto,
                                onDimAlphaChange = viewModel::setBackdropDimAlpha
                            )
                            AppTab.BATTERY_LAB -> BatteryLabScreen(
                                uiState = uiState,
                                onRefreshTelemetry = viewModel::refreshBatteryTelemetry,
                                onToggleLowPowerAnimation = viewModel::setLowPowerAnimationMode
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = uiState.isFullScreenPlayOpen,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            FullScreenChargingPlay(
                uiState = uiState,
                onClose = viewModel::closeFullScreenPlay,
                onDismissAlarm = viewModel::dismissAlarm
            )
        }
    }
}
