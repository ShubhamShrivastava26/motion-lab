package io.github.shubhamshrivastava26.motionlab.motion

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PresetsAndScalesTest {

    @Test
    fun builtInPresetIdsAreUnique() {
        val ids = BuiltInPresets.all.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertTrue(BuiltInPresets.all.all { it.builtIn })
    }

    @Test
    fun presetsSurviveAJsonRoundTrip() {
        val json = Json { ignoreUnknownKeys = true }
        BuiltInPresets.all.forEach { preset ->
            val decoded = json.decodeFromString(Preset.serializer(), json.encodeToString(Preset.serializer(), preset))
            assertEquals(preset, decoded)
        }
    }

    @Test
    fun logScaleRoundTripsAndCoversTheRange() {
        val scale = LogScale(MotionSpec.Spring.StiffnessRange)
        assertEquals(50f, scale.fromFraction(0f), 1e-3f)
        assertEquals(10_000f, scale.fromFraction(1f), 0.5f)
        listOf(50f, 200f, 380f, 1_500f, 10_000f).forEach { value ->
            assertEquals(value, scale.fromFraction(scale.toFraction(value)), value * 1e-4f)
        }
        // The default stiffness should sit near the middle of the track, not squashed at the start.
        assertTrue(scale.toFraction(380f) in 0.3f..0.5f)
    }

    @Test
    fun roundsToValuesPeopleWouldType() {
        assertEquals(73f, LogScale.niceRound(73.4f), 0f)
        assertEquals(385f, LogScale.niceRound(383f), 0f)
        assertEquals(1_400f, LogScale.niceRound(1_412f), 0f)
    }

    @Test
    fun metricsDescribeEachSpec() {
        val bouncy = MotionMetrics.of(MotionSpec.Spring(0.5f, 400f))
        assertTrue(bouncy.overshoot > 0.1f && bouncy.crossings >= 2)
        val backOut = MotionMetrics.of(MotionSpec.Tween(500, 0, CubicBezier.BackOut))
        assertEquals(500L, backOut.totalMillis)
        assertTrue(backOut.overshoot > 0.05f)
        assertEquals(0f, MotionMetrics.of(MotionSpec.Tween(300, 0, CubicBezier.Standard)).overshoot, 1e-4f)
    }
}
