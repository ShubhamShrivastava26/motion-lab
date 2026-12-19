package io.github.shubhamshrivastava26.motionlab.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import io.github.shubhamshrivastava26.motionlab.motion.MotionSpec
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch

/** The real Compose spec for a [MotionSpec], with a fine threshold so springs don't stop early. */
fun MotionSpec.toAnimationSpec(): AnimationSpec<Float> = when (this) {
    is MotionSpec.Spring -> spring(
        dampingRatio = dampingRatio,
        stiffness = stiffness,
        visibilityThreshold = VISIBILITY_THRESHOLD,
    )

    is MotionSpec.Tween -> tween(
        durationMillis = durationMillis,
        delayMillis = delayMillis,
        easing = CubicBezierEasing(easing.x1, easing.y1, easing.x2, easing.y2),
    )
}

private const val VISIBILITY_THRESHOLD = 0.0005f

/**
 * Drives one or more 0→1 progress values with a spec, plus a clock for the graph's playhead.
 *
 * Views read values inside draw or layout lambdas (graphicsLayer, offset, drawBehind), so a running
 * animation redraws the preview without recomposing it.
 */
@Stable
class PlaybackState internal constructor(count: Int) {
    internal val animatables: List<Animatable<Float, AnimationVector1D>> =
        List(count) { Animatable(0f, VISIBILITY_THRESHOLD) }

    /** Milliseconds since the forward run started, or -1 when nothing is playing forward. */
    var elapsedMillis: Float by mutableFloatStateOf(-1f)
        internal set

    val count: Int get() = animatables.size

    fun value(index: Int = 0): Float = animatables[index.coerceIn(0, animatables.lastIndex)].value
}

/**
 * Plays [spec] from the start whenever [replayKey] changes. Changing [spec] alone doesn't restart,
 * so dragging a slider feels calm; the screen bumps [replayKey] when the drag ends.
 */
@Composable
fun rememberPlayback(
    spec: MotionSpec,
    replayKey: Any,
    loop: Boolean,
    count: Int = 1,
    staggerMillis: Long = 0L,
): PlaybackState {
    val state = remember(count) { PlaybackState(count) }
    val currentSpec by rememberUpdatedState(spec)

    LaunchedEffect(state, replayKey, loop) {
        while (isActive) {
            val animationSpec = currentSpec.toAnimationSpec()
            state.animatables.forEach { it.snapTo(0f) }
            coroutineScope {
                val start = withFrameMillis { it }
                val clock = launch {
                    while (isActive) withFrameMillis { frame -> state.elapsedMillis = (frame - start).toFloat() }
                }
                state.animatables.mapIndexed { index, animatable ->
                    launch {
                        delay(index * staggerMillis)
                        animatable.animateTo(1f, animationSpec)
                    }
                }.joinAll()
                clock.cancel()
            }
            state.elapsedMillis = -1f
            if (!loop) break
            delay(LOOP_HOLD_MILLIS)
            // Fade back quickly and quietly, so the next run reads as a fresh start.
            coroutineScope {
                state.animatables.forEach { launch { it.animateTo(0f, tween(RESET_MILLIS)) } }
            }
            delay(LOOP_PAUSE_MILLIS)
        }
    }
    return state
}

private const val LOOP_HOLD_MILLIS = 700L
private const val RESET_MILLIS = 220
private const val LOOP_PAUSE_MILLIS = 250L
