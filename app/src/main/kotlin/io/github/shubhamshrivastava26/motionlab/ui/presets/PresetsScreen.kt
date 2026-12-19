package io.github.shubhamshrivastava26.motionlab.ui.presets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.shubhamshrivastava26.motionlab.R
import io.github.shubhamshrivastava26.motionlab.motion.MotionMode
import io.github.shubhamshrivastava26.motionlab.motion.MotionSpec
import io.github.shubhamshrivastava26.motionlab.motion.Preset
import io.github.shubhamshrivastava26.motionlab.ui.components.CurveThumbnail
import io.github.shubhamshrivastava26.motionlab.ui.components.appContainer
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun PresetsRoute(onOpenInLab: () -> Unit, modifier: Modifier = Modifier) {
    val container = appContainer()
    val viewModel = viewModel { PresetsViewModel(container.workbench, container.presets) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    PresetsScreen(
        state = state,
        onFilter = viewModel::setFilter,
        onOpen = { preset ->
            viewModel.open(preset)
            onOpenInLab()
        },
        onDelete = viewModel::delete,
        onRestore = viewModel::restore,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PresetsScreen(
    state: PresetsUiState,
    onFilter: (MotionMode?) -> Unit,
    onOpen: (Preset) -> Unit,
    onDelete: (Preset) -> Unit,
    onRestore: (Preset) -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val deletedTemplate = stringResource(R.string.deleted_message)
    val undo = stringResource(R.string.action_undo)

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = { TopAppBar(title = { Text(stringResource(R.string.tab_presets)) }) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            item(key = "filters") {
                FilterRow(state.filter, onFilter)
            }

            item(key = "saved-header") { SectionHeader(stringResource(R.string.presets_saved)) }
            if (state.saved.isEmpty() && !state.loading) {
                item(key = "saved-empty") {
                    Text(
                        stringResource(R.string.presets_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
            }
            items(state.saved, key = { "saved-${it.id}" }) { preset ->
                PresetRow(
                    preset = preset,
                    onOpen = { onOpen(preset) },
                    onDelete = {
                        onDelete(preset)
                        scope.launch {
                            val result = snackbarHostState.showSnackbar(
                                message = deletedTemplate.format(preset.name),
                                actionLabel = undo,
                                duration = SnackbarDuration.Short,
                            )
                            if (result == SnackbarResult.ActionPerformed) onRestore(preset)
                        }
                    },
                    modifier = Modifier.animateItem(),
                )
            }

            item(key = "starters-header") { SectionHeader(stringResource(R.string.presets_starters)) }
            items(state.starters, key = { "starter-${it.id}" }) { preset ->
                PresetRow(preset = preset, onOpen = { onOpen(preset) }, onDelete = null, modifier = Modifier.animateItem())
            }
        }
    }
}

@Composable
private fun FilterRow(filter: MotionMode?, onFilter: (MotionMode?) -> Unit) {
    val options = listOf(
        null to stringResource(R.string.filter_all),
        MotionMode.Spring to stringResource(R.string.mode_spring),
        MotionMode.Tween to stringResource(R.string.mode_tween),
    )
    Row(
        Modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { (mode, label) ->
            FilterChip(selected = filter == mode, onClick = { onFilter(mode) }, label = { Text(label) })
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 4.dp),
    )
}

@Composable
private fun PresetRow(preset: Preset, onOpen: () -> Unit, onDelete: (() -> Unit)?, modifier: Modifier = Modifier) {
    ListItem(
        modifier = modifier.clickable(onClickLabel = stringResource(R.string.action_open_in_lab), onClick = onOpen),
        headlineContent = { Text(preset.name) },
        supportingContent = { Text(preset.note.ifBlank { summary(preset.spec) }, maxLines = 2) },
        overlineContent = { Text(summary(preset.spec)) },
        leadingContent = { CurveThumbnail(preset.spec) },
        trailingContent = if (onDelete != null) {
            {
                IconButton(onClick = onDelete) {
                    Icon(painterResource(R.drawable.ic_delete), stringResource(R.string.action_delete))
                }
            }
        } else {
            null
        },
        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
    )
}

private fun summary(spec: MotionSpec): String = when (spec) {
    is MotionSpec.Spring -> "Spring · damping ${spec.dampingRatio} · stiffness ${spec.stiffness.roundToInt()}"
    is MotionSpec.Tween -> "Tween · ${spec.durationMillis} ms" + if (spec.delayMillis > 0) " after ${spec.delayMillis} ms" else ""
}
