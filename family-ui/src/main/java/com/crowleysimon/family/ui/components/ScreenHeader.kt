package com.crowleysimon.family.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun ScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    subtitleColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    stacked: Boolean = false,
) {
    Layout(
        modifier = modifier
            .testTag("screen-header")
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        content = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = if (stacked) 2 else 1,
                overflow = TextOverflow.Ellipsis,
                modifier = if (stacked) Modifier.fillMaxWidth() else Modifier,
            )
            if (subtitle != null) {
                Text(
                    text = if (stacked) subtitle else "  $subtitle",
                    style = MaterialTheme.typography.bodySmall,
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
            // Reserve only what the subtitle intrinsically needs (capped at half
            // the row) so a short subtitle lets a long title use the surplus.
            val subtitleNeed = measurables[1].maxIntrinsicWidth(constraints.maxHeight)
            val subtitleShare = subtitleNeed.coerceAtMost(constraints.maxWidth / 2)
            val titlePlaceable = measurables[0].measure(
                loose.copy(maxWidth = constraints.maxWidth - subtitleShare),
            )
            val subtitlePlaceable = measurables[1].measure(
                loose.copy(maxWidth = constraints.maxWidth - titlePlaceable.width),
            )
            layout(constraints.maxWidth, maxOf(titlePlaceable.height, subtitlePlaceable.height)) {
                titlePlaceable.placeRelative(0, 0)
                val subtitleY = ((titlePlaceable.height - subtitlePlaceable.height) / 2).coerceAtLeast(0)
                subtitlePlaceable.placeRelative(titlePlaceable.width, subtitleY)
            }
        }
    }
}
