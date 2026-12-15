package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEngine
import com.example.data.AnimationCatalog
import com.example.data.BatteryEvent
import com.example.data.BatteryMonitor
import com.example.data.PreferencesRepository
import com.example.model.AnimationCategory
import com.example.model.BackdropOption
import com.example.model.BatteryTelemetry
import com.example.model.ChargingAnimationPreset
import com.example.model.ChargingSoundOption
import com.example.model.StatusBarBatteryStyle
import com.example.model.StatusBarNetworkStyle
import com.example.model.StatusBarTimeStyle
import com.example.model.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val route: String) {
    ANIMATIONS("animations"),
    STATUS_BAR("status_bar"),
    ALARM_MEDIA("alarm_media"),
    BATTERY_LAB("battery_lab")
}

data class ChargingPlayUiState(
    val selectedTab: AppTab = AppTab.ANIMATIONS,
    val selectedCategory: AnimationCategory = AnimationCategory.ALL,
    val searchQuery: String = "",
    val onlyFavorites: Boolean = false,
    val telemetry: BatteryTelemetry = BatteryTelemetry(),
    val preferences: UserPreferences = UserPreferences(),
    val isFullScreenPlayOpen: Boolean = false,
    val isAlarmRinging: Boolean = false,
    val statusBannerMessage: String? = null
) {
    val activePreset: ChargingAnimationPreset
        get() = AnimationCatalog.findById(preferences.selectedAnimationId)

    val filteredPresets: List<ChargingAnimationPreset>
        get() = AnimationCatalog.presets.filter { preset ->
            val categoryMatch = selectedCategory == AnimationCategory.ALL || preset.category == selectedCategory
            val favMatch = !onlyFavorites || preset.id in preferences.favoriteAnimationIds
            val queryMatch = searchQuery.isBlank() ||
                preset.name.contains(searchQuery, ignoreCase = true) ||
                preset.category.label.contains(searchQuery, ignoreCase = true)
            categoryMatch && favMatch && queryMatch
        }
}

class ChargingPlayViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application)
    private val batteryMonitor = BatteryMonitor(application)
    private val soundEngine = SoundEngine(application)

    private val _selectedTab = MutableStateFlow(AppTab.ANIMATIONS)
    private val _selectedCategory = MutableStateFlow(AnimationCategory.ALL)
    private val _searchQuery = MutableStateFlow("")
    private val _onlyFavorites = MutableStateFlow(false)
    private val _isFullScreenPlayOpen = MutableStateFlow(false)
    private val _isAlarmRinging = MutableStateFlow(false)
    private val _bannerMessage = MutableStateFlow<String?>(null)

    private var alarmTriggeredForCurrentCharge = false

    private val baseFilterFlow = combine(
        _selectedTab,
        _selectedCategory,
        _searchQuery,
        _onlyFavorites
    ) { tab, category, query, onlyFavs ->
        Quad(tab, category, query, onlyFavs)
    }

    private val overlayFlow = combine(
        _isFullScreenPlayOpen,
        _isAlarmRinging,
        _bannerMessage
    ) { fullPlay, ringing, banner ->
        Triple(fullPlay, ringing, banner)
    }

    val uiState: StateFlow<ChargingPlayUiState> = combine(
        baseFilterFlow,
        batteryMonitor.telemetry,
        prefsRepo.preferencesFlow,
        overlayFlow
    ) { filter, telemetry, prefs, overlay ->
        ChargingPlayUiState(
            selectedTab = filter.first,
            selectedCategory = filter.second,
            searchQuery = filter.third,
            onlyFavorites = filter.fourth,
            telemetry = telemetry,
            preferences = prefs,
            isFullScreenPlayOpen = overlay.first,
            isAlarmRinging = overlay.second,
            statusBannerMessage = overlay.third
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ChargingPlayUiState()
    )

    init {
        batteryMonitor.start()
        observeBatteryEvents()
        observeAlarmThreshold()
    }

    override fun onCleared() {
        super.onCleared()
        batteryMonitor.stop()
        soundEngine.stopAlarm()
    }

    private fun observeBatteryEvents() {
        viewModelScope.launch {
            batteryMonitor.events.collect { event ->
                val prefs = uiState.value.preferences
                when (event) {
                    BatteryEvent.PowerConnected -> {
                        alarmTriggeredForCurrentCharge = false
                        soundEngine.playChargingSound(prefs.chargingSound)
                        if (prefs.autoPlayOnConnect) {
                            _isFullScreenPlayOpen.value = true
                        }
                    }
                    BatteryEvent.PowerDisconnected -> {
                        alarmTriggeredForCurrentCharge = false
                        if (_isAlarmRinging.value) {
                            dismissAlarm()
                        }
                    }
                }
            }
        }
    }

    private fun observeAlarmThreshold() {
        viewModelScope.launch {
            combine(batteryMonitor.telemetry, prefsRepo.preferencesFlow) { telemetry, prefs ->
                telemetry to prefs
            }.collect { (telemetry, prefs) ->
                if (!telemetry.isCharging || telemetry.levelPercent < prefs.alarmThresholdPercent) {
                    alarmTriggeredForCurrentCharge = false
                }
                if (prefs.alarmEnabled &&
                    telemetry.isCharging &&
                    telemetry.levelPercent >= prefs.alarmThresholdPercent &&
                    !alarmTriggeredForCurrentCharge
                ) {
                    alarmTriggeredForCurrentCharge = true
                    triggerAlarm(telemetry.levelPercent, prefs.alarmVibrate)
                }
            }
        }
    }

    private fun triggerAlarm(levelPercent: Int, vibrate: Boolean) {
        _isAlarmRinging.value = true
        soundEngine.startFullBatteryAlarm(vibrate)
        soundEngine.sendBatteryAlarmNotification(levelPercent)
    }

    fun testFullBatteryAlarm() {
        val prefs = uiState.value.preferences
        val level = uiState.value.telemetry.levelPercent
        _isAlarmRinging.value = true
        soundEngine.startFullBatteryAlarm(prefs.alarmVibrate)
        soundEngine.sendBatteryAlarmNotification(level)
    }

    fun dismissAlarm() {
        _isAlarmRinging.value = false
        soundEngine.stopAlarm()
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun selectCategory(category: AnimationCategory) {
        _selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleFavoritesFilter() {
        _onlyFavorites.value = !_onlyFavorites.value
    }

    fun selectAnimation(preset: ChargingAnimationPreset) {
        viewModelScope.launch {
            prefsRepo.selectAnimation(preset.id)
            soundEngine.vibratePulse()
            _bannerMessage.value = "${preset.name} applied"
        }
    }

    fun toggleFavorite(id: String) {
        viewModelScope.launch {
            prefsRepo.toggleFavorite(id)
        }
    }

    fun openFullScreenPlay() {
        _isFullScreenPlayOpen.value = true
        soundEngine.playChargingSound(uiState.value.preferences.chargingSound)
    }

    fun closeFullScreenPlay() {
        _isFullScreenPlayOpen.value = false
    }

    fun setBatteryStyle(style: StatusBarBatteryStyle) {
        viewModelScope.launch { prefsRepo.setBatteryStyle(style) }
    }

    fun setNetworkStyle(style: StatusBarNetworkStyle) {
        viewModelScope.launch { prefsRepo.setNetworkStyle(style) }
    }

    fun setTimeStyle(style: StatusBarTimeStyle) {
        viewModelScope.launch { prefsRepo.setTimeStyle(style) }
    }

    fun setDynamicIslandEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDynamicIslandEnabled(enabled) }
    }

    fun setAlarmEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setAlarmEnabled(enabled) }
    }

    fun setAlarmThreshold(percent: Int) {
        viewModelScope.launch { prefsRepo.setAlarmThreshold(percent) }
    }

    fun setAlarmVibrate(vibrate: Boolean) {
        viewModelScope.launch { prefsRepo.setAlarmVibrate(vibrate) }
    }

    fun selectChargingSound(option: ChargingSoundOption) {
        viewModelScope.launch {
            prefsRepo.setChargingSound(option)
            soundEngine.playChargingSound(option)
        }
    }

    fun testCurrentSound() {
        soundEngine.playChargingSound(uiState.value.preferences.chargingSound)
    }

    fun setBackdropOption(option: BackdropOption) {
        viewModelScope.launch { prefsRepo.setBackdropOption(option) }
    }

    fun setCustomPhoto(uri: Uri?) {
        viewModelScope.launch {
            prefsRepo.setCustomPhotoUri(uri?.toString())
            if (uri != null) {
                _bannerMessage.value = "Custom charging photo updated"
            }
        }
    }

    fun setBackdropDimAlpha(alpha: Float) {
        viewModelScope.launch { prefsRepo.setBackdropDimAlpha(alpha) }
    }

    fun setAutoPlayOnConnect(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setAutoPlayOnConnect(enabled) }
    }

    fun setLowPowerAnimationMode(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setLowPowerAnimationMode(enabled)
            _bannerMessage.value = if (enabled) "Low-Power Animation enabled" else "Full 60fps Glow enabled"
        }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDarkTheme(enabled) }
    }

    fun refreshBatteryTelemetry() {
        batteryMonitor.refreshNow()
    }

    fun clearBanner() {
        _bannerMessage.value = null
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
