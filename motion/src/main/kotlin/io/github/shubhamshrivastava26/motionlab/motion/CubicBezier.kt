package io.github.shubhamshrivastava26.motionlab.motion

import kotlinx.serialization.Serializable
import kotlin.math.abs

/**
 * A cubic Bézier easing curve from (0, 0) to (1, 1), with control points (x1, y1) and (x2, y2).
 *
 * Same maths as Compose's `CubicBezierEasing`: x is time, y is progress. The x values are kept in 0..1
 * so the curve is a function of time; the y values may leave 0..1 to anticipate or overshoot.
 */
@Serializable
data class CubicBezier(val x1: Float, val y1: Float, val x2: Float, val y2: Float) {

    init {
        require(x1 in 0f..1f && x2 in 0f..1f) { "Control point x values must be in 0..1" }
    }

    /** Eased progress for a time fraction in 0..1. */
    fun transform(fraction: Float): Float {
        if (fraction <= 0f) return 0f
        if (fraction >= 1f) return 1f
        val t = solveT(fraction)
        return bezier(t, y1, y2)
    }

    /** Finds the curve parameter whose x equals [x]: Newton's method, then bisection as a fallback. */
    private fun solveT(x: Float): Float {
        var t = x
        repeat(8) {
            val error = bezier(t, x1, x2) - x
            if (abs(error) < EPSILON) return t
            val slope = bezierSlope(t, x1, x2)
            if (abs(slope) < 1e-6f) return@repeat
            t -= error / slope
        }
        var low = 0f
        var high = 1f
        t = x
        repeat(40) {
            val value = bezier(t, x1, x2)
            if (abs(value - x) < EPSILON) return t
            if (value < x) low = t else high = t
            t = (low + high) / 2f
        }
        return t
    }

    fun withFirst(x: Float, y: Float) = copy(x1 = x.coerceIn(0f, 1f), y1 = y.coerceIn(Y_MIN, Y_MAX))

    fun withSecond(x: Float, y: Float) = copy(x2 = x.coerceIn(0f, 1f), y2 = y.coerceIn(Y_MIN, Y_MAX))

    fun isCloseTo(other: CubicBezier, tolerance: Float = 1e-4f): Boolean =
        abs(x1 - other.x1) < tolerance && abs(y1 - other.y1) < tolerance &&
            abs(x2 - other.x2) < tolerance && abs(y2 - other.y2) < tolerance

    companion object {
        private const val EPSILON = 1e-5f

        /** How far a handle may be dragged above or below the 0..1 band. */
        const val Y_MIN = -0.6f
        const val Y_MAX = 1.6f

        val Linear = CubicBezier(0f, 0f, 1f, 1f)

        /** Material 3 standard easing: the default for most on-screen movement. */
        val Standard = CubicBezier(0.2f, 0f, 0f, 1f)
        val StandardDecelerate = CubicBezier(0f, 0f, 0f, 1f)
        val StandardAccelerate = CubicBezier(0.3f, 0f, 1f, 1f)

        /** Material 3 emphasized easing, for elements entering or leaving the screen. */
        val EmphasizedDecelerate = CubicBezier(0.05f, 0.7f, 0.1f, 1f)
        val EmphasizedAccelerate = CubicBezier(0.3f, 0f, 0.8f, 0.15f)

        /** Compose's built-in easing constants. */
        val FastOutSlowIn = CubicBezier(0.4f, 0f, 0.2f, 1f)
        val LinearOutSlowIn = CubicBezier(0f, 0f, 0.2f, 1f)
        val FastOutLinearIn = CubicBezier(0.4f, 0f, 1f, 1f)

        /** A playful curve whose second handle overshoots, then settles back. */
        val BackOut = CubicBezier(0.34f, 1.56f, 0.64f, 1f)

        private fun bezier(t: Float, p1: Float, p2: Float): Float {
            val inverse = 1f - t
            return 3f * inverse * inverse * t * p1 + 3f * inverse * t * t * p2 + t * t * t
        }

        private fun bezierSlope(t: Float, p1: Float, p2: Float): Float {
            val inverse = 1f - t
            return 3f * inverse * inverse * p1 + 6f * inverse * t * (p2 - p1) + 3f * t * t * (1f - p2)
        }
    }
}
