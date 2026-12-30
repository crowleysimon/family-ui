package com.crowleysimon.family.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.crowleysimon.family.ui.theme.FamilyMotion
import com.crowleysimon.family.ui.theme.FamilyTheme

/**
 * Compact `30×16.dp` capsule switch replacing oversized Material 3 `Switch`
 * controls on compact keypad screens.
 */
@Composable
fun HardwareSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = FamilyTheme.colors
    val trackColor by animateColorAsState(
        targetValue = if (checked) colors.accent else colors.surfaceMuted,
        animationSpec = FamilyMotion.fastSpec(),
        label = "switchTrack",
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) colors.onAccent else colors.toggleOffKnob,
        animationSpec = FamilyMotion.fastSpec(),
        label = "switchThumb",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 14.dp else 0.dp,
        animationSpec = FamilyMotion.fastSpec(),
        label = "switchOffset",
    )
    val interactionModifier = if (onCheckedChange != null) {
        Modifier.toggleable(
            value = checked,
            role = Role.Switch,
            onValueChange = onCheckedChange,
        )
    } else {
        Modifier.semantics {
            role = Role.Switch
            toggleableState = ToggleableState(checked)
        }
    }
    Box(
        contentAlignment = Alignment.CenterStart,
        modifier = modifier
            .size(width = 30.dp, height = 16.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(trackColor)
            .then(interactionModifier)
            .padding(2.dp),
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(thumbOffset.roundToPx(), 0) }
                .size(12.dp)
                .background(thumbColor, CircleShape),
        )
    }
}

/**
 * Compact `5.dp` rounded pill slider track (controlled via hardware `←`/`→`).
 */
@Composable
fun HardwareSlider(
    value: Float,
    modifier: Modifier = Modifier,
) {
    LinearPillTrack(
        fraction = value,
        height = 5.dp,
        modifier = modifier,
    )
}

/**
 * Compact `4.dp` rounded pill progress bar replacing wavy M3 indicators.
 */
@Composable
fun HardwareProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    LinearPillTrack(
        fraction = progress,
        height = 4.dp,
        modifier = modifier,
    )
}

@Composable
private fun LinearPillTrack(
    fraction: Float,
    height: Dp,
    modifier: Modifier = Modifier,
) {
    val colors = FamilyTheme.colors
    val clamped = fraction.coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = clamped,
        animationSpec = FamilyMotion.fastSpec(),
        label = "pillTrackProgress",
    )
    val pill = RoundedCornerShape(999.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(pill)
            .background(colors.surfaceMuted)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = clamped,
                    range = 0f..1f,
                )
            },
    ) {
        if (animatedFraction > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedFraction)
                    .fillMaxHeight()
                    .background(colors.accent, pill),
            )
        }
    }
}

/**
 * Inline compact segmented selector (`Ring | Vibrate | Silent`) designed for
 * in-place `←`/`→` adjustments without pushing a picker screen.
 */
@Composable
fun InlineSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FamilyTheme.colors
    val shape = RoundedCornerShape(5.dp)
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEachIndexed { index, label ->
            val isSelected = index == selectedIndex
            val container by animateColorAsState(
                targetValue = if (isSelected) colors.accent else colors.surfaceMuted,
                animationSpec = FamilyMotion.fastSpec(),
                label = "inlineSegBg",
            )
            val contentColor by animateColorAsState(
                targetValue = if (isSelected) colors.onAccent else colors.textSecondary,
                animationSpec = FamilyMotion.fastSpec(),
                label = "inlineSegFg",
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                ),
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .weight(1f)
                    .focusProperties { canFocus = false }
                    .clip(shape)
                    .background(container, shape)
                    .clickable { onSelect(index) }
                    .semantics {
                        selected = isSelected
                        role = Role.Tab
                    }
                    .padding(horizontal = 6.dp, vertical = 4.dp),
            )
        }
    }
}

/**
 * Compact borderless `5.dp`-radius filter pills (`State: Unread`, `Feed: All`).
 * Gains a `1.5.dp` accent border only when focused.
 */
@Composable
fun FilterStrip(
    items: List<Pair<String, String>>,
    focusedIndex: Int?,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FamilyTheme.colors
    val shape = RoundedCornerShape(5.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 11.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        items.forEachIndexed { index, (label, value) ->
            val isFocused = index == focusedIndex
            val borderColor by animateColorAsState(
                targetValue = if (isFocused) colors.accent else Color.Transparent,
                animationSpec = FamilyMotion.fastSpec(),
                label = "filterStripBorder",
            )
            val container by animateColorAsState(
                targetValue = if (isFocused) colors.focusFill else colors.surfaceSubtle,
                animationSpec = FamilyMotion.fastSpec(),
                label = "filterStripBg",
            )
            Text(
                text = "$label: $value",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (isFocused) FontWeight.SemiBold else FontWeight.Medium,
                ),
                color = if (isFocused) colors.textPrimary else colors.textSecondary,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .focusProperties { canFocus = false }
                    .clip(shape)
                    .background(container, shape)
                    .border(width = 1.5.dp, color = borderColor, shape = shape)
                    .then(if (isFocused) Modifier.testTag("filter-strip-focused") else Modifier)
                    .clickable { onSelect(index) }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
}
