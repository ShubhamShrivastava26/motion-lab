package io.github.shubhamshrivastava26.motionlab.motion

import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.roundToInt

/**
 * Maps a slider's 0..1 position onto a range that spans orders of magnitude.
 *
 * Spring stiffness goes from 50 to 10 000; on a linear slider everything below 1 000 would be
 * squeezed into the first tenth. A log scale gives every feel an equal share of the track.
 */
class LogScale(private val range: ClosedFloatingPointRange<Float>) {

    init {
        require(range.start > 0f) { "A log scale needs a positive start" }
    }

    private val span = ln(range.endInclusive / range.start)

    fun toFraction(value: Float): Float =
        (ln(value.coerceIn(range) / range.start) / span).coerceIn(0f, 1f)

    fun fromFraction(fraction: Float): Float =
        range.start * exp(span * fraction.coerceIn(0f, 1f))

    companion object {
        /** Rounds to a value a person would type: steps of 1, 5 or 50 depending on size. */
        fun niceRound(value: Float): Float {
            val step = when {
                value < 100f -> 1f
                value < 1_000f -> 5f
                else -> 50f
            }
            return (value / step).roundToInt() * step
        }
    }
}
