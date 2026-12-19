package io.github.shubhamshrivastava26.motionlab

import android.app.Application
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.dataStore
import io.github.shubhamshrivastava26.motionlab.data.DataStorePresetRepository
import io.github.shubhamshrivastava26.motionlab.data.PresetLibrary
import io.github.shubhamshrivastava26.motionlab.data.PresetLibrarySerializer
import io.github.shubhamshrivastava26.motionlab.data.PresetRepository
import io.github.shubhamshrivastava26.motionlab.data.Workbench

private val Context.presetStore: DataStore<PresetLibrary> by dataStore(
    fileName = "presets.json",
    serializer = PresetLibrarySerializer,
)

/** Hand-rolled dependency container: the app is small enough that a DI framework would be noise. */
class AppContainer(context: Context) {
    val workbench = Workbench()
    val presets: PresetRepository = DataStorePresetRepository(context.presetStore)
}

class MotionLabApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
