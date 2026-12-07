package com.anushadas.sanctuary.ui

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.anushadas.sanctuary.R
import com.anushadas.sanctuary.agent.ColorPalette
import com.anushadas.sanctuary.agent.SomaticProtocolCommand
import com.anushadas.sanctuary.ui.theme.SanctuaryTheme
import kotlin.math.sin

@Composable
fun SanctuaryPondScene(
    command: SomaticProtocolCommand,
    modifier: Modifier = Modifier,
) {
    // Dynamic atmospheric tint driven by Gemini's color_palette parameter
    val atmosphereTint by animateColorAsState(
        targetValue = when (command.visualState.colorPalette) {
            ColorPalette.CALM_INDIGO -> Color(0xFF1E3A8A).copy(alpha = 0.14f)
            ColorPalette.WARM_AMBER -> Color(0xFFD97706).copy(alpha = 0.22f)
            ColorPalette.MIST_TEAL -> Color(0xFF0D9488).copy(alpha = 0.20f)
        },
        animationSpec = tween(durationMillis = 1200),
        label = "atmosphereTint",
    )

    val infiniteTransition = rememberInfiniteTransition(label = "pondPhysics")

    // 1. Gentle Wind Sway & Water Current
    val windPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "windPhase",
    )

    // 2. Particle Wind Drift
    val particlePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "particlePhase",
    )

    Box(modifier = modifier.fillMaxSize()) {
        // LAYER 1: Tranquil Midnight Pond & Full Moon Background
        Image(
            painter = painterResource(id = R.drawable.bg_midnight_pond),
            contentDescription = "Midnight pond background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Dynamic Shader-Style Atmospheric Color Wash
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(atmosphereTint),
        )

        // LAYER 2: Golden Sparkles & Bioluminescent Motes Drifting with the Wind
        Canvas(modifier = Modifier.fillMaxSize()) {
            val count = command.visualState.particleCount.coerceIn(12, 55)
            val speed = command.visualState.particleSpeed
            val glowAlpha = command.visualState.focalGlow.coerceIn(0.3f, 0.95f)

            for (i in 0 until count) {
                val startX = ((i * 67) % 100) / 100f
                val startY = 0.35f + (((i * 113) % 65) / 100f) // Concentrated over the water & lotuses

                // Diagonal wind drift + gentle sinusoidal flutter
                val progress = (particlePhase * speed + (i * 0.13f)) % 1f
                val x = ((startX + progress * 0.45f) % 1f) * size.width
                val y = (startY * size.height) - (progress * 90.dp.toPx()) + (sin(windPhase * 2f + i) * 10.dp.toPx())

                val twinkle = 0.4f + (0.6f * sin(windPhase * 3f + (i * 1.7f)).coerceAtLeast(0f))
                val radius = (1.8f + ((i % 3) * 1.1f)).dp.toPx()

                // Soft Golden Halo
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFDE047).copy(alpha = glowAlpha * twinkle * 0.65f),
                            Color.Transparent,
                        ),
                        center = Offset(x, y),
                        radius = radius * 3.2f,
                    ),
                    radius = radius * 3.2f,
                    center = Offset(x, y),
                )

                // Crisp Sparkle Core
                drawCircle(
                    color = Color(0xFFFFFBEB).copy(alpha = glowAlpha * twinkle),
                    radius = radius,
                    center = Offset(x, y)
                )
            }
        }

        // Subtle Bottom Vignette so Floating Chips & Micro-Prompt Stay Crisp & Readable
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(230.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color(0xFF060D17).copy(alpha = 0.85f)),
                    ),
                ),
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SanctuaryPondScenePreview() {
    SanctuaryTheme {
        SanctuaryPondScene(command = SomaticProtocolCommand.OPTIMISTIC_BASELINE)
    }
}