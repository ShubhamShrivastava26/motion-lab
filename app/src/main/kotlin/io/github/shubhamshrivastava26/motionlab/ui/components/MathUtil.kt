package io.github.shubhamshrivastava26.motionlab.ui.components

/** Linear interpolation that doesn't clamp, so a spring's overshoot carries through. */
internal fun lerp(start: Float, stop: Float, fraction: Float): Float = start + (stop - start) * fraction
