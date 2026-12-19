package io.github.shubhamshrivastava26.motionlab.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** A scrolling row of chips for choosing which UI piece the spec plays on. */
@Composable
fun ComponentPicker(
    selected: PreviewComponent,
    onSelect: (PreviewComponent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        PreviewComponent.entries.forEach { component ->
            FilterChip(
                selected = component == selected,
                onClick = { onSelect(component) },
                label = { Text(component.label) },
            )
        }
    }
}
