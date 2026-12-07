package com.anushadas.sanctuary.agent

object SomaticIntentResolver {

    data class ImmediateTransition(
        val initialCommand: SomaticProtocolCommand,
        val progressiveWhispers: List<String>,
    )

    fun resolveImmediate(userInput: String): ImmediateTransition {
        val text = userInput.lowercase()

        return when {
            // 1. Racing thoughts / panic / anxiety -> Open Afternoon Meadow
            listOf("racing", "panic", "anxious", "anxiety", "overthink", "mind", "fast", "spiral").any { it in text } -> {
                ImmediateTransition(
                    initialCommand = SomaticProtocolCommand(
                        technique = SomaticTechnique.PACING_4_7_8,
                        cyclePacing = CyclePacing(inhaleSeconds = 4, holdSeconds = 7, exhaleSeconds = 8),
                        visualState = VisualState(
                            colorPalette = ColorPalette.WARM_AMBER,
                            particleCount = 22,
                            particleSpeed = 0.45f,
                            focalGlow = 0.75f,
                        ),
                        hapticProfile = HapticProfile.RHYTHMIC_WAVE,
                        dialogueMicroPrompt = "Stepping out of the noise into open air...",
                    ),
                    progressiveWhispers = listOf(
                        "Stepping out of the noise into open air...",
                        "Let the horizon hold your thoughts for a moment.",
                        "Feel the warm breeze slow everything down.",
                    ),
                )
            }

            // 2. Sensory overload / loud / burnout / overwhelmed -> Sunset Mountain Pond
            listOf("overload", "sensory", "loud", "bright", "too much", "overwhelm", "burnout", "exhausted").any { it in text } -> {
                ImmediateTransition(
                    initialCommand = SomaticProtocolCommand(
                        technique = SomaticTechnique.AMBIENT_STILLNESS,
                        cyclePacing = CyclePacing(inhaleSeconds = 5, holdSeconds = 2, exhaleSeconds = 6),
                        visualState = VisualState(
                            colorPalette = ColorPalette.MIST_TEAL,
                            particleCount = 14,
                            particleSpeed = 0.25f,
                            focalGlow = 0.65f,
                        ),
                        hapticProfile = HapticProfile.STEADY_ANCHOR,
                        dialogueMicroPrompt = "Dimming the world around you...",
                    ),
                    progressiveWhispers = listOf(
                        "Dimming the world around you...",
                        "Nothing is asking for your attention right now.",
                        "Rest your gaze on the still mountain water.",
                    ),
                )
            }

            // 3. Chest tightness / shallow breath / tension -> Midnight Pond
            else -> {
                ImmediateTransition(
                    initialCommand = SomaticProtocolCommand(
                        technique = SomaticTechnique.BOX_BREATHING,
                        cyclePacing = CyclePacing(inhaleSeconds = 4, holdSeconds = 4, exhaleSeconds = 4),
                        visualState = VisualState(
                            colorPalette = ColorPalette.CALM_INDIGO,
                            particleCount = 18,
                            particleSpeed = 0.35f,
                            focalGlow = 0.70f,
                        ),
                        hapticProfile = HapticProfile.GENTLE_PULSE,
                        dialogueMicroPrompt = "Finding steady ground beside quiet water...",
                    ),
                    progressiveWhispers = listOf(
                        "Finding steady ground beside quiet water...",
                        "Drop your shoulders away from your ears.",
                        "Match your breath to the gentle ripples.",
                    ),
                )
            }
        }
    }
}