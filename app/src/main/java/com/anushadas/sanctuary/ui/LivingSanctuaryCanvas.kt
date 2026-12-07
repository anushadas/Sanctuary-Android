package com.anushadas.sanctuary.ui

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.anushadas.sanctuary.R
import com.anushadas.sanctuary.agent.ColorPalette
import com.anushadas.sanctuary.agent.SomaticProtocolCommand
import com.anushadas.sanctuary.ui.theme.SanctuaryTheme
import kotlin.math.PI
import kotlin.math.sin

// AGSL Fragment Shader: Applies gentle water ripples to the bottom half of the pond image
private const val POND_WATER_RIPPLE_AGSL = """
    uniform shader content;
    uniform float2 resolution;
    uniform float time;

    half4 main(float2 fragCoord) {
        float2 uv = fragCoord / resolution;
        // Only ripple the water portion (lower 52% of the screen)
        if (uv.y > 0.48) {
            float waterDepth = (uv.y - 0.48) / 0.52;
            float waveX = sin(uv.y * 55.0 - time * 2.2) * 3.5 * waterDepth;
            float waveY = cos(uv.x * 30.0 + time * 1.5) * 1.2 * waterDepth;
            return content.eval(fragCoord + float2(waveX, waveY));
        }
        return content.eval(fragCoord);
    }
"""
private const val MEADOW_WIND_AGSL = """
    uniform shader content;
    uniform float2 resolution;
    uniform float time;

    half4 main(float2 fragCoord) {
        float2 uv = fragCoord / resolution;
        // Apply a gentle horizontal wind ripple across the meadow grass (lower 55% of screen)
        if (uv.y > 0.45) {
            float fieldDepth = (uv.y - 0.45) / 0.55;
            float breezeX = sin(uv.y * 22.0 + uv.x * 8.0 - time * 1.8) * 4.5 * fieldDepth;
            return content.eval(fragCoord + float2(breezeX, 0.0));
        }
        return content.eval(fragCoord);
    }
"""
private const val SUNSET_POND_AGSL = """
    uniform shader content;
    uniform float2 resolution;
    uniform float time;

    half4 main(float2 fragCoord) {
        float2 uv = fragCoord / resolution;
        // 1. Gently shimmer the mountain lake reflection (middle-lower band: 0.58 to 0.84)
        if (uv.y > 0.58 && uv.y < 0.84) {
            float waterBand = sin(((uv.y - 0.58) / 0.26) * 3.14159);
            float rippleX = sin(uv.y * 65.0 - time * 1.6) * 3.0 * waterBand;
            return content.eval(fragCoord + float2(rippleX, 0.0));
        }
        // 2. Subtle breeze sway on the foreground grass bank (bottom 16%)
        if (uv.y >= 0.84) {
            float grassDepth = (uv.y - 0.84) / 0.16;
            float swayX = sin(uv.x * 18.0 + time * 1.4) * 3.5 * grassDepth;
            return content.eval(fragCoord + float2(swayX, 0.0));
        }
        return content.eval(fragCoord);
    }
"""
private const val PETAL_SHIMMER_AGSL = """
    uniform shader content;
    uniform float2 resolution;
    uniform float time;

    half4 main(float2 fragCoord) {
        float2 uv = fragCoord / resolution;
        // Gentle organic breath & breeze ripple across the iridescent petals
        float waveX = sin(uv.y * 10.0 + time * 1.1) * 2.4;
        float waveY = cos(uv.x * 8.0 + time * 0.9) * 1.8;
        return content.eval(fragCoord + float2(waveX, waveY));
    }
"""
@Composable
fun LivingSanctuaryCanvas(
    command: SomaticProtocolCommand,
    isHomeThreshold: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val targetScene = if (isHomeThreshold) {
        "home_threshold"
    } else {
        when (command.visualState.colorPalette) {
            ColorPalette.WARM_AMBER -> "open_meadow"
            ColorPalette.MIST_TEAL -> "misty_ridge"
            ColorPalette.CALM_INDIGO -> "midnight_pond"
        }
    }

    Crossfade(
        targetState = targetScene,
        animationSpec = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
        label = "environmentPortal",
        modifier = modifier.fillMaxSize(),
    ) { scene ->
        when (scene) {
            "home_threshold" -> HomeThresholdEnvironment(command)
            "open_meadow" -> OpenMeadowEnvironment(command)
            "misty_ridge" -> MistyRidgeEnvironment(command)
            else -> MidnightPondEnvironment(command)
        }
    }
}

@Composable
private fun HomeThresholdEnvironment(command: SomaticProtocolCommand) {
    val infiniteTransition = rememberInfiniteTransition(label = "homeBloomLoop")

    val shaderTime by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat() * 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 60_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "petalTime",
    )

    // Slow, welcoming breathing scale on the floral artwork
    val bloomBreath by infiniteTransition.animateFloat(
        initialValue = 1.03f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bloomBreath",
    )

    val petalShader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            RuntimeShader(PETAL_SHIMMER_AGSL)
        } else null
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Iridescent Floral Threshold Artwork with Subtle Breeze Shader
        Image(
            painter = painterResource(id = R.drawable.bg_homescreen),
            contentDescription = "Sanctuary luminous bloom",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = bloomBreath
                    scaleY = bloomBreath
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && petalShader != null) {
                        petalShader.setFloatUniform("resolution", size.width, size.height)
                        petalShader.setFloatUniform("time", shaderTime)
                        renderEffect = android.graphics.RenderEffect
                            .createRuntimeShaderEffect(petalShader, "content")
                            .asComposeRenderEffect()
                    }
                },
        )

        // 2. Center Radial Vignette + Bottom Shadow Scrim for Crisp Text Contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.radialGradient(
                        0.0f to Color(0xFF0E1821).copy(alpha = 0.56f),
                        0.55f to Color(0xFF0E1821).copy(alpha = 0.28f),
                        1.0f to Color.Transparent,
                    )
                )
                .background(
                    brush = Brush.verticalGradient(
                        0.0f to Color(0xFF0E1821).copy(alpha = 0.35f),
                        0.45f to Color.Transparent,
                        0.72f to Color.Transparent,
                        1.0f to Color(0xFF0E1821).copy(alpha = 0.82f),
                    )
                )
        )

        // 3. Drifting Golden Bokeh Motes (Echoing the painting's specular light drops)
        WindParticlesAndBreathOverlay(
            command = command.copy(
                visualState = command.visualState.copy(
                    particleCount = 18,
                    particleSpeed = 0.35f,
                    focalGlow = 0.25f, // Keep center halo subtle so the painted petals shine through
                )
            ),
            particleColor = Color(0xFFFFF3C4),
            anchorColor = Color(0xFFFBBF24),
            windDirection = 0.6f,
        )
    }
}

@Composable
private fun MidnightPondEnvironment(command: SomaticProtocolCommand) {
    val infiniteTransition = rememberInfiniteTransition(label = "pondLoop")

    // Continuous shader clock for water ripples
    val shaderTime by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat() * 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 60_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "waterTime",
    )

    // Subtle "looking out over the water" camera sway
    val gazeDrift by infiniteTransition.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "gazeDrift",
    )

    val waterShader = remember { RuntimeShader(POND_WATER_RIPPLE_AGSL) }

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Animated Pond Painting with AGSL Water Ripples
        Image(
            painter = painterResource(id = R.drawable.bg_midnight_pond),
            contentDescription = "Moonlit pond scenery",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = 1.05f
                    scaleY = 1.05f
                    translationX = gazeDrift
                    waterShader.setFloatUniform("resolution", size.width, size.height)
                    waterShader.setFloatUniform("time", shaderTime)
                    renderEffect = RenderEffect
                        .createRuntimeShaderEffect(waterShader, "content")
                        .asComposeRenderEffect()
                },
        )

        // 2. Wind-Swept Golden Fireflies & Central Breathing Lotus Glow
        WindParticlesAndBreathOverlay(
            command = command,
            particleColor = Color(0xFFFDE047),
            anchorColor = Color(0xFFF472B6),
            windDirection = 1f,
        )
    }
}

@Composable
private fun OpenMeadowEnvironment(command: SomaticProtocolCommand) {
    val infiniteTransition = rememberInfiniteTransition(label = "meadowLoop")

    // Continuous shader clock for wind gusts across the grass
    val shaderTime by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat() * 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 50_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "meadowWindTime",
    )

    // Slow, peaceful horizon gaze drift
    val gazeDrift by infiniteTransition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 10_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "meadowGazeDrift",
    )

    val windShader = remember { RuntimeShader(MEADOW_WIND_AGSL) }

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Custom Afternoon Meadow Artwork with AGSL Breeze Effect
        Image(
            painter = painterResource(id = R.drawable.bg_afternoon_meadow),
            contentDescription = "Open afternoon meadow scenery",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = 1.06f
                    scaleY = 1.06f
                    translationX = gazeDrift
                    windShader.setFloatUniform("resolution", size.width, size.height)
                    windShader.setFloatUniform("time", shaderTime)
                    renderEffect = RenderEffect
                        .createRuntimeShaderEffect(windShader, "content")
                        .asComposeRenderEffect()
                },
        )

        // 2. Warm Sunlit Dandelion Motes & Breathing Light Halo
        WindParticlesAndBreathOverlay(
            command = command,
            particleColor = Color(0xFFFFFBEB),
            anchorColor = Color(0xFFF59E0B),
            windDirection = 1.35f,
        )
    }
}

@Composable
private fun MistyRidgeEnvironment(command: SomaticProtocolCommand) {
    val infiniteTransition = rememberInfiniteTransition(label = "sunsetPondLoop")

    val shaderTime by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat() * 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 55_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "sunsetWaterTime",
    )

    val gazeDrift by infiniteTransition.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 11_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "sunsetGazeDrift",
    )

    val sunsetShader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            RuntimeShader(SUNSET_POND_AGSL)
        } else null
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Custom Misty Sunset Mountain Pond Artwork with AGSL Water & Reed Shader
        Image(
            painter = painterResource(id = R.drawable.bg_sunset_pond),
            contentDescription = "Sunset mountain pond scenery",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = 1.05f
                    scaleY = 1.05f
                    translationX = gazeDrift
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && sunsetShader != null) {
                        sunsetShader.setFloatUniform("resolution", size.width, size.height)
                        sunsetShader.setFloatUniform("time", shaderTime)
                        renderEffect = android.graphics.RenderEffect
                            .createRuntimeShaderEffect(sunsetShader, "content")
                            .asComposeRenderEffect()
                    }
                },
        )

        // 2. Soft Rose-Gold Dusk Motes & Slow Breathing Halo
        WindParticlesAndBreathOverlay(
            command = command,
            particleColor = Color(0xFFFCE7F3), // Soft rose-tinted evening mist motes
            anchorColor = Color(0xFFF472B6),   // Matches the pink sunset sky glow
            windDirection = 0.55f,             // Extra slow, calming drift for sensory overload
        )
    }
}

@Composable
private fun WindParticlesAndBreathOverlay(
    command: SomaticProtocolCommand,
    particleColor: Color,
    anchorColor: Color,
    windDirection: Float,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "particlesAndBreath")
    val inhaleMs = (command.cyclePacing.inhaleSeconds * 1000).coerceAtLeast(1500)

    val breathScale by infiniteTransition.animateFloat(
        initialValue = 0.90f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = inhaleMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breathScale",
    )

    val windProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "windProgress",
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val center = Offset(size.width * 0.5f, size.height * 0.43f)

        // 1. Subtle Breathing Light Halo (Non-intrusive focal pacer)
        val haloRadius = size.minDimension * 0.25f * breathScale
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    anchorColor.copy(alpha = (command.visualState.focalGlow * 0.38f).coerceIn(0.15f, 0.5f)),
                    Color.Transparent,
                ),
                center = center,
                radius = haloRadius * 1.6f,
            ),
            radius = haloRadius * 1.6f,
            center = center,
        )

        // 2. Wind-Carried Particles (Fireflies / Dandelion Seeds / Mist)
        val count = command.visualState.particleCount.coerceIn(12, 50)
        val speed = command.visualState.particleSpeed * windDirection
        for (i in 0 until count) {
            val seedX = ((i * 71) % 100) / 100f
            val seedY = ((i * 131) % 100) / 100f
            val t = ((windProgress * speed) + (i * 0.11f)) % 1f

            val x = ((seedX + (t * 0.65f)) % 1f) * size.width
            val y = (seedY * size.height * 0.85f) + (sin((t * 2f * PI.toFloat()) + i) * 18.dp.toPx())

            drawCircle(
                color = particleColor.copy(alpha = 0.42f),
                radius = (1.8f + ((i % 3) * 0.9f)).dp.toPx(),
                center = Offset(x, y),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LivingSanctuaryCanvasPreview() {
    SanctuaryTheme {
        LivingSanctuaryCanvas(
            command = SomaticProtocolCommand.OPTIMISTIC_BASELINE,
            isHomeThreshold = false,
        )
    }
}