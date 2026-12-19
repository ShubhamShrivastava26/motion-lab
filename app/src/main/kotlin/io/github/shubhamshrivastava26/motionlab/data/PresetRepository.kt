package io.github.shubhamshrivastava26.motionlab.data

import io.github.shubhamshrivastava26.motionlab.motion.Preset
import kotlinx.coroutines.flow.Flow

/** The user's saved presets. Starters live in `BuiltInPresets` and are never stored. */
interface PresetRepository {
    val savedPresets: Flow<List<Preset>>

    /** Adds the preset, or replaces the one with the same id. */
    suspend fun save(preset: Preset)

    suspend fun delete(id: String)
}
