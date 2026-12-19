package io.github.shubhamshrivastava26.motionlab.data

import io.github.shubhamshrivastava26.motionlab.motion.MotionMode
import io.github.shubhamshrivastava26.motionlab.motion.MotionSpec
import io.github.shubhamshrivastava26.motionlab.motion.Preset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** The spec being tuned right now. Both the spring and the tween are kept, so switching modes loses nothing. */
data class WorkbenchState(
    val mode: MotionMode = MotionMode.Spring,
    val spring: MotionSpec.Spring = MotionSpec.Spring(),
    val tween: MotionSpec.Tween = MotionSpec.Tween(),
    val name: String = DEFAULT_NAME,
) {
    val current: MotionSpec get() = if (mode == MotionMode.Spring) spring else tween

    companion object {
        const val DEFAULT_NAME = "My motion"
    }
}

/**
 * Shared, in-memory home of the current spec. The Lab edits it, and Presets and Compare read from it,
 * so loading a preset on one tab shows up straight away on the others.
 */
class Workbench(initial: WorkbenchState = WorkbenchState()) {

    private val _state = MutableStateFlow(initial)
    val state: StateFlow<WorkbenchState> = _state.asStateFlow()

    fun update(transform: (WorkbenchState) -> WorkbenchState) = _state.update(transform)

    fun load(preset: Preset) = _state.update { current ->
        when (val spec = preset.spec) {
            is MotionSpec.Spring -> current.copy(mode = MotionMode.Spring, spring = spec, name = preset.name)
            is MotionSpec.Tween -> current.copy(mode = MotionMode.Tween, tween = spec, name = preset.name)
        }
    }
}
