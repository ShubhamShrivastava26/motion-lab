package io.github.shubhamshrivastava26.motionlab.data

import androidx.datastore.core.DataStore
import io.github.shubhamshrivastava26.motionlab.motion.Preset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DataStorePresetRepository(
    private val store: DataStore<PresetLibrary>,
) : PresetRepository {

    override val savedPresets: Flow<List<Preset>> = store.data.map { library -> library.presets }

    override suspend fun save(preset: Preset) {
        store.updateData { library ->
            val others = library.presets.filterNot { it.id == preset.id }
            library.copy(presets = listOf(preset.copy(builtIn = false)) + others)
        }
    }

    override suspend fun delete(id: String) {
        store.updateData { library -> library.copy(presets = library.presets.filterNot { it.id == id }) }
    }
}
