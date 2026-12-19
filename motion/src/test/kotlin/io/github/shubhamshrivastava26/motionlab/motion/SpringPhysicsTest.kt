package io.github.shubhamshrivastava26.motionlab.motion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class SpringPhysicsTest {

    @Test
    fun startsAtZeroAndEndsAtTarget() {
        val spec = MotionSpec.Spring(dampingRatio = 0.6f, stiffness = 380f)
        assertEquals(0f, spec.valueAt(0f), 1e-6f)
        assertEquals(1f, spec.valueAt(spec.totalMillis.toFloat() + 50f), 2e-3f)
    }

    @Test
    fun underDampedSpringOvershootsByTheTextbookAmount() {
        val spec = MotionSpec.Spring(dampingRatio = 0.5f, stiffness = 400f)
        val sampledPeak = (0..2_000).maxOf { spec.valueAt(it.toFloat()) } - 1f
        assertEquals(SpringPhysics.overshoot(spec), sampledPeak, 2e-3f)
        // e^(-π·0.5/√0.75) ≈ 16.3 %
        assertEquals(0.163f, SpringPhysics.overshoot(spec), 1e-3f)
    }

    @Test
    fun criticallyAndOverDampedSpringsNeverPassTheTarget() {
        listOf(1f, 1.4f).forEach { damping ->
            val spec = MotionSpec.Spring(dampingRatio = damping, stiffness = 600f)
            val peak = (0..3_000).maxOf { spec.valueAt(it.toFloat()) }
            assertTrue("damping $damping peaked at $peak", peak <= 1f + 1e-6f)
            assertEquals(0f, SpringPhysics.overshoot(spec), 0f)
            assertEquals(0, SpringPhysics.crossings(spec))
        }
    }

    @Test
    fun valuesAreContinuousAroundCriticalDamping() {
        val below = MotionSpec.Spring(dampingRatio = 0.9999f, stiffness = 500f).valueAt(120f)
        val at = MotionSpec.Spring(dampingRatio = 1f, stiffness = 500f).valueAt(120f)
        val above = MotionSpec.Spring(dampingRatio = 1.0001f, stiffness = 500f).valueAt(120f)
        assertEquals(at, below, 1e-3f)
        assertEquals(at, above, 1e-3f)
    }

    @Test
    fun stifferSpringsSettleSooner() {
        val soft = SpringPhysics.settleMillis(MotionSpec.Spring(0.8f, 200f))
        val stiff = SpringPhysics.settleMillis(MotionSpec.Spring(0.8f, 1_500f))
        assertTrue("soft $soft ms should be longer than stiff $stiff ms", soft > stiff)
    }

    @Test
    fun settleTimeMarksTheLastMomentOutsideTheRestBand() {
        val spec = MotionSpec.Spring(0.4f, 500f)
        val settle = SpringPhysics.settleMillis(spec)
        assertTrue(abs(SpringPhysics.displacement(spec, (settle - 1) / 1000.0)) >= SpringPhysics.REST_THRESHOLD)
        (settle..settle + 500).forEach { ms ->
            assertTrue(abs(SpringPhysics.displacement(spec, ms / 1000.0)) < SpringPhysics.REST_THRESHOLD)
        }
    }

    @Test
    fun bouncierSpringsCrossTheTargetMoreOften() {
        val jelly = SpringPhysics.crossings(MotionSpec.Spring(0.2f, 400f))
        val gentle = SpringPhysics.crossings(MotionSpec.Spring(0.75f, 400f))
        assertTrue("jelly $jelly vs gentle $gentle", jelly > gentle)
        assertTrue(gentle >= 1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsZeroDamping() {
        MotionSpec.Spring(dampingRatio = 0f, stiffness = 400f)
    }
}
