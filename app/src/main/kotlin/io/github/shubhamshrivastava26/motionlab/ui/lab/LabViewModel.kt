package io.github.shubhamshrivastava26.motionlab.ui.lab

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.shubhamshrivastava26.motionlab.data.PresetRepository
import io.github.shubhamshrivastava26.motionlab.data.Workbench
import io.github.shubhamshrivastava26.motionlab.data.WorkbenchState
import io.github.shubhamshrivastava26.motionlab.motion.BuiltInPresets
import io.github.shubhamshrivastava26.motionlab.motion.CubicBezier
import io.github.shubhamshrivastava26.motionlab.motion.LogScale
import io.github.shubhamshrivastava26.motionlab.motion.MotionMetrics
import io.github.shubhamshrivastava26.motionlab.motion.MotionMode
import io.github.shubhamshrivastava26.motionlab.motion.MotionSpec
import io.github.shubhamshrivastava26.motionlab.motion.Preset
import io.github.shubhamshrivastava26.motionlab.ui.components.PreviewComponent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.roundToInt

/** Things the Lab screen should tell the user once, such as "Saved". */
sealed interface LabMessage {
    data class Saved(val name: String) : LabMessage
}

data class LabUiState(
    val workbench: WorkbenchState = WorkbenchState(),
    val component: PreviewComponent = PreviewComponent.Card,
    val loop: Boolean = false,
    /** Bumped whenever the preview should play from the start. */
    val replayKey: Int = 0,
    val message: LabMessage? = null,
) {
    val spec: MotionSpec get() = workbench.current
    val mode: MotionMode get() = workbench.mode
    val metrics: MotionMetrics get() = MotionMetrics.of(spec)
    val starters: List<Preset> get() = BuiltInPresets.all.filter { it.spec.mode == mode }
}

private data class LocalState(
    val component: PreviewComponent = PreviewComponent.Card,
    val loop: Boolean = false,
    val replayKey: Int = 0,
    val message: LabMessage? = null,
)

class LabViewModel(
    private val workbench: Workbench,
    private val presets: PresetRepository,
) : ViewModel() {

    private val local = MutableStateFlow(LocalState())

    val uiState: StateFlow<LabUiState> = combine(workbench.state, local) { bench, ui ->
        LabUiState(bench, ui.component, ui.loop, ui.replayKey, ui.message)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LabUiState(workbench.state.value),
    )

    private val stiffnessScale = LogScale(MotionSpec.Spring.StiffnessRange)

    fun setMode(mode: MotionMode) {
        workbench.update { it.copy(mode = mode) }
        replay()
    }

    fun setDampingRatio(value: Float) = workbench.update { bench ->
        val rounded = (value.coerceIn(MotionSpec.Spring.DampingRange) * 100).roundToInt() / 100f
        bench.copy(spring = bench.spring.copy(dampingRatio = rounded))
    }

    /** The slider works on a 0..1 track; stiffness itself spans 50 to 10 000 on a log scale. */
    fun setStiffnessFraction(fraction: Float) = workbench.update { bench ->
        val stiffness = LogScale.niceRound(stiffnessScale.fromFraction(fraction))
            .coerceIn(MotionSpec.Spring.StiffnessRange)
        bench.copy(spring = bench.spring.copy(stiffness = stiffness))
    }

    fun stiffnessFraction(stiffness: Float): Float = stiffnessScale.toFraction(stiffness)

    fun setDuration(millis: Int) = workbench.update { bench ->
        val clamped = millis.coerceIn(MotionSpec.Tween.DurationRange)
        bench.copy(tween = bench.tween.copy(durationMillis = clamped))
    }

    fun setDelay(millis: Int) = workbench.update { bench ->
        val clamped = millis.coerceIn(MotionSpec.Tween.DelayRange)
        bench.copy(tween = bench.tween.copy(delayMillis = clamped))
    }

    fun setEasing(easing: CubicBezier) = workbench.update { bench ->
        bench.copy(tween = bench.tween.copy(easing = easing))
    }

    fun loadStarter(preset: Preset) {
        workbench.load(preset)
        replay()
    }

    fun setComponent(component: PreviewComponent) {
        local.update { it.copy(component = component) }
        replay()
    }

    fun toggleLoop() {
        local.update { it.copy(loop = !it.loop) }
        replay()
    }

    fun replay() = local.update { it.copy(replayKey = it.replayKey + 1) }

    fun save(name: String) {
        val cleanName = name.trim().ifEmpty { WorkbenchState.DEFAULT_NAME }
        val spec = workbench.state.value.current
        viewModelScope.launch {
            presets.save(Preset(id = UUID.randomUUID().toString(), name = cleanName, spec = spec))
            workbench.update { it.copy(name = cleanName) }
            local.update { it.copy(message = LabMessage.Saved(cleanName)) }
        }
    }

    fun messageShown() = local.update { it.copy(message = null) }
}
