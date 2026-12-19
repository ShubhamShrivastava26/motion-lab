package io.github.shubhamshrivastava26.motionlab.data

import androidx.datastore.core.CorruptionException
import io.github.shubhamshrivastava26.motionlab.motion.BuiltInPresets
import io.github.shubhamshrivastava26.motionlab.motion.CubicBezier
import io.github.shubhamshrivastava26.motionlab.motion.MotionSpec
import io.github.shubhamshrivastava26.motionlab.motion.Preset
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

class PresetLibrarySerializerTest {

    @Test
    fun roundTripsEveryKindOfSpec() = runTest {
        val library = PresetLibrary(
            presets = listOf(
                Preset("a", "Spring", MotionSpec.Spring(0.4f, 700f)),
                Preset("b", "Tween", MotionSpec.Tween(250, 40, CubicBezier(0.1f, 1.4f, 0.3f, 0.9f))),
            ) + BuiltInPresets.all,
        )
        val out = ByteArrayOutputStream()
        PresetLibrarySerializer.writeTo(library, out)
        val read = PresetLibrarySerializer.readFrom(ByteArrayInputStream(out.toByteArray()))
        assertEquals(library, read)
    }

    @Test
    fun ignoresFieldsFromNewerVersions() = runTest {
        val json = """{"version":2,"presets":[{"id":"x","name":"X","spec":{"type":"spring","dampingRatio":0.5,"stiffness":400.0,"mass":1.0},"color":"#fff"}],"theme":"dark"}"""
        val read = PresetLibrarySerializer.readFrom(ByteArrayInputStream(json.encodeToByteArray()))
        assertEquals(MotionSpec.Spring(0.5f, 400f), read.presets.single().spec)
    }

    @Test(expected = CorruptionException::class)
    fun reportsGarbageAsCorruption() = runTest {
        PresetLibrarySerializer.readFrom(ByteArrayInputStream("not json".encodeToByteArray()))
    }

    @Test(expected = CorruptionException::class)
    fun reportsInvalidSpecsAsCorruption() = runTest {
        val json = """{"presets":[{"id":"x","name":"X","spec":{"type":"spring","dampingRatio":0,"stiffness":400}}]}"""
        PresetLibrarySerializer.readFrom(ByteArrayInputStream(json.encodeToByteArray()))
    }
}
