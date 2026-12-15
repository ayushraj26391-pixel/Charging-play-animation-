package com.example.model

import androidx.compose.ui.graphics.Color

enum class AnimationCategory(val label: String) {
    ALL("All (100)"),
    NEON("Neon"),
    FIRE("Fire"),
    WATER("Water"),
    GALAXY("Galaxy"),
    IPHONE("iPhone Style"),
    HEART("Heart"),
    RING("Battery Ring"),
    CYBER("Cyber"),
    AURORA("Aurora"),
    MINIMAL("Minimal")
}

enum class AnimationEngineType {
    NEON_PULSE,
    FIRE_VORTEX,
    WATER_WAVE,
    GALAXY_ORBIT,
    IPHONE_MAGSAFE,
    HEART_BEAT,
    BATTERY_RING,
    CYBER_MATRIX,
    AURORA_RIBBON,
    MINIMAL_ARC
}

data class ChargingAnimationPreset(
    val id: String,
    val number: Int,
    val name: String,
    val category: AnimationCategory,
    val engineType: AnimationEngineType,
    val primaryColor: Color,
    val secondaryColor: Color,
    val tertiaryColor: Color,
    val speedMultiplier: Float,
    val ringCount: Int,
    val particleCount: Int,
    val tag: String = ""
)

enum class StatusBarBatteryStyle(val label: String) {
    PILL("Modern Pill"),
    VERTICAL_BAR("Vertical Cell"),
    RING("Orbital Ring"),
    NEON_BOLT("Neon Bolt"),
    PERCENT_CAPSULE("Percent Capsule"),
    CLASSIC("Classic Bar")
}

enum class StatusBarNetworkStyle(val label: String) {
    FIVE_G_ULTRA("5G UW"),
    FIVE_G_PLUS("5G+"),
    LTE_PRO("LTE Pro"),
    SIGNAL_BARS("Bars Only"),
    MINIMAL_DOT("Dot Matrix")
}

enum class StatusBarTimeStyle(val label: String) {
    BOLD_DIGITAL("Bold Digital"),
    WITH_SECONDS("Live Seconds"),
    PILL_BADGE("Pill Clock"),
    MINIMAL_MONO("Mono Clean")
}

enum class ChargingSoundOption(val label: String, val subtitle: String) {
    ELECTRIC_CHIME("Electric Chime", "Crisp rising synth chord"),
    NEON_SYNTH("Neon Synth", "Dual harmonic futuristic pulse"),
    WATER_DROP("Liquid Drop", "Smooth resonant droplet"),
    CLASSIC_DING("Classic Ding", "Warm dual-bell confirmation"),
    POWER_SURGE("Power Surge", "High-energy arpeggio sweep"),
    SILENT("Silent", "Visual animation only")
}

enum class BackdropOption(val label: String) {
    NONE("Pure Obsidian"),
    PRESET_GALAXY("Cosmic Nebula"),
    PRESET_AURORA("Midnight Aurora"),
    CUSTOM_PHOTO("My Photo")
}

enum class ChargingSource(val label: String) {
    NONE("On Battery"),
    AC("Fast AC Adapter"),
    USB("USB Power"),
    WIRELESS("Wireless Pad"),
    DOCK("Dock Power")
}

enum class HealthStatus(val label: String) {
    GOOD("Good"),
    OVERHEAT("Overheat"),
    DEAD("Depleted"),
    OVER_VOLTAGE("Over Voltage"),
    COLD("Cold"),
    UNKNOWN("Normal")
}

data class BatteryTelemetry(
    val levelPercent: Int = 78,
    val isCharging: Boolean = false,
    val isFull: Boolean = false,
    val chargingSource: ChargingSource = ChargingSource.NONE,
    val health: HealthStatus = HealthStatus.GOOD,
    val temperatureCelsius: Float = 31.4f,
    val voltageVolts: Float = 4.18f,
    val currentMa: Int = 0,
    val powerWatts: Float = 0f,
    val technology: String = "Li-ion",
    val capacityMahEstimate: Int = 4800,
    val isSystemPowerSaveMode: Boolean = false,
    val speedHistoryWatts: List<Float> = listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f)
) {
    val speedTierLabel: String
        get() = when {
            !isCharging -> "Discharging"
            powerWatts >= 18f -> "Turbo Charge"
            powerWatts >= 9f -> "Fast Charge"
            powerWatts > 0f -> "Standard Charge"
            else -> if (chargingSource == ChargingSource.AC) "Fast AC" else "Trickle Charge"
        }

    val estimatedMinutesToFull: Int?
        get() {
            if (!isCharging || levelPercent >= 100) return null
            val remainingPercent = (100 - levelPercent).coerceAtLeast(1)
            val effectiveWatts = powerWatts.takeIf { it > 1.5f } ?: when (chargingSource) {
                ChargingSource.AC -> 18f
                ChargingSource.WIRELESS -> 10f
                else -> 5f
            }
            val batteryWh = (capacityMahEstimate / 1000f) * 3.85f
            val remainingWh = batteryWh * (remainingPercent / 100f)
            return ((remainingWh / effectiveWatts) * 60f).toInt().coerceIn(1, 360)
        }
}

data class UserPreferences(
    val selectedAnimationId: String = "neon_1",
    val favoriteAnimationIds: Set<String> = setOf("neon_1", "iphone_1", "galaxy_1"),
    val batteryStyle: StatusBarBatteryStyle = StatusBarBatteryStyle.PILL,
    val networkStyle: StatusBarNetworkStyle = StatusBarNetworkStyle.FIVE_G_ULTRA,
    val timeStyle: StatusBarTimeStyle = StatusBarTimeStyle.BOLD_DIGITAL,
    val dynamicIslandEnabled: Boolean = true,
    val alarmEnabled: Boolean = true,
    val alarmThresholdPercent: Int = 100,
    val alarmVibrate: Boolean = true,
    val chargingSound: ChargingSoundOption = ChargingSoundOption.ELECTRIC_CHIME,
    val backdropOption: BackdropOption = BackdropOption.NONE,
    val customPhotoUri: String? = null,
    val backdropDimAlpha: Float = 0.45f,
    val autoPlayOnConnect: Boolean = true,
    val lowPowerAnimationMode: Boolean = false,
    val darkTheme: Boolean = true
)
