package com.anushadas.sanctuary.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anushadas.sanctuary.agent.ColorPalette
import com.anushadas.sanctuary.agent.DispatchTelemetry
import com.anushadas.sanctuary.agent.GeminiSomaticDispatcher
import com.anushadas.sanctuary.agent.SomaticProtocolCommand
import com.anushadas.sanctuary.ui.theme.SanctuaryTheme
import kotlinx.coroutines.launch
import androidx.compose.runtime.LaunchedEffect
import com.anushadas.sanctuary.agent.SomaticIntentResolver
import kotlinx.coroutines.delay

// Warm Iridescent Glass Tokens tuned to bg_homescreen
private val WarmFrostedGlass = Color(0xFF1A2631).copy(alpha = 0.56f)
private val WarmFrostedBorder = Color(0xFFFDE68A).copy(alpha = 0.28f)
private val PearlText = Color(0xFFFAF6F0)
private val SoftMistSubtext = Color(0xFFD6E2EA)
private val WarmGoldAccent = Color(0xFFFCD34D)

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AgenticSpikeScreen(
    modifier: Modifier = Modifier,
    dispatcher: GeminiSomaticDispatcher = remember { GeminiSomaticDispatcher() },
) {
    var progressiveWhispers by remember { mutableStateOf<List<String>>(emptyList()) }
    var whisperIndex by remember { mutableStateOf(0) }
    var isHomeThreshold by remember { mutableStateOf(true) }
    var prompt by remember { mutableStateOf("") }
    var showCustomWhisper by remember { mutableStateOf(false) }
    var showTelemetrySheet by remember { mutableStateOf(false) }
    var activeCommand by remember { mutableStateOf(SomaticProtocolCommand.OPTIMISTIC_BASELINE) }
    var telemetry by remember { mutableStateOf<DispatchTelemetry?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val feelingStates = listOf(
        "Racing thoughts",
        "Chest tightness",
        "Sensory overload",
    )

    LaunchedEffect(isLoading, progressiveWhispers) {
        if (isLoading && progressiveWhispers.isNotEmpty()) {
            whisperIndex = 0
            while (isLoading) {
                delay(2200L)
                whisperIndex = (whisperIndex + 1) % progressiveWhispers.size
            }
        }
    }

    fun enterSanctuaryWithFeeling(input: String) {
        if (input.isBlank() || isLoading) return

        // 1. Instant (<1ms) intent resolution: jump straight to the matching scenery & tailored whispers
        val immediate = SomaticIntentResolver.resolveImmediate(input)
        isHomeThreshold = false
        showCustomWhisper = false
        activeCommand = immediate.initialCommand
        progressiveWhispers = immediate.progressiveWhispers
        whisperIndex = 0
        isLoading = true

        // 2. Async Gemini tool call refines the pacing, shader glow, and final AI micro-prompt
        scope.launch {
            val result = dispatcher.dispatchFromInput(input)
            activeCommand = result.command
            telemetry = result
            isLoading = false
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Full-Bleed Animated World (Floral Home Threshold -> Destination Landscape)
        LivingSanctuaryCanvas(
            command = activeCommand,
            isHomeThreshold = isHomeThreshold,
        )

        // TOP HEADER AREA (Only shows "← Sanctuary" & Telemetry Pill once inside a destination landscape)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (!isHomeThreshold) {
                Surface(
                    shape = CircleShape,
                    color = WarmFrostedGlass,
                    border = BorderStroke(1.dp, WarmFrostedBorder),
                    modifier = Modifier.clickable {
                        isHomeThreshold = true
                        showCustomWhisper = false
                    },
                ) {
                    Text(
                        text = "← Sanctuary",
                        color = PearlText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = WarmFrostedGlass,
                    border = BorderStroke(1.dp, WarmFrostedBorder),
                    modifier = Modifier.clickable { showTelemetrySheet = true },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(10.dp),
                                strokeWidth = 1.5.dp,
                                color = WarmGoldAccent,
                            )
                            Text("Carrying you...", color = PearlText, fontSize = 11.sp)
                        } else if (telemetry != null) {
                            Text(
                                text = "● ${"%.1f".format(telemetry!!.localDispatchMs)}ms",
                                color = Color(0xFF6EE7B7),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
            }
        }

        // CENTER HERO TITLE & QUESTION (Shown on Home Threshold)
        AnimatedVisibility(
            visible = isHomeThreshold,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 32.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Sanctuary",
                    color = PearlText,
                    fontSize = 42.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 1.5.sp,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "How are you feeling today?",
                    color = SoftMistSubtext,
                    fontSize = 17.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 0.4.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }

        // BOTTOM FLOATING INTERACTION LAYER
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 34.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Show Breathing Pacing & Single-Sentence Grounding Whisper ONLY inside a Sanctuary landscape
            AnimatedVisibility(
                visible = !isHomeThreshold,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(bottom = 6.dp),
                ) {
                    val accentColor = when (activeCommand.visualState.colorPalette) {
                        ColorPalette.WARM_AMBER -> WarmGoldAccent
                        ColorPalette.MIST_TEAL -> Color(0xFF99F6E4)
                        ColorPalette.CALM_INDIGO -> Color(0xFFF9A8D4)
                    }
                    Text(
                        text = "${activeCommand.cyclePacing.inhaleSeconds}s inhale · ${activeCommand.cyclePacing.holdSeconds}s hold · ${activeCommand.cyclePacing.exhaleSeconds}s exhale",
                        color = accentColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 1.1.sp,
                    )
                    val displayedMessage = if (isLoading && progressiveWhispers.isNotEmpty()) {
                        progressiveWhispers[whisperIndex % progressiveWhispers.size]
                    } else {
                        activeCommand.dialogueMicroPrompt
                    }

                    AnimatedContent(
                        targetState = displayedMessage,
                        transitionSpec = { fadeIn(tween(700)) togetherWith fadeOut(tween(500)) },
                        label = "whisperCrossfade",
                    ) { message ->
                        Text(
                            text = message,
                            color = PearlText,
                            fontSize = 16.sp,
                            fontStyle = FontStyle.Italic,
                            textAlign = TextAlign.Center,
                            lineHeight = 23.sp,
                            modifier = Modifier.padding(horizontal = 8.dp),
                        )
                    }
                }
            }

            // Optional Single-Line Whisper Overlay (Hidden until user taps "Other...")
            AnimatedVisibility(visible = showCustomWhisper, enter = fadeIn(), exit = fadeOut()) {
                Surface(
                    shape = CircleShape,
                    color = WarmFrostedGlass,
                    border = BorderStroke(1.dp, WarmFrostedBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BasicTextField(
                            value = prompt,
                            onValueChange = { prompt = it },
                            singleLine = true,
                            textStyle = TextStyle(color = PearlText, fontSize = 14.sp),
                            cursorBrush = SolidColor(WarmGoldAccent),
                            modifier = Modifier.weight(1f),
                            decorationBox = { innerTextField ->
                                if (prompt.isEmpty()) {
                                    Text(
                                        text = "Share a word or two...",
                                        color = SoftMistSubtext.copy(alpha = 0.75f),
                                        fontSize = 14.sp,
                                    )
                                }
                                innerTextField()
                            }
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Go",
                            color = WarmGoldAccent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable {
                                if (prompt.isNotBlank()) {
                                    val submitted = prompt
                                    prompt = ""
                                    enterSanctuaryWithFeeling(submitted)
                                }
                            }
                        )
                    }
                }
            }

            // Tactile Floating State Pills (Zero-Typing Entry)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                feelingStates.forEach { stateLabel ->
                    Surface(
                        shape = CircleShape,
                        color = WarmFrostedGlass,
                        border = BorderStroke(1.dp, WarmFrostedBorder),
                        modifier = Modifier.clickable(enabled = !isLoading) {
                            enterSanctuaryWithFeeling(stateLabel)
                        },
                    ) {
                        Text(
                            text = stateLabel,
                            color = PearlText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Normal,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                        )
                    }
                }

                // Minimal "Other..." Pill for Freeform Input without a Chat Box
                Surface(
                    shape = CircleShape,
                    color = WarmFrostedGlass,
                    border = BorderStroke(1.dp, WarmFrostedBorder),
                    modifier = Modifier.clickable { showCustomWhisper = !showCustomWhisper },
                ) {
                    Text(
                        text = if (showCustomWhisper) "×" else "Other...",
                        color = SoftMistSubtext,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    )
                }
            }
        }

        // SLIDE-UP TELEMETRY SHEET (Hidden unless tapped for demo/debugging)
        if (showTelemetrySheet) {
            ModalBottomSheet(
                onDismissRequest = { showTelemetrySheet = false },
                sheetState = rememberModalBottomSheetState(),
                containerColor = Color(0xFF0E1B2E),
                contentColor = PearlText,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "AGENTIC TOOL DISPATCH TELEMETRY",
                        color = Color(0xFF7DD3FC),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                    )
                    telemetry?.let { data ->
                        Text(
                            text = "Local Dispatch: ${"%.2f".format(data.localDispatchMs)} ms (< 150 ms) · Cloud RTT: ${"%.0f".format(data.networkRoundTripMs)} ms",
                            color = Color(0xFF6EE7B7),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF070F1A),
                            border = BorderStroke(1.dp, WarmFrostedBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = data.rawToolArgsJson,
                                color = Color(0xFFBAE6FD),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AgenticSpikeScreenPreview() {
    SanctuaryTheme {
        AgenticSpikeScreen()
    }
}