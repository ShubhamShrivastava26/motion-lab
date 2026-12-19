package io.github.shubhamshrivastava26.motionlab.data

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import io.github.shubhamshrivastava26.motionlab.motion.Preset
import kotlinx.serialization.SerializationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream

/** What sits on disk: a versioned list, so the format can change later without losing presets. */
@Serializable
data class PresetLibrary(
    val version: Int = CURRENT_VERSION,
    val presets: List<Preset> = emptyList(),
) {
    companion object {
        const val CURRENT_VERSION = 1
    }
}

/** Stores the library as readable JSON through DataStore. */
object PresetLibrarySerializer : Serializer<PresetLibrary> {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = false
    }

    override val defaultValue: PresetLibrary = PresetLibrary()

    override suspend fun readFrom(input: InputStream): PresetLibrary = try {
        json.decodeFromString(PresetLibrary.serializer(), input.readBytes().decodeToString())
    } catch (error: SerializationException) {
        throw CorruptionException("Couldn't read saved presets", error)
    } catch (error: IllegalArgumentException) {
        throw CorruptionException("Saved presets held an invalid spec", error)
    }

    override suspend fun writeTo(t: PresetLibrary, output: OutputStream) {
        output.write(json.encodeToString(PresetLibrary.serializer(), t).encodeToByteArray())
    }
}
