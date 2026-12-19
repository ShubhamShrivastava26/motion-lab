package io.github.shubhamshrivastava26.motionlab.motion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CubicBezierTest {

    @Test
    fun linearCurveIsTheIdentity() {
        (0..100).forEach { step ->
            val x = step / 100f
            assertEquals(x, CubicBezier.Linear.transform(x), 1e-4f)
        }
    }

    @Test
    fun everyCurveStartsAtZeroAndEndsAtOne() {
        BuiltInPresets.all.mapNotNull { (it.spec as? MotionSpec.Tween)?.easing }.forEach { curve ->
            assertEquals(0f, curve.transform(0f), 0f)
            assertEquals(1f, curve.transform(1f), 0f)
        }
    }

    @Test
    fun standardEasingIsMonotonic() {
        var previous = 0f
        (1..200).forEach { step ->
            val value = CubicBezier.Standard.transform(step / 200f)
            assertTrue(value >= previous - 1e-5f)
            previous = value
        }
    }

    @Test
    fun matchesAKnownValueOfFastOutSlowIn() {
        // At half time, FastOutSlowIn has covered about 78 % of the distance.
        assertEquals(0.7756f, CubicBezier.FastOutSlowIn.transform(0.5f), 2e-3f)
    }

    @Test
    fun backOutOvershootsThenReturns() {
        val peak = (0..200).maxOf { CubicBezier.BackOut.transform(it / 200f) }
        assertTrue("peak was $peak", peak > 1.05f)
        assertEquals(1f, CubicBezier.BackOut.transform(1f), 0f)
    }

    @Test
    fun handlesAreClampedWhileDragging() {
        val moved = CubicBezier.Standard.withFirst(x = 1.4f, y = 3f).withSecond(x = -0.2f, y = -2f)
        assertEquals(1f, moved.x1, 0f)
        assertEquals(CubicBezier.Y_MAX, moved.y1, 0f)
        assertEquals(0f, moved.x2, 0f)
        assertEquals(CubicBezier.Y_MIN, moved.y2, 0f)
    }

    @Test
    fun tweenHoldsAtZeroDuringItsDelay() {
        val spec = MotionSpec.Tween(durationMillis = 300, delayMillis = 100, easing = CubicBezier.Linear)
        assertEquals(0f, spec.valueAt(80f), 0f)
        assertEquals(0.5f, spec.valueAt(250f), 1e-3f)
        assertEquals(400L, spec.totalMillis)
    }
}
