package io.github.shubhamshrivastava26.motionlab.ui.compare

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.shubhamshrivastava26.motionlab.R
import io.github.shubhamshrivastava26.motionlab.motion.MotionMetrics
import io.github.shubhamshrivastava26.motionlab.motion.MotionSpec
import io.github.shubhamshrivastava26.motionlab.ui.components.ComponentPicker
import io.github.shubhamshrivastava26.motionlab.ui.components.CurveLine
import io.github.shubhamshrivastava26.motionlab.ui.components.MotionCurveGraph
import io.github.shubhamshrivastava26.motionlab.ui.components.PlaybackState
import io.github.shubhamshrivastava26.motionlab.ui.components.PreviewStage
import io.github.shubhamshrivastava26.motionlab.ui.components.appContainer
import io.github.shubhamshrivastava26.motionlab.ui.components.rememberPlayback
import kotlin.math.roundToInt

@Composable
fun CompareRoute(modifier: Modifier = Modifier) {
    val container = appContainer()
    val viewModel = viewModel { CompareViewModel(container.workbench, container.presets) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CompareScreen(state, viewModel, modifier)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CompareScreen(state: CompareUiState, viewModel: CompareViewModel, modifier: Modifier = Modifier) {
    val leftColor = MaterialTheme.colorScheme.primary
    val rightColor = MaterialTheme.colorScheme.tertiary

    // Both sides share one replay key, so they always start on the same frame.
    val left = rememberPlayback(state.left.spec, state.replayKey, loop = false, state.component.itemCount, state.component.staggerMillis)
    val right = rememberPlayback(state.right.spec, state.replayKey, loop = false, state.component.itemCount, state.component.staggerMillis)

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.tab_compare)) },
                actions = {
                    IconButton(onClick = viewModel::swap) {
                        Icon(painterResource(R.drawable.ic_swap), stringResource(R.string.action_swap))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                stringResource(R.string.compare_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            ComponentPicker(selected = state.component, onSelect = viewModel::setComponent)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Side(
                    tag = stringResource(R.string.compare_left),
                    color = leftColor,
                    selected = state.left,
                    options = state.options,
                    playback = left,
                    state = state,
                    onPick = viewModel::pickLeft,
                    onReplay = viewModel::replay,
                    modifier = Modifier.weight(1f),
                )
                Side(
                    tag = stringResource(R.string.compare_right),
                    color = rightColor,
                    selected = state.right,
                    options = state.options,
                    playback = right,
                    state = state,
                    onPick = viewModel::pickRight,
                    onReplay = viewModel::replay,
                    modifier = Modifier.weight(1f),
                )
            }
            FilledTonalButton(onClick = viewModel::replay, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Icon(painterResource(R.drawable.ic_replay), contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text(stringResource(R.string.action_replay))
            }
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                MotionCurveGraph(
                    lines = remember(state.left.spec, state.right.spec, leftColor, rightColor) {
                        listOf(CurveLine(state.left.spec, leftColor), CurveLine(state.right.spec, rightColor))
                    },
                    playheadMillis = { maxOf(left.elapsedMillis, right.elapsedMillis) },
                    modifier = Modifier.padding(12.dp),
                    height = 200.dp,
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun Side(
    tag: String,
    color: Color,
    selected: CompareOption,
    options: List<CompareOption>,
    playback: PlaybackState,
    state: CompareUiState,
    onPick: (CompareOption) -> Unit,
    onReplay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        PreviewStage(component = state.component, playback = playback, onTap = onReplay, height = 220.dp)
        OptionPicker(tag, color, selected, options, onPick)
        SpecSummary(selected.spec)
    }
}

@Composable
private fun OptionPicker(
    tag: String,
    color: Color,
    selected: CompareOption,
    options: List<CompareOption>,
    onPick: (CompareOption) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { open = true }, modifier = Modifier.fillMaxWidth()) {
            Box(
                Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color),
            )
            Spacer(Modifier.size(8.dp))
            Text("$tag  ${selected.label}", maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.label, modifier = Modifier.widthIn(max = 260.dp)) },
                    onClick = {
                        onPick(option)
                        open = false
                    },
                )
            }
        }
    }
}

@Composable
private fun SpecSummary(spec: MotionSpec) {
    val metrics = remember(spec) { MotionMetrics.of(spec) }
    val kind = when (spec) {
        is MotionSpec.Spring -> "spring ${spec.dampingRatio} / ${spec.stiffness.roundToInt()}"
        is MotionSpec.Tween -> "tween ${spec.durationMillis} ms"
    }
    val overshoot = if (metrics.overshoot > 0.005f) " · ${(metrics.overshoot * 100).roundToInt()}% over" else ""
    Text(
        "$kind\n${metrics.totalMillis} ms$overshoot",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
    )
}
