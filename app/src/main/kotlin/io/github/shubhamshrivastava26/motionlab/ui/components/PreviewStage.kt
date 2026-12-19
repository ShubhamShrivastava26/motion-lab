package io.github.shubhamshrivastava26.motionlab.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

import io.github.shubhamshrivastava26.motionlab.ui.theme.MotionLabTheme

/**
 * Shows [component] moving with [playback]. Progress goes 0→1 and may overshoot,
 * and the pieces are laid out so an overshoot never reveals a gap.
 */
@Composable
fun PreviewStage(
    component: PreviewComponent,
    playback: PlaybackState,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 240.dp,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .clearAndSetSemantics { contentDescription = "${component.label} preview" },
        contentAlignment = Alignment.Center,
    ) {
        when (component) {
            PreviewComponent.Card -> CardPreview { playback.value() }
            PreviewComponent.Sheet -> SheetPreview { playback.value() }
            PreviewComponent.Button -> ButtonPreview(onTap) { playback.value() }
            PreviewComponent.Switch -> SwitchPreview { playback.value() }
            PreviewComponent.List -> ListPreview(count = playback.count) { index -> playback.value(index) }
        }
    }
}

@Composable
private fun CardPreview(progress: () -> Float) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth(0.86f)
            .widthIn(max = 260.dp)
            .graphicsLayer {
                val p = progress()
                translationY = (1f - p) * 96.dp.toPx()
                val scale = lerp(0.8f, 1f, p)
                scaleX = scale
                scaleY = scale
                alpha = p.coerceIn(0f, 1f)
            },
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.tertiaryContainer),
            )
            Spacer(Modifier.width(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("New message", style = MaterialTheme.typography.titleSmall, maxLines = 1)
                SkeletonLine(width = 120.dp)
                SkeletonLine(width = 80.dp)
            }
        }
    }
}

@Composable
private fun SheetPreview(progress: () -> Float) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val sheetHeight = maxHeight * 0.64f
        val spare = 48.dp // extra sheet below the edge, so a spring's overshoot never shows a gap
        val scrim = MaterialTheme.colorScheme.scrim
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = progress().coerceIn(0f, 1f) * 0.36f }
                .background(scrim),
        )
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(sheetHeight + spare)
                .graphicsLayer {
                    translationY = spare.toPx() + (1f - progress()) * (sheetHeight + spare).toPx()
                },
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shadowElevation = 4.dp,
        ) {
            Column(
                Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    Modifier
                        .align(Alignment.CenterHorizontally)
                        .size(width = 32.dp, height = 4.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)),
                )
                Text("Share to", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    repeat(4) {
                        Box(
                            Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                        )
                    }
                }
                SkeletonLine(width = 180.dp)
            }
        }
    }
}

@Composable
private fun ButtonPreview(onTap: () -> Unit, progress: () -> Float) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Button(
            onClick = onTap,
            modifier = Modifier.graphicsLayer {
                val scale = lerp(0.7f, 1f, progress())
                scaleX = scale
                scaleY = scale
            },
        ) {
            Text("Add to cart")
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "Tap the button to play it again",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SwitchPreview(progress: () -> Float) {
    val off = MaterialTheme.colorScheme.surfaceContainerLow
    val on = MaterialTheme.colorScheme.primary
    val outline = MaterialTheme.colorScheme.outline
    val thumbOff = MaterialTheme.colorScheme.outline
    val thumbOn = MaterialTheme.colorScheme.onPrimary
    val trackWidth = 112.dp
    val trackHeight = 64.dp
    val thumb = 48.dp
    val inset = 8.dp
    Box(
        Modifier
            .size(trackWidth, trackHeight)
            .drawBehind {
                val p = progress().coerceIn(0f, 1f)
                val radius = CornerRadius(size.height / 2f)
                drawRoundRect(color = lerp(off, on, p), cornerRadius = radius)
                if (p < 1f) {
                    drawRoundRect(
                        color = outline.copy(alpha = 1f - p),
                        cornerRadius = radius,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx()),
                    )
                }
            },
    ) {
        Box(
            Modifier
                .offset {
                    val travel = (trackWidth - thumb - inset * 2).toPx()
                    IntOffset(x = (inset.toPx() + travel * progress()).toInt(), y = inset.roundToPx())
                }
                .size(thumb)
                .drawBehind {
                    drawCircle(lerp(thumbOff, thumbOn, progress().coerceIn(0f, 1f)))
                },
        )
    }
}

@Composable
private fun ListPreview(count: Int, progress: (Int) -> Float) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        repeat(count) { index ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        val p = progress(index)
                        translationX = (1f - p) * 72.dp.toPx()
                        alpha = p.coerceIn(0f, 1f)
                    },
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                    )
                    Spacer(Modifier.width(12.dp))
                    SkeletonLine(width = (110 - index * 14).dp)
                }
            }
        }
    }
}

@Composable
private fun SkeletonLine(width: Dp, color: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.22f)) {
    Box(
        Modifier
            .size(width = width, height = 10.dp)
            .clip(CircleShape)
            .background(color),
    )
}

@Preview(showBackground = true)
@Composable
private fun StagePreview() {
    MotionLabTheme(dynamicColor = false) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            PreviewComponent.entries.forEach { component ->
                val playback = rememberPlayback(
                    spec = io.github.shubhamshrivastava26.motionlab.motion.MotionSpec.Spring(),
                    replayKey = 0,
                    loop = false,
                    count = component.itemCount,
                    staggerMillis = component.staggerMillis,
                )
                PreviewStage(component, playback, onTap = {}, height = 200.dp)
            }
        }
    }
}
