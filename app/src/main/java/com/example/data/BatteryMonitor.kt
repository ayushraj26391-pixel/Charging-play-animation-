package com.example.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.PowerManager
import com.example.model.BatteryTelemetry
import com.example.model.ChargingSource
import com.example.model.HealthStatus
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs

sealed class BatteryEvent {
    data object PowerConnected : BatteryEvent()
    data object PowerDisconnected : BatteryEvent()
}

class BatteryMonitor(private val context: Context) {

    private val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
    private val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager

    private val _telemetry = MutableStateFlow(readInitialTelemetry())
    val telemetry: StateFlow<BatteryTelemetry> = _telemetry.asStateFlow()

    private val _events = MutableSharedFlow<BatteryEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<BatteryEvent> = _events.asSharedFlow()

    private var registered = false

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_BATTERY_CHANGED -> {
                    _telemetry.value = parseIntent(intent, _telemetry.value.speedHistoryWatts)
                }
                Intent.ACTION_POWER_CONNECTED -> {
                    refreshNow()
                    _events.tryEmit(BatteryEvent.PowerConnected)
                }
                Intent.ACTION_POWER_DISCONNECTED -> {
                    refreshNow()
                    _events.tryEmit(BatteryEvent.PowerDisconnected)
                }
                PowerManager.ACTION_POWER_SAVE_MODE_CHANGED -> {
                    refreshNow()
                }
            }
        }
    }

    fun start() {
        if (registered) return
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
            addAction(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
        }
        val sticky = context.registerReceiver(receiver, filter)
        sticky?.let { _telemetry.value = parseIntent(it, _telemetry.value.speedHistoryWatts) }
        registered = true
    }

    fun stop() {
        if (!registered) return
        runCatching { context.unregisterReceiver(receiver) }
        registered = false
    }

    fun refreshNow() {
        val sticky = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        sticky?.let {
            _telemetry.value = parseIntent(it, _telemetry.value.speedHistoryWatts)
        }
    }

    private fun readInitialTelemetry(): BatteryTelemetry {
        val sticky = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        return if (sticky != null) {
            parseIntent(sticky, listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f))
        } else {
            BatteryTelemetry(
                isSystemPowerSaveMode = powerManager?.isPowerSaveMode == true
            )
        }
    }

    private fun parseIntent(intent: Intent, previousHistory: List<Float>): BatteryTelemetry {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
        val percent = if (level >= 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 75

        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val isFull = status == BatteryManager.BATTERY_STATUS_FULL || percent >= 100

        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
        val source = when {
            (plugged and BatteryManager.BATTERY_PLUGGED_AC) != 0 -> ChargingSource.AC
            (plugged and BatteryManager.BATTERY_PLUGGED_USB) != 0 -> ChargingSource.USB
            (plugged and BatteryManager.BATTERY_PLUGGED_WIRELESS) != 0 -> ChargingSource.WIRELESS
            (plugged and BatteryManager.BATTERY_PLUGGED_DOCK) != 0 -> ChargingSource.DOCK
            isCharging -> ChargingSource.AC
            else -> ChargingSource.NONE
        }

        val healthRaw = intent.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN)
        val health = when (healthRaw) {
            BatteryManager.BATTERY_HEALTH_GOOD -> HealthStatus.GOOD
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> HealthStatus.OVERHEAT
            BatteryManager.BATTERY_HEALTH_DEAD -> HealthStatus.DEAD
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> HealthStatus.OVER_VOLTAGE
            BatteryManager.BATTERY_HEALTH_COLD -> HealthStatus.COLD
            else -> HealthStatus.UNKNOWN
        }

        val tempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 300)
        val tempC = tempTenths / 10f

        val voltageMv = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 4100)
        val voltageV = if (voltageMv > 100) voltageMv / 1000f else voltageMv.toFloat()

        val rawCurrentMicro = batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW) ?: 0
        val currentMa = if (rawCurrentMicro != Int.MIN_VALUE && rawCurrentMicro != 0) {
            val ma = if (abs(rawCurrentMicro) > 20_000) rawCurrentMicro / 1000 else rawCurrentMicro
            abs(ma)
        } else if (isCharging) {
            when (source) {
                ChargingSource.AC -> 2400
                ChargingSource.WIRELESS -> 1500
                ChargingSource.USB -> 900
                else -> 1200
            }
        } else {
            0
        }

        val watts = ((currentMa / 1000f) * voltageV).coerceIn(0f, 150f)
        val updatedHistory = (previousHistory.drop(1) + watts).takeLast(12)

        val tech = intent.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY)?.takeIf { it.isNotBlank() } ?: "Li-ion"
        val chargeCounterUah = batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER) ?: 0
        val estimatedCapMah = if (chargeCounterUah > 100_000 && percent > 5) {
            ((chargeCounterUah / 1000f) / (percent / 100f)).toInt().coerceIn(1500, 10000)
        } else {
            4800
        }

        return BatteryTelemetry(
            levelPercent = percent,
            isCharging = isCharging,
            isFull = isFull,
            chargingSource = source,
            health = health,
            temperatureCelsius = tempC,
            voltageVolts = voltageV,
            currentMa = currentMa,
            powerWatts = watts,
            technology = tech,
            capacityMahEstimate = estimatedCapMah,
            isSystemPowerSaveMode = powerManager?.isPowerSaveMode == true,
            speedHistoryWatts = updatedHistory
        )
    }
}
