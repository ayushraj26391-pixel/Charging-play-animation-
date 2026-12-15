package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.BackdropOption
import com.example.model.ChargingSoundOption
import com.example.model.StatusBarBatteryStyle
import com.example.model.StatusBarNetworkStyle
import com.example.model.StatusBarTimeStyle
import com.example.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "charging_play_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val SELECTED_ANIMATION_ID = stringPreferencesKey("selected_animation_id")
        val FAVORITE_IDS = stringSetPreferencesKey("favorite_animation_ids")
        val BATTERY_STYLE = stringPreferencesKey("status_bar_battery_style")
        val NETWORK_STYLE = stringPreferencesKey("status_bar_network_style")
        val TIME_STYLE = stringPreferencesKey("status_bar_time_style")
        val DYNAMIC_ISLAND_ENABLED = booleanPreferencesKey("dynamic_island_enabled")
        val ALARM_ENABLED = booleanPreferencesKey("alarm_enabled")
        val ALARM_THRESHOLD = intPreferencesKey("alarm_threshold_percent")
        val ALARM_VIBRATE = booleanPreferencesKey("alarm_vibrate")
        val CHARGING_SOUND = stringPreferencesKey("charging_sound")
        val BACKDROP_OPTION = stringPreferencesKey("backdrop_option")
        val CUSTOM_PHOTO_URI = stringPreferencesKey("custom_photo_uri")
        val BACKDROP_DIM_ALPHA = floatPreferencesKey("backdrop_dim_alpha")
        val AUTO_PLAY_ON_CONNECT = booleanPreferencesKey("auto_play_on_connect")
        val LOW_POWER_ANIM_MODE = booleanPreferencesKey("low_power_anim_mode")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            selectedAnimationId = prefs[Keys.SELECTED_ANIMATION_ID] ?: "neon_1",
            favoriteAnimationIds = prefs[Keys.FAVORITE_IDS] ?: setOf("neon_1", "iphone_1", "galaxy_1"),
            batteryStyle = enumValueOrDefault(prefs[Keys.BATTERY_STYLE], StatusBarBatteryStyle.PILL),
            networkStyle = enumValueOrDefault(prefs[Keys.NETWORK_STYLE], StatusBarNetworkStyle.FIVE_G_ULTRA),
            timeStyle = enumValueOrDefault(prefs[Keys.TIME_STYLE], StatusBarTimeStyle.BOLD_DIGITAL),
            dynamicIslandEnabled = prefs[Keys.DYNAMIC_ISLAND_ENABLED] ?: true,
            alarmEnabled = prefs[Keys.ALARM_ENABLED] ?: true,
            alarmThresholdPercent = prefs[Keys.ALARM_THRESHOLD] ?: 100,
            alarmVibrate = prefs[Keys.ALARM_VIBRATE] ?: true,
            chargingSound = enumValueOrDefault(prefs[Keys.CHARGING_SOUND], ChargingSoundOption.ELECTRIC_CHIME),
            backdropOption = enumValueOrDefault(prefs[Keys.BACKDROP_OPTION], BackdropOption.NONE),
            customPhotoUri = prefs[Keys.CUSTOM_PHOTO_URI],
            backdropDimAlpha = prefs[Keys.BACKDROP_DIM_ALPHA] ?: 0.45f,
            autoPlayOnConnect = prefs[Keys.AUTO_PLAY_ON_CONNECT] ?: true,
            lowPowerAnimationMode = prefs[Keys.LOW_POWER_ANIM_MODE] ?: false,
            darkTheme = prefs[Keys.DARK_THEME] ?: true
        )
    }

    suspend fun selectAnimation(id: String) {
        context.dataStore.edit { it[Keys.SELECTED_ANIMATION_ID] = id }
    }

    suspend fun toggleFavorite(id: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_IDS] ?: setOf("neon_1", "iphone_1", "galaxy_1")
            prefs[Keys.FAVORITE_IDS] = if (id in current) current - id else current + id
        }
    }

    suspend fun setBatteryStyle(style: StatusBarBatteryStyle) {
        context.dataStore.edit { it[Keys.BATTERY_STYLE] = style.name }
    }

    suspend fun setNetworkStyle(style: StatusBarNetworkStyle) {
        context.dataStore.edit { it[Keys.NETWORK_STYLE] = style.name }
    }

    suspend fun setTimeStyle(style: StatusBarTimeStyle) {
        context.dataStore.edit { it[Keys.TIME_STYLE] = style.name }
    }

    suspend fun setDynamicIslandEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DYNAMIC_ISLAND_ENABLED] = enabled }
    }

    suspend fun setAlarmEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ALARM_ENABLED] = enabled }
    }

    suspend fun setAlarmThreshold(percent: Int) {
        context.dataStore.edit { it[Keys.ALARM_THRESHOLD] = percent.coerceIn(70, 100) }
    }

    suspend fun setAlarmVibrate(vibrate: Boolean) {
        context.dataStore.edit { it[Keys.ALARM_VIBRATE] = vibrate }
    }

    suspend fun setChargingSound(sound: ChargingSoundOption) {
        context.dataStore.edit { it[Keys.CHARGING_SOUND] = sound.name }
    }

    suspend fun setBackdropOption(option: BackdropOption) {
        context.dataStore.edit { it[Keys.BACKDROP_OPTION] = option.name }
    }

    suspend fun setCustomPhotoUri(uri: String?) {
        context.dataStore.edit { prefs ->
            if (uri == null) {
                prefs.remove(Keys.CUSTOM_PHOTO_URI)
                prefs[Keys.BACKDROP_OPTION] = BackdropOption.NONE.name
            } else {
                prefs[Keys.CUSTOM_PHOTO_URI] = uri
                prefs[Keys.BACKDROP_OPTION] = BackdropOption.CUSTOM_PHOTO.name
            }
        }
    }

    suspend fun setBackdropDimAlpha(alpha: Float) {
        context.dataStore.edit { it[Keys.BACKDROP_DIM_ALPHA] = alpha.coerceIn(0.15f, 0.85f) }
    }

    suspend fun setAutoPlayOnConnect(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_PLAY_ON_CONNECT] = enabled }
    }

    suspend fun setLowPowerAnimationMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.LOW_POWER_ANIM_MODE] = enabled }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    private inline fun <reified T : Enum<T>> enumValueOrDefault(raw: String?, default: T): T {
        if (raw == null) return default
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(default)
    }
}
