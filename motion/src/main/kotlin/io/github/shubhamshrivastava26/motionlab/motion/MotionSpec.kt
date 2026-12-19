package io.github.shubhamshrivastava26.motionlab.motion

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Which family of animation a spec belongs to. */
enum class MotionMode { Spring, Tween }

/**
 * A platform-free description of a Compose animation spec.
 *
 * This module has no Android or Compose dependency, so everything about how a spec moves
 * (curves, settle time, overshoot, generated code) can be unit tested on a plain JVM.
 */
@Serializable
sealed interface MotionSpec {

    val mode: MotionMode

    /** Mirrors Compose's `spring(dampingRatio, stiffness)`. */
    @Serializable
    @SerialName("spring")
    data class Spring(
        val dampingRatio: Float = DEFAULT_DAMPING,
        val stiffness: Float = DEFAULT_STIFFNESS,
    ) : MotionSpec {
        init {
            require(dampingRatio > 0f) { "dampingRatio must be positive, was $dampingRatio" }
            require(stiffness > 0f) { "stiffness must be positive, was $stiffness" }
        }

        override val mode: MotionMode get() = MotionMode.Spring

        companion object {
            const val DEFAULT_DAMPING = 0.6f
            const val DEFAULT_STIFFNESS = 380f
            val DampingRange = 0.05f..1.5f
            val StiffnessRange = 50f..10_000f
        }
    }

    /** Mirrors Compose's `tween(durationMillis, delayMillis, CubicBezierEasing(...))`. */
    @Serializable
    @SerialName("tween")
    data class Tween(
        val durationMillis: Int = DEFAULT_DURATION,
        val delayMillis: Int = 0,
        val easing: CubicBezier = CubicBezier.Standard,
    ) : MotionSpec {
        init {
            require(durationMillis > 0) { "durationMillis must be positive, was $durationMillis" }
            require(delayMillis >= 0) { "delayMillis can't be negative, was $delayMillis" }
        }

        override val mode: MotionMode get() = MotionMode.Tween

        companion object {
            const val DEFAULT_DURATION = 400
            val DurationRange = 50..2_000
            val DelayRange = 0..1_000
        }
    }
}

/** How long the animation runs before it is visually at rest, including any delay. */
val MotionSpec.totalMillis: Long
    get() = when (this) {
        is MotionSpec.Spring -> SpringPhysics.settleMillis(this)
        is MotionSpec.Tween -> (delayMillis + durationMillis).toLong()
    }

/**
 * Progress of an animation from 0 to 1 after [timeMillis], exactly as Compose would play it.
 * Springs and curves with handles above 1 overshoot, so values outside 0..1 are expected.
 */
fun MotionSpec.valueAt(timeMillis: Float): Float = when (this) {
    is MotionSpec.Spring -> SpringPhysics.valueAt(this, timeMillis)
    is MotionSpec.Tween -> {
        val local = (timeMillis - delayMillis) / durationMillis
        when {
            local <= 0f -> 0f
            local >= 1f -> 1f
            else -> easing.transform(local)
        }
    }
}

/** Samples [count] evenly spaced points of the curve over [0, durationMillis]. */
fun MotionSpec.sample(durationMillis: Float, count: Int): List<Float> {
    require(count >= 2) { "Need at least two samples" }
    return List(count) { index -> valueAt(durationMillis * index / (count - 1)) }
}
