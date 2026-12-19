package io.github.shubhamshrivastava26.motionlab.ui.lab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.shubhamshrivastava26.motionlab.R
import io.github.shubhamshrivastava26.motionlab.motion.MotionMetrics
import io.github.shubhamshrivastava26.motionlab.motion.MotionMode
import io.github.shubhamshrivastava26.motionlab.motion.MotionSpec
import io.github.shubhamshrivastava26.motionlab.ui.components.ComponentPicker
import io.github.shubhamshrivastava26.motionlab.ui.components.CurveLine
import io.github.shubhamshrivastava26.motionlab.ui.components.MotionCurveGraph
import io.github.shubhamshrivastava26.motionlab.ui.components.PlaybackState
import io.github.shubhamshrivastava26.motionlab.ui.components.PreviewStage
import io.github.shubhamshrivastava26.motionlab.ui.components.appContainer
import io.github.shubhamshrivastava26.motionlab.ui.components.rememberAnimationsDisabled
import io.github.shubhamshrivastava26.motionlab.ui.components.rememberPlayback
import io.github.shubhamshrivastava26.motionlab.ui.export.ExportSheet
import kotlin.math.roundToInt

@Composable
fun LabRoute(modifier: Modifier = Modifier) {
    val container = appContainer()
    val viewModel = viewModel { LabViewModel(container.workbench, container.presets) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LabScreen(state = state, viewModel = viewModel, modifier = modifier)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LabScreen(state: LabUiState, viewModel: LabViewModel, modifier: Modifier = Modifier) {
    val snackbarHostState = remember { SnackbarHostState() }
    var showSave by rememberSaveable { mutableStateOf(false) }
    var showExport by rememberSaveable { mutableStateOf(false) }

    val savedMessage = state.message?.let { message ->
        when (message) {
            is LabMessage.Saved -> stringResource(R.string.saved_message, message.name)
        }
    }
    LaunchedEffect(savedMessage) {
        if (savedMessage != null) {
            snackbarHostState.showSnackbar(savedMessage)
            viewModel.messageShown()
        }
    }

    val playback = rememberPlayback(
        spec = state.spec,
        replayKey = state.replayKey,
        loop = state.loop,
        count = state.component.itemCount,
        staggerMillis = state.component.staggerMillis,
    )

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(R.string.app_name))
                        Text(
                            state.workbench.name,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showSave = true }) {
                        Icon(painterResource(R.drawable.ic_bookmark_add), stringResource(R.string.action_save))
                    }
                    IconButton(onClick = { showExport = true }) {
                        Icon(painterResource(R.drawable.ic_code), stringResource(R.string.action_export))
                    }
                },
            )
        },
    ) { padding ->
        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            val wide = maxWidth >= 840.dp
            if (wide) {
                Row(
                    Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    Column(
                        Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        ModeToggle(state.mode, viewModel::setMode)
                        StageCard(state, playback, viewModel)
                        if (state.mode == MotionMode.Spring) SpringGraphCard(state.workbench.spring, playback)
                        Spacer(Modifier.height(16.dp))
                    }
                    Column(
                        Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Spacer(Modifier.height(4.dp))
                        Controls(state, playback, viewModel)
                        Spacer(Modifier.height(16.dp))
                    }
                }
            } else {
                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(PaddingValues(horizontal = 16.dp)),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    ModeToggle(state.mode, viewModel::setMode)
                    StageCard(state, playback, viewModel)
                    if (state.mode == MotionMode.Spring) SpringGraphCard(state.workbench.spring, playback)
                    Controls(state, playback, viewModel)
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }

    if (showSave) {
        SavePresetDialog(
            initialName = state.workbench.name,
            onSave = { name ->
                viewModel.save(name)
                showSave = false
            },
            onDismiss = { showSave = false },
        )
    }
    if (showExport) {
        ExportSheet(spec = state.spec, name = state.workbench.name, onDismiss = { showExport = false })
    }
}

@Composable
private fun ModeToggle(mode: MotionMode, onModeChange: (MotionMode) -> Unit) {
    val labels = mapOf(
        MotionMode.Spring to stringResource(R.string.mode_spring),
        MotionMode.Tween to stringResource(R.string.mode_tween),
    )
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        MotionMode.entries.forEachIndexed { index, option ->
            SegmentedButton(
                selected = mode == option,
                onClick = { onModeChange(option) },
                shape = SegmentedButtonDefaults.itemShape(index, MotionMode.entries.size),
            ) {
                Text(labels.getValue(option))
            }
        }
    }
}

@Composable
private fun StageCard(state: LabUiState, playback: PlaybackState, viewModel: LabViewModel) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ComponentPicker(selected = state.component, onSelect = viewModel::setComponent)
            PreviewStage(component = state.component, playback = playback, onTap = viewModel::replay)
            if (rememberAnimationsDisabled()) {
                Text(
                    stringResource(R.string.animations_off),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                FilledTonalIconButton(onClick = viewModel::replay) {
                    Icon(painterResource(R.drawable.ic_replay), stringResource(R.string.action_replay))
                }
                IconToggleButton(checked = state.loop, onCheckedChange = { viewModel.toggleLoop() }) {
                    Icon(painterResource(R.drawable.ic_repeat), stringResource(R.string.action_loop))
                }
                Spacer(Modifier.width(8.dp))
                MetricsText(state.spec, state.metrics, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MetricsText(spec: MotionSpec, metrics: MotionMetrics, modifier: Modifier = Modifier) {
    val parts = buildList {
        add(
            if (spec is MotionSpec.Spring) {
                stringResource(R.string.metric_settles, metrics.totalMillis.toInt())
            } else {
                stringResource(R.string.metric_runs, metrics.totalMillis.toInt())
            },
        )
        if (metrics.overshoot > 0.005f) add(stringResource(R.string.metric_overshoot, (metrics.overshoot * 100).roundToInt()))
        if (metrics.crossings > 0) add(stringResource(R.string.metric_bounces, metrics.crossings))
    }
    Text(
        parts.joinToString(" · "),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

@Composable
private fun SpringGraphCard(spec: MotionSpec.Spring, playback: PlaybackState) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        val color = MaterialTheme.colorScheme.primary
        MotionCurveGraph(
            lines = remember(spec, color) { listOf(CurveLine(spec, color)) },
            playheadMillis = { playback.elapsedMillis },
            modifier = Modifier.padding(12.dp),
        )
    }
}

@Composable
private fun Controls(state: LabUiState, playback: PlaybackState, viewModel: LabViewModel) {
    when (state.mode) {
        MotionMode.Spring -> SpringControls(
            spec = state.workbench.spring,
            stiffnessFraction = viewModel.stiffnessFraction(state.workbench.spring.stiffness),
            onDampingChange = viewModel::setDampingRatio,
            onStiffnessFractionChange = viewModel::setStiffnessFraction,
            onChangeFinished = viewModel::replay,
        )

        MotionMode.Tween -> {
            val tween = state.workbench.tween
            TweenControls(
                spec = tween,
                onDurationChange = viewModel::setDuration,
                onDelayChange = viewModel::setDelay,
                onEasingChange = viewModel::setEasing,
                onChangeFinished = viewModel::replay,
                playheadFraction = {
                    val elapsed = playback.elapsedMillis
                    if (elapsed < 0f) -1f else (elapsed - tween.delayMillis) / tween.durationMillis
                },
            )
        }
    }
    StarterChips(starters = state.starters, onPick = viewModel::loadStarter)
}

@Composable
private fun SavePresetDialog(initialName: String, onSave: (String) -> Unit, onDismiss: () -> Unit) {
    var name by rememberSaveable { mutableStateOf(initialName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.save_title)) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(40) },
                label = { Text(stringResource(R.string.save_name_label)) },
                singleLine = true,
            )
        },
        confirmButton = {
            TextButton(onClick = { onSave(name) }, enabled = name.isNotBlank()) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}
