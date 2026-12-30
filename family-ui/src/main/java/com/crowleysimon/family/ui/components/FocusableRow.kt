package com.crowleysimon.family.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.crowleysimon.family.ui.icons.FamilyIcons
import com.crowleysimon.family.ui.theme.FamilyMotion
import com.crowleysimon.family.ui.theme.FamilyTheme

/**
 * Legacy position enum retained for source compatibility with v1 callers.
 */
@Deprecated("v2 Flush Tonal Rail rows do not use segmented card corners")
enum class ListPosition { Single, First, Middle, Last }

/**
 * Legacy composition local retained for source compatibility with v1 callers.
 */
@Deprecated("v2 Flush Tonal Rail rows do not use segmented card corners")
@Suppress("DEPRECATION")
val LocalListPosition = compositionLocalOf { ListPosition.Single }

@Composable
fun FocusableRow(
    focused: Boolean,
    modifier: Modifier = Modifier,
    @Suppress("DEPRECATION", "UNUSED_PARAMETER") position: ListPosition = LocalListPosition.current,
    onClick: (() -> Unit)? = null,
    horizontalContentPadding: Dp = 11.dp,
    verticalContentPadding: Dp = 7.dp,
    shortcutNumber: Int? = null,
    hideShortcutSemantics: Boolean = false,
    showChevron: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = FamilyTheme.colors
    val containerColor by animateColorAsState(
        targetValue = if (focused) colors.focusFill else Color.Transparent,
        animationSpec = FamilyMotion.fastSpec(),
        label = "rowContainer",
    )
    val railAlpha by animateFloatAsState(
        targetValue = if (focused) 1f else 0f,
        animationSpec = FamilyMotion.fastSpec(),
        label = "rowRailAlpha",
    )
    val badgeColor by animateColorAsState(
        targetValue = if (focused) colors.accent else Color.Transparent,
        animationSpec = FamilyMotion.fastSpec(),
        label = "rowBadgeBg",
    )
    val badgeTextColor by animateColorAsState(
        targetValue = if (focused) colors.onAccent else colors.textSecondary,
        animationSpec = FamilyMotion.fastSpec(),
        label = "rowBadgeFg",
    )
    val accentColor = colors.accent

    val rowModifier = modifier
        .fillMaxWidth()
        .semantics { selected = focused }
        .padding(vertical = 1.dp)
        .background(containerColor)
        .drawWithContent {
            drawContent()
            if (railAlpha > 0f) {
                val railWidth = 3.dp.toPx()
                val insetY = 3.dp.toPx()
                val railHeight = (size.height - insetY * 2f).coerceAtLeast(0f)
                val radius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                val path = Path().apply {
                    addRoundRect(
                        RoundRect(
                            left = 0f,
                            top = insetY,
                            right = railWidth,
                            bottom = insetY + railHeight,
                            topLeftCornerRadius = CornerRadius.Zero,
                            topRightCornerRadius = radius,
                            bottomRightCornerRadius = radius,
                            bottomLeftCornerRadius = CornerRadius.Zero,
                        ),
                    )
                }
                drawPath(path = path, color = accentColor.copy(alpha = railAlpha))
            }
        }
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
        .padding(horizontal = horizontalContentPadding, vertical = verticalContentPadding)

    val hasShortcut = shortcutNumber != null && shortcutNumber in 1..9
    val hasTrailingChevron = showChevron && focused

    if (hasShortcut || hasTrailingChevron) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = rowModifier,
        ) {
            if (hasShortcut) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(17.dp)
                        .background(badgeColor, RoundedCornerShape(4.dp))
                        .then(if (hideShortcutSemantics) Modifier.clearAndSetSemantics {} else Modifier),
                ) {
                    Text(
                        text = "$shortcutNumber",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (focused) FontWeight.Bold else FontWeight.SemiBold,
                        ),
                        color = badgeTextColor,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                content = content,
            )
            if (hasTrailingChevron) {
                Icon(
                    imageVector = FamilyIcons.ChevronRight,
                    contentDescription = null,
                    tint = accentColor.copy(alpha = 0.85f),
                    modifier = Modifier
                        .size(12.dp)
                        .testTag("row-chevron"),
                )
            }
        }
    } else {
        Column(
            modifier = rowModifier,
            content = content,
        )
    }
}
