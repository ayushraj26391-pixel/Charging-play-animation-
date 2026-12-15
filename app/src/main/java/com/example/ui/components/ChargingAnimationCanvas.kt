package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AnimationEngineType
import com.example.model.BackdropOption
import com.example.model.ChargingAnimationPreset
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ChargingAnimationCanvas(
    preset: ChargingAnimationPreset,
    batteryPercent: Int,
    isCharging: Boolean,
    backdropOption: BackdropOption = BackdropOption.NONE,
    customPhotoUri: String? = null,
    backdropDimAlpha: Float = 0.45f,
    lowPowerMode: Boolean = false,
    showCenterReadout: Boolean = true,
    compactMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val speedFactor = if (lowPowerMode) 0.5f else preset.speedMultiplier
    val durationMs = (3600f / speedFactor).toInt().coerceIn(1400, 7000)

    val infiniteTransition = rememberInfiniteTransition(label = "charging_anim_${preset.id}")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = (durationMs * 0.55f).toInt().coerceAtLeast(800)),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = modifier.background(Color(0xFF05070E)),
        contentAlignment = Alignment.Center
    ) {
        // Optional backdrop photo / preset wallpaper
        when (backdropOption) {
            BackdropOption.PRESET_GALAXY -> {
                Image(
                    painter = painterResource(id = R.drawable.img_charging_galaxy),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            BackdropOption.PRESET_AURORA -> {
                Image(
                    painter = painterResource(id = R.drawable.img_charging_aurora),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            BackdropOption.CUSTOM_PHOTO -> {
                if (!customPhotoUri.isNullOrBlank()) {
                    AsyncImage(
                        model = customPhotoUri,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }
            BackdropOption.NONE -> Unit
        }

        if (backdropOption != BackdropOption.NONE) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF05070E).copy(alpha = backdropDimAlpha))
            )
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            when (preset.engineType) {
                AnimationEngineType.NEON_PULSE -> drawNeonPulse(preset, phase, pulse, batteryPercent)
                AnimationEngineType.FIRE_VORTEX -> drawFireVortex(preset, phase, pulse, lowPowerMode)
                AnimationEngineType.WATER_WAVE -> drawWaterWave(preset, phase, batteryPercent)
                AnimationEngineType.GALAXY_ORBIT -> drawGalaxyOrbit(preset, phase, pulse, lowPowerMode)
                AnimationEngineType.IPHONE_MAGSAFE -> drawMagSafe(preset, phase, pulse, batteryPercent)
                AnimationEngineType.HEART_BEAT -> drawHeartBeat(preset, phase, pulse)
                AnimationEngineType.BATTERY_RING -> drawBatteryRing(preset, phase, batteryPercent)
                AnimationEngineType.CYBER_MATRIX -> drawCyberMatrix(preset, phase, pulse, batteryPercent)
                AnimationEngineType.AURORA_RIBBON -> drawAuroraRibbon(preset, phase, pulse)
                AnimationEngineType.MINIMAL_ARC -> drawMinimalArc(preset, phase, batteryPercent)
            }
        }

        if (showCenterReadout) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = preset.secondaryColor,
                    modifier = Modifier.size(if (compactMode) 18.dp else 28.dp)
                )
                Text(
                    text = "$batteryPercent%",
                    style = if (compactMode) {
                        MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp)
                    } else {
                        MaterialTheme.typography.displayLarge.copy(fontSize = 54.sp)
                    },
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                if (!compactMode) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isCharging) "CHARGING" else preset.name.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = preset.primaryColor
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawNeonPulse(
    preset: ChargingAnimationPreset,
    phase: Float,
    pulse: Float,
    batteryPercent: Int
) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val baseRadius = size.minDimension * 0.31f

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                preset.primaryColor.copy(alpha = 0.28f),
                preset.tertiaryColor.copy(alpha = 0.10f),
                Color.Transparent
            ),
            center = center,
            radius = baseRadius * 1.9f * pulse
        ),
        radius = baseRadius * 1.9f * pulse,
        center = center
    )

    val rings = preset.ringCount.coerceIn(2, 6)
    for (i in 0 until rings) {
        val radius = baseRadius * (0.78f + i * 0.14f)
        val startAngle = (phase * 360f * (if (i % 2 == 0) 1f else -1.2f)) + i * 55f
        val sweep = 130f + (batteryPercent / 100f) * 180f
        drawArc(
            brush = Brush.sweepGradient(
                listOf(preset.primaryColor, preset.secondaryColor, preset.tertiaryColor, preset.primaryColor),
                center = center
            ),
            startAngle = startAngle,
            sweepAngle = sweep,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2f, radius * 2f),
            style = Stroke(width = (5f - i * 0.6f).coerceAtLeast(2f).dp.toPx(), cap = StrokeCap.Round)
        )
    }

    val particles = preset.particleCount.coerceAtMost(32)
    for (p in 0 until particles) {
        val angle = ((p.toFloat() / particles) * 2f * PI + phase * 2f * PI).toFloat()
        val orbitR = baseRadius * (1.15f + (p % 3) * 0.14f * pulse)
        val pt = Offset(center.x + cos(angle) * orbitR, center.y + sin(angle) * orbitR)
        val dotColor = if (p % 2 == 0) preset.primaryColor else preset.secondaryColor
        drawCircle(color = dotColor.copy(alpha = 0.85f), radius = (2.2f + (p % 3)).dp.toPx(), center = pt)
    }
}

private fun DrawScope.drawFireVortex(
    preset: ChargingAnimationPreset,
    phase: Float,
    pulse: Float,
    lowPowerMode: Boolean
) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val baseRadius = size.minDimension * 0.33f

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                preset.secondaryColor.copy(alpha = 0.38f),
                preset.primaryColor.copy(alpha = 0.22f),
                Color.Transparent
            ),
            center = center,
            radius = baseRadius * 2.0f * pulse
        ),
        radius = baseRadius * 2.0f * pulse,
        center = center
    )

    val flameArms = preset.ringCount.coerceIn(3, 6) * 2
    for (i in 0 until flameArms) {
        val angleOffset = (i.toFloat() / flameArms) * 360f + phase * 360f
        rotate(degrees = angleOffset, pivot = center) {
            drawArc(
                brush = Brush.linearGradient(
                    listOf(preset.secondaryColor, preset.primaryColor, preset.tertiaryColor.copy(alpha = 0.1f))
                ),
                startAngle = -35f,
                sweepAngle = 70f,
                useCenter = false,
                topLeft = Offset(center.x - baseRadius, center.y - baseRadius * 1.15f),
                size = Size(baseRadius * 2f, baseRadius * 2.3f),
                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }

    val embers = if (lowPowerMode) 14 else preset.particleCount.coerceAtMost(38)
    for (e in 0 until embers) {
        val progress = ((e.toFloat() / embers) + phase) % 1f
        val y = size.height * (1f - progress)
        val sway = sin((progress * 6f + e) * PI).toFloat() * size.width * 0.12f
        val x = center.x + ((e % 7) - 3) * (size.width * 0.08f) + sway
        val alpha = (1f - progress).coerceIn(0f, 1f)
        drawCircle(
            color = (if (e % 2 == 0) preset.secondaryColor else preset.primaryColor).copy(alpha = alpha * 0.85f),
            radius = (1.8f + (e % 3) * 0.9f).dp.toPx(),
            center = Offset(x, y)
        )
    }
}

private fun DrawScope.drawWaterWave(
    preset: ChargingAnimationPreset,
    phase: Float,
    batteryPercent: Int
) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val radius = size.minDimension * 0.34f

    drawCircle(
        color = preset.primaryColor.copy(alpha = 0.16f),
        radius = radius * 1.15f,
        center = center
    )

    // Outer chamber ring
    drawCircle(
        brush = Brush.linearGradient(listOf(preset.secondaryColor, preset.primaryColor)),
        radius = radius,
        center = center,
        style = Stroke(width = 4.dp.toPx())
    )

    // Dual wave inside lower portion scaled by batteryPercent
    val fillFraction = (batteryPercent.coerceIn(12, 95)) / 100f
    val waterTopY = center.y + radius - (radius * 2f * fillFraction)
    val waveAmplitude = radius * 0.09f

    val path1 = Path()
    val path2 = Path()
    val steps = 40
    val leftX = center.x - radius * 0.92f
    val rightX = center.x + radius * 0.92f
    val bottomY = center.y + radius * 0.92f

    path1.moveTo(leftX, bottomY)
    path2.moveTo(leftX, bottomY)
    for (s in 0..steps) {
        val t = s.toFloat() / steps
        val x = leftX + (rightX - leftX) * t
        val maxHalfWidth = kotlin.math.sqrt((radius * radius - (waterTopY - center.y) * (waterTopY - center.y)).coerceAtLeast(100f))
        val clampedDist = kotlin.math.abs(x - center.x)
        if (clampedDist <= radius * 0.94f) {
            val y1 = waterTopY + sin((t * 2.5f + phase) * 2f * PI).toFloat() * waveAmplitude
            val y2 = waterTopY + sin((t * 2.5f - phase + 0.35f) * 2f * PI).toFloat() * (waveAmplitude * 0.85f)
            path1.lineTo(x, y1.coerceIn(center.y - radius * 0.9f, bottomY))
            path2.lineTo(x, y2.coerceIn(center.y - radius * 0.9f, bottomY))
        }
    }
    path1.lineTo(rightX, bottomY)
    path1.close()
    path2.lineTo(rightX, bottomY)
    path2.close()

    drawPath(
        path = path1,
        brush = Brush.verticalGradient(
            listOf(preset.secondaryColor.copy(alpha = 0.55f), preset.primaryColor.copy(alpha = 0.85f)),
            startY = waterTopY,
            endY = bottomY
        )
    )
    drawPath(
        path = path2,
        brush = Brush.verticalGradient(
            listOf(preset.tertiaryColor.copy(alpha = 0.38f), preset.primaryColor.copy(alpha = 0.55f)),
            startY = waterTopY,
            endY = bottomY
        )
    )

    // Rising bubbles
    val bubbles = preset.particleCount.coerceAtMost(20)
    for (b in 0 until bubbles) {
        val p = ((b.toFloat() / bubbles) + phase) % 1f
        val bx = center.x + sin((b * 1.7f).toDouble()).toFloat() * radius * 0.6f
        val by = (center.y + radius * 0.8f) - p * radius * 1.4f
        drawCircle(
            color = preset.tertiaryColor.copy(alpha = (1f - p) * 0.7f),
            radius = (2f + (b % 3)).dp.toPx(),
            center = Offset(bx, by)
        )
    }
}

private fun DrawScope.drawGalaxyOrbit(
    preset: ChargingAnimationPreset,
    phase: Float,
    pulse: Float,
    lowPowerMode: Boolean
) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val baseRadius = size.minDimension * 0.36f

    drawCircle(
        brush = Brush.radialGradient(
            listOf(
                preset.primaryColor.copy(alpha = 0.34f),
                preset.tertiaryColor.copy(alpha = 0.14f),
                Color.Transparent
            ),
            center = center,
            radius = baseRadius * 1.8f * pulse
        ),
        radius = baseRadius * 1.8f * pulse,
        center = center
    )

    val orbits = preset.ringCount.coerceIn(3, 6)
    for (o in 0 until orbits) {
        val tilt = (o * (180f / orbits)) + phase * 60f
        rotate(degrees = tilt, pivot = center) {
            val rx = baseRadius * (0.75f + o * 0.12f)
            val ry = rx * 0.42f
            drawOval(
                brush = Brush.sweepGradient(
                    listOf(preset.primaryColor.copy(alpha = 0.15f), preset.secondaryColor, preset.tertiaryColor, preset.primaryColor.copy(alpha = 0.15f)),
                    center = center
                ),
                topLeft = Offset(center.x - rx, center.y - ry),
                size = Size(rx * 2f, ry * 2f),
                style = Stroke(width = 2.4.dp.toPx())
            )
            val planetAngle = (phase * 2f * PI + o * 1.3f).toFloat()
            val px = center.x + cos(planetAngle) * rx
            val py = center.y + sin(planetAngle) * ry
            drawCircle(color = preset.secondaryColor, radius = 4.5.dp.toPx(), center = Offset(px, py))
        }
    }

    val stars = if (lowPowerMode) 18 else preset.particleCount.coerceAtMost(48)
    for (s in 0 until stars) {
        val a = (s * 137.5f * PI / 180f).toFloat()
        val dist = baseRadius * (0.4f + ((s * 17) % 100) / 100f * 1.15f)
        val twinkle = 0.35f + 0.65f * kotlin.math.abs(sin((phase * 2f + s * 0.2f) * PI).toFloat())
        drawCircle(
            color = (if (s % 3 == 0) preset.tertiaryColor else Color.White).copy(alpha = twinkle),
            radius = (1.1f + (s % 3) * 0.7f).dp.toPx(),
            center = Offset(center.x + cos(a) * dist, center.y + sin(a) * dist)
        )
    }
}

private fun DrawScope.drawMagSafe(
    preset: ChargingAnimationPreset,
    phase: Float,
    pulse: Float,
    batteryPercent: Int
) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val radius = size.minDimension * 0.32f

    // Clean MagSafe halo
    drawCircle(
        brush = Brush.radialGradient(
            listOf(preset.primaryColor.copy(alpha = 0.22f), Color.Transparent),
            center = center,
            radius = radius * 1.65f * pulse
        ),
        radius = radius * 1.65f * pulse,
        center = center
    )

    // Track ring
    drawCircle(
        color = Color.White.copy(alpha = 0.14f),
        radius = radius,
        center = center,
        style = Stroke(width = 10.dp.toPx())
    )

    // Progress arc
    val sweep = (batteryPercent.coerceIn(5, 100) / 100f) * 360f
    drawArc(
        brush = Brush.sweepGradient(listOf(preset.primaryColor, preset.secondaryColor, preset.primaryColor), center = center),
        startAngle = -90f,
        sweepAngle = sweep,
        useCenter = false,
        topLeft = Offset(center.x - radius, center.y - radius),
        size = Size(radius * 2f, radius * 2f),
        style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
    )

    // Subtle shimmer ring expanding outward
    val expandR = radius * (1.05f + phase * 0.42f)
    drawCircle(
        color = preset.primaryColor.copy(alpha = (1f - phase) * 0.5f),
        radius = expandR,
        center = center,
        style = Stroke(width = 2.5.dp.toPx())
    )
}

private fun DrawScope.drawHeartBeat(
    preset: ChargingAnimationPreset,
    phase: Float,
    pulse: Float
) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val scale = size.minDimension * 0.33f * pulse

    fun heartPath(s: Float): Path = Path().apply {
        moveTo(center.x, center.y + s * 0.85f)
        cubicTo(
            center.x - s * 1.35f, center.y + s * 0.05f,
            center.x - s * 1.15f, center.y - s * 0.95f,
            center.x, center.y - s * 0.32f
        )
        cubicTo(
            center.x + s * 1.15f, center.y - s * 0.95f,
            center.x + s * 1.35f, center.y + s * 0.05f,
            center.x, center.y + s * 0.85f
        )
        close()
    }

    // Expanding heart ripple
    val rippleScale = size.minDimension * 0.33f * (1f + phase * 0.55f)
    drawPath(
        path = heartPath(rippleScale),
        color = preset.primaryColor.copy(alpha = (1f - phase) * 0.45f),
        style = Stroke(width = 3.dp.toPx())
    )

    // Main glowing heart outline + soft fill
    val mainHeart = heartPath(scale)
    drawPath(
        path = mainHeart,
        brush = Brush.radialGradient(
            listOf(preset.primaryColor.copy(alpha = 0.28f), preset.tertiaryColor.copy(alpha = 0.08f)),
            center = center,
            radius = scale * 1.4f
        )
    )
    drawPath(
        path = mainHeart,
        brush = Brush.linearGradient(listOf(preset.primaryColor, preset.secondaryColor)),
        style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawBatteryRing(
    preset: ChargingAnimationPreset,
    phase: Float,
    batteryPercent: Int
) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val radius = size.minDimension * 0.34f
    val segments = 36
    val activeSegments = ((batteryPercent / 100f) * segments).toInt().coerceIn(1, segments)

    for (i in 0 until segments) {
        val angleDeg = -90f + (i.toFloat() / segments) * 360f
        val angleRad = (angleDeg * PI / 180f).toFloat()
        val innerR = radius * 0.86f
        val outerR = radius * (if (i < activeSegments) 1.04f else 0.96f)
        val p1 = Offset(center.x + cos(angleRad) * innerR, center.y + sin(angleRad) * innerR)
        val p2 = Offset(center.x + cos(angleRad) * outerR, center.y + sin(angleRad) * outerR)
        val active = i < activeSegments
        drawLine(
            color = if (active) {
                if (i % 2 == 0) preset.primaryColor else preset.secondaryColor
            } else {
                Color.White.copy(alpha = 0.14f)
            },
            start = p1,
            end = p2,
            strokeWidth = 3.5.dp.toPx(),
            cap = StrokeCap.Round
        )
    }

    // Counter-rotating inner gyro
    rotate(degrees = phase * 360f, pivot = center) {
        drawArc(
            color = preset.tertiaryColor,
            startAngle = 0f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = Offset(center.x - radius * 0.72f, center.y - radius * 0.72f),
            size = Size(radius * 1.44f, radius * 1.44f),
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawCyberMatrix(
    preset: ChargingAnimationPreset,
    phase: Float,
    pulse: Float,
    batteryPercent: Int
) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val radius = size.minDimension * 0.34f

    // Falling matrix bars
    val cols = 10
    for (c in 0 until cols) {
        val x = (size.width / (cols + 1)) * (c + 1)
        val yOffset = ((phase + c * 0.19f) % 1f) * size.height
        drawLine(
            brush = Brush.verticalGradient(
                listOf(Color.Transparent, preset.primaryColor.copy(alpha = 0.45f), Color.Transparent),
                startY = yOffset - 60f,
                endY = yOffset + 60f
            ),
            start = Offset(x, (yOffset - 60f).coerceAtLeast(0f)),
            end = Offset(x, (yOffset + 60f).coerceAtMost(size.height)),
            strokeWidth = 2.dp.toPx()
        )
    }

    // Rotating tech reticle octagon
    rotate(degrees = phase * 180f, pivot = center) {
        val hexPath = Path()
        val sides = 8
        for (s in 0 until sides) {
            val a = (s * 2f * PI / sides).toFloat()
            val pt = Offset(center.x + cos(a) * radius * pulse, center.y + sin(a) * radius * pulse)
            if (s == 0) hexPath.moveTo(pt.x, pt.y) else hexPath.lineTo(pt.x, pt.y)
        }
        hexPath.close()
        drawPath(
            path = hexPath,
            brush = Brush.linearGradient(listOf(preset.primaryColor, preset.secondaryColor)),
            style = Stroke(width = 3.5.dp.toPx())
        )
    }

    // Inner HUD progress bar arc
    drawArc(
        color = preset.tertiaryColor,
        startAngle = -90f,
        sweepAngle = (batteryPercent / 100f) * 360f,
        useCenter = false,
        topLeft = Offset(center.x - radius * 0.75f, center.y - radius * 0.75f),
        size = Size(radius * 1.5f, radius * 1.5f),
        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Butt)
    )
}

private fun DrawScope.drawAuroraRibbon(
    preset: ChargingAnimationPreset,
    phase: Float,
    pulse: Float
) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val ribbons = 3
    for (r in 0 until ribbons) {
        val color = when (r) {
            0 -> preset.primaryColor
            1 -> preset.secondaryColor
            else -> preset.tertiaryColor
        }
        val path = Path()
        val baseY = size.height * (0.34f + r * 0.16f)
        path.moveTo(0f, baseY)
        val steps = 28
        for (i in 0..steps) {
            val t = i.toFloat() / steps
            val x = size.width * t
            val y = baseY + sin((t * 2f + phase + r * 0.3f) * 2f * PI).toFloat() * size.height * 0.08f
            path.lineTo(x, y)
        }
        drawPath(
            path = path,
            brush = Brush.horizontalGradient(listOf(Color.Transparent, color.copy(alpha = 0.55f), Color.Transparent)),
            style = Stroke(width = (16f - r * 3f).dp.toPx(), cap = StrokeCap.Round)
        )
    }

    drawCircle(
        brush = Brush.radialGradient(
            listOf(preset.primaryColor.copy(alpha = 0.25f), Color.Transparent),
            center = center,
            radius = size.minDimension * 0.42f * pulse
        ),
        radius = size.minDimension * 0.42f * pulse,
        center = center
    )
}

private fun DrawScope.drawMinimalArc(
    preset: ChargingAnimationPreset,
    phase: Float,
    batteryPercent: Int
) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val radius = size.minDimension * 0.31f

    drawCircle(
        color = preset.primaryColor.copy(alpha = 0.12f),
        radius = radius,
        center = center,
        style = Stroke(width = 2.dp.toPx())
    )

    val sweep = (batteryPercent.coerceIn(5, 100) / 100f) * 360f
    drawArc(
        brush = Brush.sweepGradient(listOf(preset.secondaryColor, preset.primaryColor, preset.secondaryColor), center = center),
        startAngle = -90f,
        sweepAngle = sweep,
        useCenter = false,
        topLeft = Offset(center.x - radius, center.y - radius),
        size = Size(radius * 2f, radius * 2f),
        style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
    )

    val dotAngle = ((-90f + phase * 360f) * PI / 180f).toFloat()
    drawCircle(
        color = preset.primaryColor,
        radius = 4.dp.toPx(),
        center = Offset(center.x + cos(dotAngle) * radius, center.y + sin(dotAngle) * radius)
    )
}
