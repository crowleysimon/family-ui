package com.crowleysimon.family.ui.components

import androidx.compose.foundation.background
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
import com.crowleysimon.family.ui.theme.FamilyTheme

/**
 * Miniature borderless keycap badge for hardware shortcut labels (`OK`, `Call`,
 * `1`–`9`, `*`, `←→`, `Back`). Directional and star labels render crisp
 * [FamilyIcons] vectors while preserving [label] in semantics.
 */
@Composable
fun Keycap(
    label: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    muted: Boolean = false,
    @Suppress("UNUSED_PARAMETER") tonal: Boolean = true,
) {
    val colors = FamilyTheme.colors
    val shape = RoundedCornerShape(4.dp)
    val bg = if (muted) colors.surfaceSubtle else colors.keycapFill
    val fg = if (muted) colors.textSecondary else colors.textPrimary
    val icons = keycapIconsFor(label)
    val iconSize = if (compact) 10.dp else 12.dp
    val minHeight = if (compact) 14.dp else 16.dp
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .defaultMinSize(
                minWidth = if (compact) 16.dp else 18.dp,
                minHeight = minHeight,
            )
            .background(bg, shape)
            .padding(
                horizontal = if (compact) 4.dp else 5.dp,
                vertical = if (compact) 1.dp else 1.5.dp,
            )
            .then(
                if (icons != null) Modifier.semantics { text = AnnotatedString(label) } else Modifier,
            ),
    ) {
        if (icons != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(1.dp),
                modifier = Modifier.height(if (compact) 12.dp else 14.dp),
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
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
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
