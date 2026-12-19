package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.EmeraldPrimary
import kotlin.math.abs
import kotlin.math.sin

/**
 * Stylized low-poly / dot-matrix world map rendered purely in Compose Canvas
 * so it stays ultra-sharp at every density and animates smoothly when connected.
 */
@Composable
fun WorldMapBackdrop(
    isConnected: Boolean,
    isConnecting: Boolean,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "map_pulse")
    val pulse by infinite.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isConnecting) 900 else 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "map_glow_alpha"
    )

    // Pre-computed normalized continent silhouettes (row-based horizontal spans on a 64x30 grid)
    val worldDots = remember {
        val gridW = 62
        val gridH = 26
        val dots = mutableListOf<Pair<Float, Float>>()
        for (r in 0 until gridH) {
            for (c in 0 until gridW) {
                if (isLand(c.toFloat() / gridW, r.toFloat() / gridH)) {
                    dots.add((c + 0.5f) / gridW to (r + 0.5f) / gridH)
                }
            }
        }
        dots
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Ambient emerald radial glow behind the power button
        val glowAlpha = when {
            isConnected -> 0.24f * pulse
            isConnecting -> 0.28f * pulse
            else -> 0.14f
        }
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    EmeraldPrimary.copy(alpha = glowAlpha),
                    EmeraldPrimary.copy(alpha = glowAlpha * 0.35f),
                    Color.Transparent
                ),
                center = Offset(w * 0.5f, h * 0.48f),
                radius = w * 0.72f
            ),
            radius = w * 0.72f,
            center = Offset(w * 0.5f, h * 0.48f)
        )

        // Subtle diagonal emerald streaks on far edges like the reference UI
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, EmeraldPrimary.copy(alpha = 0.25f), Color.Transparent),
                start = Offset(0f, h * 0.18f),
                end = Offset(w * 0.24f, 0f)
            ),
            start = Offset(0f, h * 0.18f),
            end = Offset(w * 0.24f, 0f),
            strokeWidth = 3f
        )
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, EmeraldPrimary.copy(alpha = 0.3f), Color.Transparent),
                start = Offset(w * 0.84f, h * 0.82f),
                end = Offset(w, h * 0.48f)
            ),
            start = Offset(w * 0.84f, h * 0.82f),
            end = Offset(w, h * 0.48f),
            strokeWidth = 4f
        )

        // Dotted world map
        val dotRadius = (w / 185f).coerceIn(2.0f, 4.2f)
        val mapTop = h * 0.08f
        val mapHeight = h * 0.76f
        worldDots.forEach { (nx, ny) ->
            val x = nx * w
            val y = mapTop + ny * mapHeight
            val distFromCenter = abs(nx - 0.5f) * 2f
            val baseAlpha = (1f - distFromCenter * 0.45f).coerceIn(0.2f, 0.9f)
            val shimmer = if (isConnected || isConnecting) {
                0.7f + 0.3f * sin((nx * 10f + pulse * 6.28f).toDouble()).toFloat()
            } else {
                0.65f
            }
            drawCircle(
                color = EmeraldPrimary.copy(alpha = (0.34f * baseAlpha * shimmer).coerceIn(0.08f, 0.6f)),
                radius = dotRadius,
                center = Offset(x, y)
            )
        }
    }
}

private fun isLand(x: Float, y: Float): Boolean {
    // North America
    if (x in 0.05f..0.28f && y in 0.12f..0.44f) {
        if (y < 0.22f && x in 0.06f..0.27f) return true
        if (y in 0.22f..0.34f && x in 0.10f..0.26f) return true
        if (y in 0.34f..0.44f && x in 0.14f..0.23f) return true
    }
    // Central America
    if (x in 0.19f..0.26f && y in 0.43f..0.52f) return true
    // Greenland
    if (x in 0.29f..0.38f && y in 0.06f..0.18f) return true
    // South America
    if (x in 0.23f..0.35f && y in 0.52f..0.88f) {
        if (y < 0.68f && x in 0.23f..0.35f) return true
        if (y in 0.68f..0.80f && x in 0.25f..0.33f) return true
        if (y > 0.80f && x in 0.26f..0.30f) return true
    }
    // Europe
    if (x in 0.42f..0.56f && y in 0.14f..0.34f) {
        if (y < 0.22f && x in 0.44f..0.55f) return true
        if (y in 0.22f..0.34f && x in 0.42f..0.54f) return true
    }
    // Africa
    if (x in 0.42f..0.59f && y in 0.36f..0.78f) {
        if (y < 0.52f && x in 0.42f..0.58f) return true
        if (y in 0.52f..0.66f && x in 0.47f..0.58f) return true
        if (y > 0.66f && x in 0.49f..0.56f) return true
    }
    // Asia
    if (x in 0.55f..0.89f && y in 0.10f..0.52f) {
        if (y < 0.28f && x in 0.55f..0.88f) return true
        if (y in 0.28f..0.42f && x in 0.56f..0.84f) return true
        if (y in 0.42f..0.52f && x in 0.63f..0.79f) return true
    }
    // India & SE Asia peninsulas
    if (x in 0.64f..0.70f && y in 0.40f..0.55f) return true
    if (x in 0.74f..0.83f && y in 0.46f..0.58f) return true
    // Japan / Islands
    if (x in 0.84f..0.89f && y in 0.26f..0.38f) return true
    // Indonesia
    if (x in 0.75f..0.88f && y in 0.58f..0.64f) return true
    // Australia
    if (x in 0.77f..0.92f && y in 0.66f..0.84f) {
        if (y in 0.68f..0.82f && x in 0.78f..0.91f) return true
    }
    return false
}
