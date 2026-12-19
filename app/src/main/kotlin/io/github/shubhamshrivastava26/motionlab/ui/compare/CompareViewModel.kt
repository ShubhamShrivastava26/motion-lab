package io.github.shubhamshrivastava26.motionlab.ui.compare

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.shubhamshrivastava26.motionlab.data.PresetRepository
import io.github.shubhamshrivastava26.motionlab.data.Workbench
import io.github.shubhamshrivastava26.motionlab.motion.BuiltInPresets
import io.github.shubhamshrivastava26.motionlab.motion.MotionSpec
import io.github.shubhamshrivastava26.motionlab.ui.components.PreviewComponent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

/** Something that can sit on one side of the comparison. */
data class CompareOption(val id: String, val label: String, val spec: MotionSpec)

data class CompareUiState(
    val options: List<CompareOption>,
    val left: CompareOption,
    val right: CompareOption,
    val component: PreviewComponent = PreviewComponent.Card,
    val replayKey: Int = 0,
)

private data class Selection(
    val leftId: String = CompareViewModel.LAB_ID,
    val rightId: String = CompareViewModel.DEFAULT_RIGHT_ID,
    val component: PreviewComponent = PreviewComponent.Card,
    val replayKey: Int = 0,
)

class CompareViewModel(
    workbench: Workbench,
    presets: PresetRepository,
) : ViewModel() {

    private val selection = MutableStateFlow(Selection())

    val uiState: StateFlow<CompareUiState> =
        combine(workbench.state, presets.savedPresets, selection) { bench, saved, picked ->
            val options = buildList {
                add(CompareOption(LAB_ID, "Lab · ${bench.name}", bench.current))
                saved.forEach { add(CompareOption(it.id, it.name, it.spec)) }
                BuiltInPresets.all.forEach { add(CompareOption(it.id, it.name, it.spec)) }
            }
            CompareUiState(
                options = options,
                left = options.firstOrNull { it.id == picked.leftId } ?: options.first(),
                right = options.firstOrNull { it.id == picked.rightId } ?: options[1],
                component = picked.component,
                replayKey = picked.replayKey,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initialState(workbench))

    fun pickLeft(option: CompareOption) = selection.update { it.copy(leftId = option.id, replayKey = it.replayKey + 1) }

    fun pickRight(option: CompareOption) = selection.update { it.copy(rightId = option.id, replayKey = it.replayKey + 1) }

    fun swap() = selection.update { it.copy(leftId = it.rightId, rightId = it.leftId, replayKey = it.replayKey + 1) }

    fun setComponent(component: PreviewComponent) =
        selection.update { it.copy(component = component, replayKey = it.replayKey + 1) }

    fun replay() = selection.update { it.copy(replayKey = it.replayKey + 1) }

    private fun initialState(workbench: Workbench): CompareUiState {
        val bench = workbench.state.value
        val lab = CompareOption(LAB_ID, "Lab · ${bench.name}", bench.current)
        val starter = BuiltInPresets.byId(DEFAULT_RIGHT_ID)!!
        val right = CompareOption(starter.id, starter.name, starter.spec)
        return CompareUiState(options = listOf(lab, right), left = lab, right = right)
    }

    companion object {
        const val LAB_ID = "lab"
        const val DEFAULT_RIGHT_ID = "m3-emphasized-decelerate"
    }
}
