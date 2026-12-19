package io.github.shubhamshrivastava26.motionlab.ui.export

import android.content.ClipData
import android.content.Intent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.shubhamshrivastava26.motionlab.R
import io.github.shubhamshrivastava26.motionlab.motion.ComposeCodeGenerator
import io.github.shubhamshrivastava26.motionlab.motion.MotionSpec
import io.github.shubhamshrivastava26.motionlab.motion.SnippetStyle
import io.github.shubhamshrivastava26.motionlab.ui.theme.CodeTextStyle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportSheet(
    spec: MotionSpec,
    name: String,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    var style by rememberSaveable { mutableStateOf(SnippetStyle.Spec) }
    val code = remember(spec, name, style) { ComposeCodeGenerator.generate(spec, name, style) }

    val clipboard = LocalClipboard.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var copied by remember { mutableStateOf(false) }
    LaunchedEffect(copied) {
        if (copied) {
            delay(1_600)
            copied = false
        }
    }

    val colors = MaterialTheme.colorScheme
    val highlighted = remember(code, colors) {
        highlightKotlin(
            code,
            CodeColors(
                plain = colors.onSurface,
                keyword = colors.tertiary,
                number = colors.primary,
                string = colors.secondary,
                call = colors.primary,
                comment = colors.onSurfaceVariant,
            ),
        )
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(stringResource(R.string.export_title), style = MaterialTheme.typography.titleLarge)

            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                SnippetStyle.entries.forEachIndexed { index, option ->
                    SegmentedButton(
                        selected = style == option,
                        onClick = { style = option },
                        shape = SegmentedButtonDefaults.itemShape(index, SnippetStyle.entries.size),
                    ) {
                        Text(option.label, maxLines = 1)
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.surfaceContainerHighest,
                modifier = Modifier.fillMaxWidth(),
            ) {
                SelectionContainer {
                    Text(
                        text = highlighted,
                        style = CodeTextStyle,
                        softWrap = false,
                        modifier = Modifier
                            .horizontalScroll(rememberScrollState())
                            .padding(16.dp),
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilledTonalButton(
                    onClick = {
                        scope.launch {
                            clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("Compose code", code)))
                            copied = true
                        }
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        painterResource(if (copied) R.drawable.ic_check else R.drawable.ic_copy),
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize),
                    )
                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                    Text(stringResource(if (copied) R.string.action_copied else R.string.action_copy))
                }
                val chooserTitle = stringResource(R.string.share_chooser)
                OutlinedButton(
                    onClick = {
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, code)
                        }
                        context.startActivity(Intent.createChooser(send, chooserTitle))
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        painterResource(R.drawable.ic_share),
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize),
                    )
                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                    Text(stringResource(R.string.action_share))
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
