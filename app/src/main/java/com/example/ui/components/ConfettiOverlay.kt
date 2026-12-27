package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.data.local.AhmaThemeMode
import com.example.ui.theme.Amber400
import com.example.ui.theme.BatikGold
import com.example.ui.theme.BatikGoldLight
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald700
import com.example.ui.theme.LocalAhmaThemeMode
import com.example.ui.theme.Rose500
import com.example.ui.theme.Sky400
import com.example.ui.theme.Sky500
import com.example.ui.theme.Teal400
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiParticle(
    val startXFraction: Float,
    val startYFraction: Float,
    val vx: Float,
    val vy: Float,
    val gravity: Float,
    val rotationStart: Float,
    val rotationSpeed: Float,
    val widthDp: Float,
    val heightDp: Float,
    val swayAmp: Float,
    val swayFreq: Float,
    val swayPhase: Float,
    val color: Color,
    val isDot: Boolean,
)

private val confettiPalette = listOf(
    Emerald500,
    Emerald400,
    Sky500,
    Sky400,
    Teal400,
    Amber400,
    Rose500.copy(alpha = 0.85f),
)

private val batikConfettiPalette = listOf(
    BatikGold,
    BatikGoldLight,
    Emerald500,
    Emerald400,
    Emerald700,
    Amber400,
)

@Composable
fun ConfettiOverlay(
    triggerKey: Int,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (triggerKey == 0) return

    val themeMode = LocalAhmaThemeMode.current
    val palette = if (themeMode == AhmaThemeMode.BATIK_EMERALD) batikConfettiPalette else confettiPalette

    val durationNanos = 2_100_000_000L
    val particles = remember(triggerKey, themeMode) {
        val rng = Random(triggerKey * 31 + 17)
        List(44) { index ->
            val fromLeft = index % 2 == 0
            val angleDeg = if (fromLeft) rng.nextFloat() * 55f - 80f else rng.nextFloat() * 55f - 155f
            val angleRad = (angleDeg * PI / 180.0).toFloat()
            val speed = 0.35f + rng.nextFloat() * 0.55f
            ConfettiParticle(
                startXFraction = if (fromLeft) 0.12f + rng.nextFloat() * 0.25f else 0.63f + rng.nextFloat() * 0.25f,
                startYFraction = 0.22f + rng.nextFloat() * 0.08f,
                vx = cos(angleRad) * speed * 0.55f,
                vy = sin(angleRad) * speed,
                gravity = 0.95f + rng.nextFloat() * 0.45f,
                rotationStart = rng.nextFloat() * 360f,
                rotationSpeed = (rng.nextFloat() - 0.5f) * 320f,
                widthDp = 3.5f + rng.nextFloat() * 4.5f,
                heightDp = 7f + rng.nextFloat() * 6f,
                swayAmp = 8f + rng.nextFloat() * 14f,
                swayFreq = 2.5f + rng.nextFloat() * 2.5f,
                swayPhase = rng.nextFloat() * 6.28f,
                color = palette[rng.nextInt(palette.size)],
                isDot = index % 5 == 0,
            )
        }
    }

    var elapsedNanos by remember(triggerKey) { mutableLongStateOf(0L) }

    LaunchedEffect(triggerKey) {
        val start = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val diff = now - start
            elapsedNanos = diff
            if (diff >= durationNanos) {
                onFinished()
                break
            }
        }
    }

    val progress = (elapsedNanos.toFloat() / durationNanos.toFloat()).coerceIn(0f, 1f)
    val t = elapsedNanos / 1_000_000_000f
    val alpha = when {
        progress < 0.65f -> 1f
        else -> (1f - (progress - 0.65f) / 0.35f).coerceIn(0f, 1f)
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val density = this.density

        particles.forEach { p ->
            val swayPx = sin(t * p.swayFreq + p.swayPhase) * p.swayAmp * density
            val x = p.startXFraction * w + p.vx * w * t + swayPx
            val y = p.startYFraction * h + (p.vy * h * t) + (0.5f * p.gravity * h * t * t)

            if (y <= h + 40f && x >= -40f && x <= w + 40f) {
                val drawColor = p.color.copy(alpha = p.color.alpha * alpha)
                if (p.isDot) {
                    drawCircle(
                        color = drawColor,
                        radius = p.widthDp * 0.6f * density,
                        center = Offset(x, y),
                    )
                } else {
                    val rw = p.widthDp * density
                    val rh = p.heightDp * density
                    val rot = p.rotationStart + p.rotationSpeed * t
                    rotate(degrees = rot, pivot = Offset(x, y)) {
                        drawRoundRect(
                            color = drawColor,
                            topLeft = Offset(x - rw / 2f, y - rh / 2f),
                            size = Size(rw, rh),
                            cornerRadius = CornerRadius(1.5f * density, 1.5f * density),
                        )
                    }
                }
            }
        }
    }
}
