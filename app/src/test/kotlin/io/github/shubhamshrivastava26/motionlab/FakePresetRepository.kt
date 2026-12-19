package io.github.shubhamshrivastava26.motionlab

import io.github.shubhamshrivastava26.motionlab.data.PresetRepository
import io.github.shubhamshrivastava26.motionlab.motion.Preset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakePresetRepository(initial: List<Preset> = emptyList()) : PresetRepository {
    private val state = MutableStateFlow(initial)
    val current: List<Preset> get() = state.value

    override val savedPresets: Flow<List<Preset>> = state

    override suspend fun save(preset: Preset) = state.update { list ->
        listOf(preset) + list.filterNot { it.id == preset.id }
    }

    override suspend fun delete(id: String) = state.update { list -> list.filterNot { it.id == id } }
}
