package com.crowleysimon.family.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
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
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Connected Material 3 Expressive segmented tab bar: outer segments carry pill
 * end-caps, inner joins stay crisp at 6 dp, and the active tab springs into a
 * full pill filled with the app's primary accent. Tabs never take D-pad focus —
 * the screen-level Left/Right handler cycles them.
 */
@Composable
fun HomeTabs(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val motion = MaterialTheme.motionScheme
    val pillRadius = 20.dp
    val innerRadius = 6.dp
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        labels.forEachIndexed { index, label ->
            val isSelected = index == selectedIndex
            val isFirst = index == 0
            val isLast = index == labels.lastIndex
            val startCorner by animateDpAsState(
                targetValue = if (isSelected || isFirst) pillRadius else innerRadius,
                animationSpec = motion.fastSpatialSpec(),
                label = "tabStartCorner",
            )
            val endCorner by animateDpAsState(
                targetValue = if (isSelected || isLast) pillRadius else innerRadius,
                animationSpec = motion.fastSpatialSpec(),
                label = "tabEndCorner",
            )
            val shape = RoundedCornerShape(
                topStart = startCorner,
                bottomStart = startCorner,
                topEnd = endCorner,
                bottomEnd = endCorner,
            )
            val container by animateColorAsState(
                targetValue = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                },
                animationSpec = motion.fastEffectsSpec(),
                label = "tabContainer",
            )
            val contentColor by animateColorAsState(
                targetValue = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                animationSpec = motion.fastEffectsSpec(),
                label = "tabContent",
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = contentColor,
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(
                    minFontSize = 8.sp,
                    maxFontSize = 12.sp,
                ),
                softWrap = false,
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
                    .padding(horizontal = 6.dp, vertical = 7.dp),
            )
        }
    }
}
