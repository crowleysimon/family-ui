package com.crowleysimon.family.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.crowleysimon.family.ui.icons.FamilyIcons

/**
 * Miniature neutral keycap badge for hardware shortcut labels (`OK`, `Call`,
 * `1`–`9`, `*`, `◀▶`, `Back`) so key identifiers visually separate from
 * adjacent numbers and labels while reserving the app's accent hue for focus
 * and active state.
 *
 * Directional and star labels render crisp [FamilyIcons] vectors while still
 * exposing [label] in semantics so screen readers and UI tests observe the
 * caller's exact key text.
 *
 * Set [tonal] = true inside the [HintBar] dock so keycaps sit softly on the
 * raised `surfaceContainerHigh` dock without competing against screen content.
 */
@Composable
fun Keycap(
    label: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    muted: Boolean = false,
    tonal: Boolean = false,
) {
    val shape = RoundedCornerShape(6.dp)
    val dark = isSystemInDarkTheme()
    val bg = when {
        tonal && dark -> MaterialTheme.colorScheme.surfaceContainerHighest
        tonal -> MaterialTheme.colorScheme.surfaceContainerLow
        muted -> MaterialTheme.colorScheme.surfaceContainerHigh
        dark -> MaterialTheme.colorScheme.surfaceContainerHighest
        else -> MaterialTheme.colorScheme.surface
    }
    val fg = if (muted) {
        MaterialTheme.colorScheme.onSurfaceVariant
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val borderColor = if (muted) {
        MaterialTheme.colorScheme.outlineVariant
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
    }
    val baseStyle = if (compact) {
        MaterialTheme.typography.labelSmall
    } else {
        MaterialTheme.typography.labelMedium
    }
    val icons = keycapIconsFor(label)
    val iconSize = if (compact) 11.dp else 13.dp
    val minHeight = if (compact) 15.dp else 17.dp
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .defaultMinSize(
                minWidth = if (compact) 18.dp else 20.dp,
                minHeight = minHeight,
            )
            .background(bg, shape)
            .then(
                if (tonal) Modifier else Modifier.border(1.dp, borderColor, shape),
            )
            .padding(
                horizontal = if (compact) 5.dp else 6.dp,
                vertical = if (compact) 0.5.dp else 1.dp,
            )
            .then(
                if (icons != null) Modifier.semantics { text = AnnotatedString(label) } else Modifier,
            ),
    ) {
        if (icons != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(1.dp),
                modifier = Modifier.height(if (compact) 13.dp else 15.dp),
            ) {
                icons.forEach { vector ->
                    Icon(
                        imageVector = vector,
                        contentDescription = null,
                        tint = fg,
                        modifier = Modifier.size(iconSize),
                    )
                }
            }
        } else {
            Text(
                text = label,
                style = baseStyle.copy(
                    fontWeight = if (tonal) FontWeight.Bold else FontWeight.SemiBold,
                    fontFeatureSettings = "tnum",
                ),
                color = fg,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

private fun keycapIconsFor(label: String): List<ImageVector>? = when (label) {
    "←", "◀", "◄", "Left" -> listOf(FamilyIcons.ArrowLeft)
    "→", "▶", "►", "Right" -> listOf(FamilyIcons.ArrowRight)
    "↑", "▲", "Up" -> listOf(FamilyIcons.ArrowUp)
    "↓", "▼", "Down" -> listOf(FamilyIcons.ArrowDown)
    "←→", "◀▶", "←/→" -> listOf(FamilyIcons.ArrowLeft, FamilyIcons.ArrowRight)
    "↑↓", "▲▼", "↑/↓" -> listOf(FamilyIcons.ArrowUp, FamilyIcons.ArrowDown)
    "*", "✱" -> listOf(FamilyIcons.Asterisk)
    else -> null
}
