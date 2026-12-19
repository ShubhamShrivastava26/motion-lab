package io.github.shubhamshrivastava26.motionlab.motion

import kotlin.math.max

/** The numbers shown under the curve, so people can compare specs without guessing. */
data class MotionMetrics(
    val totalMillis: Long,
    /** Peak travel past the target, as a fraction (0.12 means 12 %). */
    val overshoot: Float,
    /** How many times the value crosses the target before resting. */
    val crossings: Int,
) {
    companion object {
        fun of(spec: MotionSpec): MotionMetrics = when (spec) {
            is MotionSpec.Spring -> MotionMetrics(
                totalMillis = SpringPhysics.settleMillis(spec),
                overshoot = SpringPhysics.overshoot(spec),
                crossings = SpringPhysics.crossings(spec),
            )

            is MotionSpec.Tween -> {
                val samples = spec.easing.let { easing -> List(201) { easing.transform(it / 200f) } }
                MotionMetrics(
                    totalMillis = spec.totalMillis,
                    overshoot = max(0f, samples.max() - 1f),
                    crossings = 0,
                )
            }
        }
    }
}

/** Plain-language labels for slider values. */
object SpecDescriptions {
    fun damping(ratio: Float): String = when {
        ratio < 0.3f -> "Very bouncy"
        ratio < 0.6f -> "Bouncy"
        ratio < 0.9f -> "A little bouncy"
        ratio <= 1.05f -> "No bounce"
        else -> "Slow to settle"
    }

    fun stiffness(stiffness: Float): String = when {
        stiffness < 150f -> "Very slow"
        stiffness < 500f -> "Relaxed"
        stiffness < 2_000f -> "Brisk"
        else -> "Snappy"
    }

    fun duration(millis: Int): String = when {
        millis <= 200 -> "Short"
        millis <= 400 -> "Medium"
        millis <= 600 -> "Long"
        else -> "Extra long"
    }
}
