package io.github.shubhamshrivastava26.motionlab.ui

import app.cash.turbine.test
import io.github.shubhamshrivastava26.motionlab.FakePresetRepository
import io.github.shubhamshrivastava26.motionlab.MainDispatcherRule
import io.github.shubhamshrivastava26.motionlab.data.Workbench
import io.github.shubhamshrivastava26.motionlab.motion.BuiltInPresets
import io.github.shubhamshrivastava26.motionlab.motion.CubicBezier
import io.github.shubhamshrivastava26.motionlab.motion.MotionMode
import io.github.shubhamshrivastava26.motionlab.motion.MotionSpec
import io.github.shubhamshrivastava26.motionlab.ui.components.PreviewComponent
import io.github.shubhamshrivastava26.motionlab.ui.lab.LabMessage
import io.github.shubhamshrivastava26.motionlab.ui.lab.LabViewModel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LabViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val workbench = Workbench()
    private val presets = FakePresetRepository()
    // Built lazily so viewModelScope is created after the rule has swapped in the test Main dispatcher.
    private val viewModel by lazy { LabViewModel(workbench, presets) }

    @Test
    fun slidersUpdateTheSharedWorkbenchWithTidyValues() = runTest {
        viewModel.setDampingRatio(0.4567f)
        viewModel.setStiffnessFraction(1f)
        val spring = workbench.state.value.spring
        assertEquals(0.46f, spring.dampingRatio, 1e-6f)
        assertEquals(10_000f, spring.stiffness, 0f)
    }

    @Test
    fun valuesOutsideTheRangesAreClamped() = runTest {
        viewModel.setDampingRatio(-3f)
        viewModel.setDuration(99_999)
        viewModel.setDelay(-50)
        assertEquals(MotionSpec.Spring.DampingRange.start, workbench.state.value.spring.dampingRatio, 1e-6f)
        assertEquals(MotionSpec.Tween.DurationRange.last, workbench.state.value.tween.durationMillis)
        assertEquals(0, workbench.state.value.tween.delayMillis)
    }

    @Test
    fun switchingModesKeepsBothSpecsAndReplays() = runTest {
        viewModel.uiState.test {
            val start = awaitItem()
            viewModel.setEasing(CubicBezier.BackOut)
            viewModel.setMode(MotionMode.Tween)
            val tween = expectMostRecentItem()
            assertEquals(MotionMode.Tween, tween.mode)
            assertEquals(CubicBezier.BackOut, (tween.spec as MotionSpec.Tween).easing)
            assertTrue(tween.replayKey > start.replayKey)

            viewModel.setMode(MotionMode.Spring)
            assertEquals(MotionSpec.Spring(), expectMostRecentItem().spec)
        }
    }

    @Test
    fun startersOnlyShowTheCurrentMode() = runTest {
        viewModel.uiState.test {
            assertTrue(awaitItem().starters.all { it.spec is MotionSpec.Spring })
            viewModel.setMode(MotionMode.Tween)
            assertTrue(expectMostRecentItem().starters.all { it.spec is MotionSpec.Tween })
        }
    }

    @Test
    fun loadingAStarterSwitchesModeAndName() = runTest {
        val starter = BuiltInPresets.byId("m3-emphasized-decelerate")!!
        viewModel.loadStarter(starter)
        val state = workbench.state.value
        assertEquals(MotionMode.Tween, state.mode)
        assertEquals(starter.spec, state.current)
        assertEquals(starter.name, state.name)
    }

    @Test
    fun savingStoresThePresetAndReportsIt() = runTest {
        viewModel.uiState.test {
            awaitItem()
            viewModel.setDampingRatio(0.3f)
            viewModel.save("  Snappy card  ")
            val state = expectMostRecentItem()
            assertEquals(LabMessage.Saved("Snappy card"), state.message)
            assertEquals("Snappy card", state.workbench.name)

            viewModel.messageShown()
            assertEquals(null, awaitItem().message)
        }
        val saved = presets.current.single()
        assertEquals("Snappy card", saved.name)
        assertEquals(0.3f, (saved.spec as MotionSpec.Spring).dampingRatio, 1e-6f)
    }

    @Test
    fun changingTheComponentOrLoopReplays() = runTest {
        viewModel.uiState.test {
            val before = awaitItem().replayKey
            viewModel.setComponent(PreviewComponent.List)
            viewModel.toggleLoop()
            val after = expectMostRecentItem()
            assertEquals(PreviewComponent.List, after.component)
            assertTrue(after.loop)
            assertEquals(before + 2, after.replayKey)
        }
    }
}
