package io.github.shubhamshrivastava26.motionlab.motion

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Closed-form maths for a damped spring with unit mass, as used by Compose's `spring()`.
 *
 * The animation starts at rest at 0 and moves towards 1. Internally we track the displacement from
 * the target, x(t), which starts at -1; progress is `1 + x(t)`.
 */
object SpringPhysics {

    /**
     * How close to the target counts as "at rest", as a fraction of the distance travelled.
     * One thousandth is under a pixel for a 1000 px move.
     */
    const val REST_THRESHOLD = 0.001f

    private const val MAX_MILLIS = 10_000L

    fun valueAt(spec: MotionSpec.Spring, timeMillis: Float): Float {
        if (timeMillis <= 0f) return 0f
        return 1f + displacement(spec, timeMillis / 1000.0).toFloat()
    }

    /** Displacement from the target after [seconds], starting at -1 with zero velocity. */
    fun displacement(spec: MotionSpec.Spring, seconds: Double): Double {
        val x0 = -1.0
        val v0 = 0.0
        val zeta = spec.dampingRatio.toDouble()
        val omega = sqrt(spec.stiffness.toDouble())
        val t = seconds
        return when {
            abs(zeta - 1.0) < 1e-6 -> {
                // Critically damped.
                exp(-omega * t) * (x0 + (v0 + omega * x0) * t)
            }

            zeta < 1.0 -> {
                // Under-damped: oscillates around the target while the envelope decays.
                val omegaD = omega * sqrt(1.0 - zeta * zeta)
                exp(-zeta * omega * t) *
                    (x0 * cos(omegaD * t) + (v0 + zeta * omega * x0) / omegaD * sin(omegaD * t))
            }

            else -> {
                // Over-damped: two decaying exponentials, no oscillation.
                val root = sqrt(zeta * zeta - 1.0)
                val r1 = -omega * (zeta - root)
                val r2 = -omega * (zeta + root)
                val c1 = (v0 - r2 * x0) / (r1 - r2)
                val c2 = x0 - c1
                c1 * exp(r1 * t) + c2 * exp(r2 * t)
            }
        }
    }

    /** Milliseconds until the spring stays within [REST_THRESHOLD] of the target for good. */
    fun settleMillis(spec: MotionSpec.Spring): Long {
        var lastOutside = 0L
        var ms = 0L
        while (ms <= MAX_MILLIS) {
            if (abs(displacement(spec, ms / 1000.0)) >= REST_THRESHOLD) lastOutside = ms
            ms++
        }
        return (lastOutside + 1).coerceAtMost(MAX_MILLIS)
    }

    /** How far past the target the spring travels, as a fraction of the distance (0 when it never passes). */
    fun overshoot(spec: MotionSpec.Spring): Float {
        if (spec.dampingRatio >= 1f) return 0f
        val zeta = spec.dampingRatio.toDouble()
        // First peak of an under-damped oscillator released from rest.
        return exp(-Math.PI * zeta / sqrt(1.0 - zeta * zeta)).toFloat()
    }

    /**
     * How many times the spring swings past its target in a way you can see.
     *
     * Each swing peaks at e^(-nπζ/√(1-ζ²)) of the distance; swings smaller than [REST_THRESHOLD] don't count.
     */
    fun crossings(spec: MotionSpec.Spring): Int {
        if (spec.dampingRatio >= 1f) return 0
        val zeta = spec.dampingRatio.toDouble()
        val decay = Math.PI * zeta / sqrt(1.0 - zeta * zeta)
        var count = 0
        while (exp(-decay * (count + 1)) >= REST_THRESHOLD) count++
        return count
    }
}
