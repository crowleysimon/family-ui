package com.crowleysimon.family.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * A hint descriptor is rebuilt with fresh callbacks whenever its screen changes.
 * Identity equality is deliberate: Compose must not skip a bar whose label is
 * unchanged when a local function reference (`::action`) captures new state.
 */
class Hint(val key: String, val label: String, val onClick: (() -> Unit)? = null)

/** Display mode for [HintBar], mapped from each app's persisted settings. */
enum class FamilyHintBarStyle { DEFAULT, COMPACT, OFF }

/** Provided once at each app's root from its "Hint bar" setting. */
val LocalFamilyHintBarStyle = staticCompositionLocalOf { FamilyHintBarStyle.DEFAULT }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HintBar(hints: List<Hint>, modifier: Modifier = Modifier) {
    val style = LocalFamilyHintBarStyle.current
    if (style == FamilyHintBarStyle.OFF || hints.isEmpty()) {
        // The root pads Top + Horizontal only (the bar's background owns the
        // bottom inset), so keep content clear of the nav bar even when hidden
        // or when a screen has no non-obvious shortcuts to show.
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)),
        )
        return
    }
    val compact = style == FamilyHintBarStyle.COMPACT
    val textStyle = if (compact) {
        MaterialTheme.typography.labelSmall
    } else {
        MaterialTheme.typography.labelMedium
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("hint-bar")
            .background(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
            )
            // The background covers this padding too, so the dock's colour
            // reaches the bottom of the screen behind the navigation bar.
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
            .padding(
                horizontal = 14.dp,
                vertical = if (compact) 5.dp else 7.dp,
            ),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            // Below 240 dp total width (212 dp content width after 14 dp side
            // padding) stack one hint per row so nothing clips; a lone hint
            // also claims the full width as a generous tap target.
            if (maxWidth < 212.dp || hints.size <= 1) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(if (compact) 2.dp else 4.dp),
                ) {
                    hints.forEach { hint ->
                        HintChip(
                            hint = hint,
                            compact = compact,
                            textStyle = textStyle,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            } else {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(if (compact) 3.dp else 5.dp),
                ) {
                    hints.forEach { hint ->
                        HintChip(
                            hint = hint,
                            compact = compact,
                            textStyle = textStyle,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HintChip(
    hint: Hint,
    compact: Boolean,
    textStyle: TextStyle,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .testTag("hint-${hint.key}")
            // The hints are a passive legend (tappable, like the tabs) — they
            // must never take D-pad focus.
            .focusProperties { canFocus = false }
            .clickable(enabled = hint.onClick != null) { hint.onClick?.invoke() }
            .padding(vertical = if (compact) 1.dp else 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Keycap(
            label = hint.key,
            compact = compact,
            tonal = true,
        )
        Text(
            text = hint.label,
            style = textStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
