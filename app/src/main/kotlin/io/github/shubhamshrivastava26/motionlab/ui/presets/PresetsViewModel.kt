package io.github.shubhamshrivastava26.motionlab.ui.presets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.shubhamshrivastava26.motionlab.data.PresetRepository
import io.github.shubhamshrivastava26.motionlab.data.Workbench
import io.github.shubhamshrivastava26.motionlab.motion.BuiltInPresets
import io.github.shubhamshrivastava26.motionlab.motion.MotionMode
import io.github.shubhamshrivastava26.motionlab.motion.Preset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PresetsUiState(
    val filter: MotionMode? = null,
    val saved: List<Preset> = emptyList(),
    val starters: List<Preset> = BuiltInPresets.all,
    val loading: Boolean = true,
)

class PresetsViewModel(
    private val workbench: Workbench,
    private val presets: PresetRepository,
) : ViewModel() {

    private val filter = MutableStateFlow<MotionMode?>(null)

    val uiState: StateFlow<PresetsUiState> = combine(presets.savedPresets, filter) { saved, mode ->
        PresetsUiState(
            filter = mode,
            saved = saved.filter { mode == null || it.spec.mode == mode },
            starters = BuiltInPresets.all.filter { mode == null || it.spec.mode == mode },
            loading = false,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PresetsUiState())

    fun setFilter(mode: MotionMode?) {
        filter.value = mode
    }

    /** Puts the preset on the Lab's workbench. */
    fun open(preset: Preset) = workbench.load(preset)

    fun delete(preset: Preset) {
        viewModelScope.launch { presets.delete(preset.id) }
    }

    /** Brings back a preset deleted a moment ago, from the snackbar's Undo. */
    fun restore(preset: Preset) {
        viewModelScope.launch { presets.save(preset) }
    }
}
