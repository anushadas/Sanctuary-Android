package com.anushadas.sanctuary.agent

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
enum class SomaticTechnique {
    @SerialName("box_breathing") BOX_BREATHING,
    @SerialName("4_7_8_pacing") PACING_4_7_8,
    @SerialName("ambient_stillness") AMBIENT_STILLNESS
}

@Serializable
enum class ColorPalette {
    @SerialName("calm_indigo") CALM_INDIGO,
    @SerialName("warm_amber") WARM_AMBER,
    @SerialName("mist_teal") MIST_TEAL
}

@Serializable
enum class HapticProfile {
    @SerialName("gentle_pulse") GENTLE_PULSE,
    @SerialName("rhythmic_wave") RHYTHMIC_WAVE,
    @SerialName("steady_anchor") STEADY_ANCHOR,
    @SerialName("disabled") DISABLED
}

@Serializable
data class CyclePacing(
    @SerialName("inhale_seconds") val inhaleSeconds: Int = 4,
    @SerialName("hold_seconds") val holdSeconds: Int = 4,
    @SerialName("exhale_seconds") val exhaleSeconds: Int = 4
) {
    fun sanitized(): CyclePacing = copy(
        inhaleSeconds = inhaleSeconds.coerceIn(2, 8),
        holdSeconds = holdSeconds.coerceIn(0, 8),
        exhaleSeconds = exhaleSeconds.coerceIn(2, 10)
    )
}

@Serializable
data class VisualState(
    @SerialName("color_palette") val colorPalette: ColorPalette = ColorPalette.CALM_INDIGO,
    @SerialName("particle_count") val particleCount: Int = 25,
    @SerialName("particle_speed") val particleSpeed: Float = 0.5f,
    @SerialName("focal_glow") val focalGlow: Float = 0.7f
) {
    fun sanitized(): VisualState = copy(
        particleCount = particleCount.coerceIn(10, 60),
        particleSpeed = particleSpeed.coerceIn(0.1f, 2.0f),
        focalGlow = focalGlow.coerceIn(0.2f, 1.0f)
    )
}

@Serializable
data class SomaticProtocolCommand(
    val technique: SomaticTechnique = SomaticTechnique.BOX_BREATHING,
    @SerialName("cycle_pacing") val cyclePacing: CyclePacing = CyclePacing(),
    @SerialName("visual_state") val visualState: VisualState = VisualState(),
    @SerialName("haptic_profile") val hapticProfile: HapticProfile = HapticProfile.RHYTHMIC_WAVE,
    @SerialName("dialogue_micro_prompt") val dialogueMicroPrompt: String =
        "Focus on the gentle light at the center. Breathe with its rhythm."
) {
    fun sanitized(): SomaticProtocolCommand = copy(
        cyclePacing = cyclePacing.sanitized(),
        visualState = visualState.sanitized(),
        dialogueMicroPrompt = dialogueMicroPrompt.take(120)
    )

    companion object {
        val OPTIMISTIC_BASELINE = SomaticProtocolCommand()
    }
}

object SomaticToolParser {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = false
        coerceInputValues = true
    }

    /**
     * Parses raw tool-call JSON into a bounded [SomaticProtocolCommand].
     * Never throws: returns [SomaticProtocolCommand.OPTIMISTIC_BASELINE] on malformed payloads.
     */
    fun parseOrFallback(rawJson: String): Result<SomaticProtocolCommand> {
        return try {
            val parsed = json.decodeFromString<SomaticProtocolCommand>(rawJson)
            Result.success(parsed.sanitized())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun parseSafe(rawJson: String): SomaticProtocolCommand {
        return parseOrFallback(rawJson).getOrDefault(SomaticProtocolCommand.OPTIMISTIC_BASELINE)
    }
}