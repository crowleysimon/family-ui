package com.crowleysimon.family.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.crowleysimon.family.ui.theme.FamilyMotion
import com.crowleysimon.family.ui.theme.FamilyTheme

/**
 * Recessed segmented control tab bar for `family-ui` v2: a `surfaceSubtle`
 * track (`8.dp` radius) holding equal-width `6.dp` segments where the active
 * tab elevates on `surfaceElevated`. When [focused] is `true` (used by 2D-grid
 * screens handing focus up from the top row), the active segment draws a
 * crisp `1.5.dp` accent border.
 */
@Composable
fun HomeTabs(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    focused: Boolean = false,
) {
    val colors = FamilyTheme.colors
    val trackShape = RoundedCornerShape(8.dp)
    val segmentShape = RoundedCornerShape(6.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 8.dp, end = 8.dp, bottom = 4.dp)
            .background(colors.surfaceSubtle, trackShape)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        labels.forEachIndexed { index, label ->
            val isSelected = index == selectedIndex
            val container by animateColorAsState(
                targetValue = if (isSelected) colors.surfaceElevated else Color.Transparent,
                animationSpec = FamilyMotion.fastSpec(),
                label = "tabContainer",
            )
            val contentColor by animateColorAsState(
                targetValue = if (isSelected) colors.textPrimary else colors.textSecondary,
                animationSpec = FamilyMotion.fastSpec(),
                label = "tabContent",
            )
            val borderColor by animateColorAsState(
                targetValue = if (isSelected && focused) colors.accent else Color.Transparent,
                animationSpec = FamilyMotion.fastSpec(),
                label = "tabFocusBorder",
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                ),
                color = contentColor,
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(
                    minFontSize = 9.sp,
                    maxFontSize = 11.5.sp,
                ),
                softWrap = false,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .weight(1f)
                    .focusProperties { canFocus = false }
                    .then(
                        if (isSelected && !colors.isDark) {
                            Modifier.shadow(1.dp, segmentShape)
                        } else {
                            Modifier
                        },
                    )
                    .clip(segmentShape)
                    .background(container, segmentShape)
                    .border(width = 1.5.dp, color = borderColor, shape = segmentShape)
                    .then(
                        if (isSelected && focused) {
                            Modifier.testTag("home-tabs-focused")
                        } else {
                            Modifier
                        },
                    )
                    .clickable { onSelect(index) }
                    .semantics {
                        selected = isSelected
                        role = Role.Tab
                    }
                    .padding(horizontal = 4.dp, vertical = 4.5.dp),
            )
        }
    }
}
