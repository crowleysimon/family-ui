package com.crowleysimon.family.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.crowleysimon.family.ui.theme.FamilyTheme

/**
 * A single hardware softkey descriptor. Identity equality is deliberate:
 * Compose must not skip a bar whose label is unchanged when a local function
 * reference captures new state.
 */
class Softkey(val key: String, val label: String, val onClick: (() -> Unit)? = null)

/**
 * Flush 1-row, 3-zone hardware softkey footer for `family-ui` v2.
 *
 * Maps directly to physical keypad columns (`left` / `center` / `right`),
 * owns the bottom `safeDrawing` inset behind its background, and never wraps
 * to two rows.
 */
@Composable
fun SoftkeyBar(
    left: Softkey? = null,
    center: Softkey? = null,
    right: Softkey? = null,
    modifier: Modifier = Modifier,
) {
    val style = LocalFamilyHintBarStyle.current
    val resolvedLeft = left?.takeIf { it.key.isNotBlank() }
    val resolvedCenter = center?.takeIf { it.key.isNotBlank() }
    val resolvedRight = right?.takeIf { it.key.isNotBlank() }

    if (style == FamilyHintBarStyle.OFF ||
        (resolvedLeft == null && resolvedCenter == null && resolvedRight == null)
    ) {
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)),
        )
        return
    }

    val compact = style == FamilyHintBarStyle.COMPACT
    val colors = FamilyTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("hint-bar")
            // Background precedes windowInsetsPadding so the footer color fills
            // cleanly behind the system navigation bar.
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)),
    ) {
        HorizontalDivider(thickness = 1.dp, color = colors.divider)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (compact) 24.dp else 28.dp)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SoftkeySlot(
                slot = resolvedLeft,
                slotTag = "softkey-left",
                alignment = Alignment.CenterStart,
                compact = compact,
                modifier = Modifier.weight(1f),
            )
            SoftkeySlot(
                slot = resolvedCenter,
                slotTag = "softkey-center",
                alignment = Alignment.Center,
                compact = compact,
                modifier = Modifier.weight(1f),
            )
            SoftkeySlot(
                slot = resolvedRight,
                slotTag = "softkey-right",
                alignment = Alignment.CenterEnd,
                compact = compact,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun SoftkeySlot(
    slot: Softkey?,
    slotTag: String,
    alignment: Alignment,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    if (slot == null) {
        Spacer(modifier = modifier)
        return
    }
    val colors = FamilyTheme.colors
    val textStyle = if (compact) {
        MaterialTheme.typography.labelSmall
    } else {
        MaterialTheme.typography.labelMedium
    }
    Box(
        contentAlignment = alignment,
        modifier = modifier.testTag(slotTag),
    ) {
        Row(
            modifier = Modifier
                .testTag("hint-${slot.key}")
                .focusProperties { canFocus = false }
                .clickable(enabled = slot.onClick != null) { slot.onClick?.invoke() }
                .padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Keycap(
                label = slot.key,
                compact = compact,
                tonal = true,
            )
            Text(
                text = slot.label,
                style = textStyle,
                color = colors.textSecondary,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
