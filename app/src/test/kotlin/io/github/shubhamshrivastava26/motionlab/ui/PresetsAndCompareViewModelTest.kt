package io.github.shubhamshrivastava26.motionlab.ui

import app.cash.turbine.test
import io.github.shubhamshrivastava26.motionlab.FakePresetRepository
import io.github.shubhamshrivastava26.motionlab.MainDispatcherRule
import io.github.shubhamshrivastava26.motionlab.data.Workbench
import io.github.shubhamshrivastava26.motionlab.motion.BuiltInPresets
import io.github.shubhamshrivastava26.motionlab.motion.MotionMode
import io.github.shubhamshrivastava26.motionlab.motion.MotionSpec
import io.github.shubhamshrivastava26.motionlab.motion.Preset
import io.github.shubhamshrivastava26.motionlab.ui.compare.CompareViewModel
import io.github.shubhamshrivastava26.motionlab.ui.presets.PresetsViewModel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PresetsAndCompareViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val mine = Preset(id = "mine", name = "Mine", spec = MotionSpec.Spring(0.3f, 900f))
    private val workbench = Workbench()
    private val presets = FakePresetRepository(listOf(mine))

    @Test
    fun filterAppliesToSavedPresetsAndStarters() = runTest {
        val viewModel = PresetsViewModel(workbench, presets)
        viewModel.uiState.test {
            var loaded = awaitItem()
            while (loaded.loading) loaded = awaitItem()
            assertEquals(listOf(mine), loaded.saved)
            viewModel.setFilter(MotionMode.Tween)
            val tweens = awaitItem()
            assertTrue(tweens.saved.isEmpty())
            assertTrue(tweens.starters.isNotEmpty() && tweens.starters.all { it.spec is MotionSpec.Tween })
        }
    }

    @Test
    fun deleteAndUndoRestoreThePreset() = runTest {
        val viewModel = PresetsViewModel(workbench, presets)
        viewModel.delete(mine)
        assertTrue(presets.current.isEmpty())
        viewModel.restore(mine)
        assertEquals(listOf(mine), presets.current)
    }

    @Test
    fun openingAPresetLoadsItIntoTheLab() {
        PresetsViewModel(workbench, presets).open(mine)
        assertEquals(mine.spec, workbench.state.value.current)
        assertEquals("Mine", workbench.state.value.name)
    }

    @Test
    fun compareStartsWithTheLabAgainstAStarterAndCanSwap() = runTest {
        val viewModel = CompareViewModel(workbench, presets)
        viewModel.uiState.test {
            val state = expectMostRecentItem()
            assertEquals(CompareViewModel.LAB_ID, state.left.id)
            assertEquals(CompareViewModel.DEFAULT_RIGHT_ID, state.right.id)
            assertTrue(state.options.any { it.id == mine.id })
            assertEquals(1 + 1 + BuiltInPresets.all.size, state.options.size)

            viewModel.swap()
            val swapped = awaitItem()
            assertEquals(CompareViewModel.DEFAULT_RIGHT_ID, swapped.left.id)
            assertEquals(CompareViewModel.LAB_ID, swapped.right.id)
            assertTrue(swapped.replayKey > state.replayKey)
        }
    }

    @Test
    fun compareFollowsLiveLabEdits() = runTest {
        val viewModel = CompareViewModel(workbench, presets)
        viewModel.uiState.test {
            expectMostRecentItem()
            workbench.update { it.copy(spring = MotionSpec.Spring(0.2f, 300f)) }
            assertEquals(MotionSpec.Spring(0.2f, 300f), awaitItem().left.spec)
        }
    }

    @Test
    fun aDeletedPickFallsBackInsteadOfCrashing() = runTest {
        val viewModel = CompareViewModel(workbench, presets)
        viewModel.uiState.test {
            val first = expectMostRecentItem()
            viewModel.pickRight(first.options.first { it.id == mine.id })
            assertEquals(mine.id, awaitItem().right.id)
            presets.delete(mine.id)
            assertEquals(BuiltInPresets.all.first().id, awaitItem().right.id)
        }
    }
}
