package com.crowleysimon.family.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Position of a row inside a segmented Material 3 Expressive list group. */
enum class ListPosition { Single, First, Middle, Last }

/** Provided automatically by [DpadList] so every selectable run gets segmented corners. */
val LocalListPosition = compositionLocalOf { ListPosition.Single }

@Composable
fun FocusableRow(
    focused: Boolean,
    modifier: Modifier = Modifier,
    position: ListPosition = LocalListPosition.current,
    onClick: (() -> Unit)? = null,
    horizontalContentPadding: Dp = 12.dp,
    shortcutNumber: Int? = null,
    hideShortcutSemantics: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val motion = MaterialTheme.motionScheme
    val borderColor by animateColorAsState(
        targetValue = if (focused) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = motion.fastEffectsSpec(),
        label = "rowBorder",
    )
    val containerColor by animateColorAsState(
        targetValue = if (focused) {
            MaterialTheme.colorScheme.surfaceContainerHigh
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        animationSpec = motion.fastEffectsSpec(),
        label = "rowContainer",
    )
    val outerCorner = 20.dp
    val innerCorner = 6.dp
    val topTarget = if (focused || position == ListPosition.Single || position == ListPosition.First) {
        outerCorner
    } else {
        innerCorner
    }
    val bottomTarget = if (focused || position == ListPosition.Single || position == ListPosition.Last) {
        outerCorner
    } else {
        innerCorner
    }
    val topCorner by animateDpAsState(
        targetValue = topTarget,
        animationSpec = motion.fastSpatialSpec(),
        label = "rowTopCorner",
    )
    val bottomCorner by animateDpAsState(
        targetValue = bottomTarget,
        animationSpec = motion.fastSpatialSpec(),
        label = "rowBottomCorner",
    )
    val shape = RoundedCornerShape(
        topStart = topCorner,
        topEnd = topCorner,
        bottomStart = bottomCorner,
        bottomEnd = bottomCorner,
    )
    val rowModifier = modifier
        .fillMaxWidth()
        .semantics { selected = focused }
        .padding(horizontal = 8.dp, vertical = 1.5.dp)
        .clip(shape)
        .background(containerColor, shape)
        .border(2.dp, borderColor, shape)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
        .padding(horizontal = horizontalContentPadding, vertical = 6.dp)

    if (shortcutNumber != null && shortcutNumber in 1..9) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = rowModifier,
        ) {
            Keycap(
                label = "$shortcutNumber",
                modifier = if (hideShortcutSemantics) Modifier.clearAndSetSemantics {} else Modifier,
            )
            Column(
                modifier = Modifier.weight(1f),
                content = content,
            )
        }
    } else {
        Column(
            modifier = rowModifier,
            content = content,
        )
    }
}
