package com.example.audio

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.R
import com.example.model.ChargingSoundOption
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundEngine(private val context: Context) {

    private val scope = CoroutineScope(Dispatchers.Default)
    private var alarmJob: Job? = null

    fun playChargingSound(option: ChargingSoundOption) {
        if (option == ChargingSoundOption.SILENT) return
        scope.launch {
            when (option) {
                ChargingSoundOption.ELECTRIC_CHIME -> playNotes(listOf(587.33 to 110, 880.0 to 160, 1174.66 to 240))
                ChargingSoundOption.NEON_SYNTH -> playNotes(listOf(440.0 to 100, 659.25 to 120, 987.77 to 220))
                ChargingSoundOption.WATER_DROP -> playSweep(startHz = 520.0, endHz = 1280.0, durationMs = 200)
                ChargingSoundOption.CLASSIC_DING -> playNotes(listOf(783.99 to 150, 1046.50 to 260))
                ChargingSoundOption.POWER_SURGE -> playNotes(listOf(440.0 to 70, 554.37 to 70, 659.25 to 70, 880.0 to 180))
                ChargingSoundOption.SILENT -> Unit
            }
        }
    }

    fun startFullBatteryAlarm(vibrate: Boolean) {
        stopAlarm()
        alarmJob = scope.launch {
            while (isActive) {
                if (vibrate) vibratePulse()
                playNotes(listOf(987.77 to 140, 1318.51 to 160, 987.77 to 140, 1318.51 to 240))
                delay(1200)
            }
        }
    }

    fun stopAlarm() {
        alarmJob?.cancel()
        alarmJob = null
    }

    fun vibratePulse() {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(180, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(180)
        }
    }

    fun sendBatteryAlarmNotification(levelPercent: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val channelId = "charging_play_alarm"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Full Battery Alarm",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts when your battery reaches your configured target level"
            }
            manager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Battery Charged to $levelPercent%")
            .setContentText("Unplug your charger to protect long-term battery health.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        manager.notify(1001, notification)
    }

    private fun playNotes(notes: List<Pair<Double, Int>>) {
        val sampleRate = 22050
        val totalSamples = notes.sumOf { (sampleRate * it.second) / 1000 }
        if (totalSamples <= 0) return
        val pcm = ShortArray(totalSamples)
        var offset = 0
        for ((freq, ms) in notes) {
            val count = (sampleRate * ms) / 1000
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val env = exp(-5.0 * i / count) * (if (i < 120) i / 120.0 else 1.0)
                val wave = 0.75 * sin(2.0 * PI * freq * t) + 0.25 * sin(4.0 * PI * freq * t)
                pcm[offset + i] = (wave * env * Short.MAX_VALUE * 0.45).toInt().coerceIn(-32767, 32767).toShort()
            }
            offset += count
        }
        writeAudioTrack(sampleRate, pcm)
    }

    private fun playSweep(startHz: Double, endHz: Double, durationMs: Int) {
        val sampleRate = 22050
        val count = (sampleRate * durationMs) / 1000
        val pcm = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val progress = i.toDouble() / count
            val freq = startHz + (endHz - startHz) * progress * progress
            phase += 2.0 * PI * freq / sampleRate
            val env = exp(-4.0 * progress) * (if (i < 100) i / 100.0 else 1.0)
            pcm[i] = (sin(phase) * env * Short.MAX_VALUE * 0.5).toInt().coerceIn(-32767, 32767).toShort()
        }
        writeAudioTrack(sampleRate, pcm)
    }

    private fun writeAudioTrack(sampleRate: Int, pcm: ShortArray) {
        runCatching {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep(((pcm.size * 1000L) / sampleRate) + 40L)
            track.stop()
            track.release()
        }
    }
}
