package com.anushadas.sanctuary.agent

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.system.measureNanoTime

class SomaticToolParserTest {

    @Test
    fun `valid Gemini tool payload parses within latency budget`() {
        val samplePayload = """
            {
              "technique": "box_breathing",
              "cycle_pacing": {
                "inhale_seconds": 4,
                "hold_seconds": 4,
                "exhale_seconds": 4
              },
              "visual_state": {
                "color_palette": "warm_amber",
                "particle_count": 25,
                "particle_speed": 0.5,
                "focal_glow": 0.85
              },
              "haptic_profile": "rhythmic_wave",
              "dialogue_micro_prompt": "Let's steady your breathing together."
            }
        """.trimIndent()

        var command: SomaticProtocolCommand? = null
        val elapsedNanos = measureNanoTime {
            command = SomaticToolParser.parseSafe(samplePayload)
        }
        val elapsedMs = elapsedNanos / 1_000_000.0

        assertEquals(SomaticTechnique.BOX_BREATHING, command?.technique)
        assertEquals(ColorPalette.WARM_AMBER, command?.visualState?.colorPalette)
        assertTrue("Dispatch parsing took ${elapsedMs}ms (limit: 150ms)", elapsedMs < 150.0)
    }

    @Test
    fun `out of bounds parameters are clamped to safe hardware limits`() {
        val extremePayload = """
            {
              "technique": "4_7_8_pacing",
              "cycle_pacing": { "inhale_seconds": 99, "hold_seconds": -5, "exhale_seconds": 1 },
              "visual_state": { "particle_count": 5000, "particle_speed": 15.0, "focal_glow": -2.0 }
            }
        """.trimIndent()

        val (_, cyclePacing, visualState) = SomaticToolParser.parseSafe(extremePayload)

        assertEquals(8, cyclePacing.inhaleSeconds)
        assertEquals(0, cyclePacing.holdSeconds)
        assertEquals(2, cyclePacing.exhaleSeconds)
        assertEquals(60, visualState.particleCount)
        assertEquals(2.0f, visualState.particleSpeed)
        assertEquals(0.2f, visualState.focalGlow)
    }

    @Test
    fun `malformed JSON falls back to optimistic baseline without crashing`() {
        val corruptedPayloads = listOf(
            "",
            "{ broken_json",
            """{"technique": "unknown_technique"}""",
            """{"cycle_pacing": {"inhale_seconds": "not_an_int"}}""",
        )

        corruptedPayloads.forEach { badJson ->
            val result = SomaticToolParser.parseSafe(badJson)
            assertEquals(SomaticProtocolCommand.OPTIMISTIC_BASELINE, result)
        }
    }
}
