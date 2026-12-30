package com.crowleysimon.family.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.crowleysimon.family.ui.theme.FamilyTheme
import com.crowleysimon.family.ui.theme.LocalFamilyColors

@Composable
fun ScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    subtitleColor: Color = LocalFamilyColors.current.textSecondary,
    stacked: Boolean = false,
    loading: Boolean = false,
) {
    val colors = FamilyTheme.colors
    Column(
        modifier = modifier
            .testTag("screen-header")
            .fillMaxWidth(),
    ) {
        Layout(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 11.dp, end = 11.dp, top = 3.dp, bottom = 6.dp),
            content = {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary,
                    maxLines = if (stacked) 2 else 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = if (stacked) Modifier.fillMaxWidth() else Modifier,
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = subtitleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            },
        ) { measurables, constraints ->
            val loose = constraints.copy(minWidth = 0, minHeight = 0)
            if (measurables.size == 1) {
                val titlePlaceable = measurables[0].measure(loose)
                layout(constraints.maxWidth, titlePlaceable.height) {
                    titlePlaceable.placeRelative(0, 0)
                }
            } else if (stacked) {
                val titlePlaceable = measurables[0].measure(loose)
                val subtitlePlaceable = measurables[1].measure(loose)
                layout(constraints.maxWidth, titlePlaceable.height + subtitlePlaceable.height) {
                    titlePlaceable.placeRelative(0, 0)
                    subtitlePlaceable.placeRelative(0, titlePlaceable.height)
                }
            } else {
                val gapPx = 8.dp.roundToPx()
                val subtitleReserve = measurables[1].maxIntrinsicWidth(constraints.maxHeight)
                    .coerceAtMost((constraints.maxWidth * 0.45f).toInt())
                val titlePlaceable = measurables[0].measure(
                    loose.copy(maxWidth = (constraints.maxWidth - subtitleReserve - gapPx).coerceAtLeast(0)),
                )
                val subtitlePlaceable = measurables[1].measure(
                    loose.copy(maxWidth = (constraints.maxWidth - titlePlaceable.width - gapPx).coerceAtLeast(0)),
                )
                layout(constraints.maxWidth, maxOf(titlePlaceable.height, subtitlePlaceable.height)) {
                    titlePlaceable.placeRelative(0, 0)
                    val subtitleX = (constraints.maxWidth - subtitlePlaceable.width)
                        .coerceAtLeast(titlePlaceable.width + gapPx)
                    val subtitleY = ((titlePlaceable.height - subtitlePlaceable.height) / 2).coerceAtLeast(0)
                    subtitlePlaceable.placeRelative(subtitleX, subtitleY)
                }
            }
        }
        if (loading) {
            // Wrap so testTag("screen-header-loading") measures the exact 2.dp
            // bar height rather than M3 LinearProgressIndicator's 20.dp expanded
            // semantics bounds.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .testTag("screen-header-loading"),
            ) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxSize(),
                    color = colors.accent,
                    trackColor = colors.divider,
                )
            }
        }
    }
}
