package com.crowleysimon.family.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier

/**
 * A hint descriptor is rebuilt with fresh callbacks whenever its screen changes.
 * Identity equality is deliberate: Compose must not skip a bar whose label is
 * unchanged when a local function reference (`::action`) captures new state.
 */
class Hint(val key: String, val label: String, val onClick: (() -> Unit)? = null)

/** Display mode for [SoftkeyBar] and [HintBar], mapped from each app's persisted settings. */
enum class FamilyHintBarStyle { DEFAULT, COMPACT, OFF }

/** Provided once at each app's root from its "Hint bar" setting. */
val LocalFamilyHintBarStyle = staticCompositionLocalOf { FamilyHintBarStyle.DEFAULT }

/**
 * Backwards-compatible adapter delegating up to 3 [Hint] items onto the flush
 * 1-row 3-zone [SoftkeyBar].
 */
@Composable
fun HintBar(hints: List<Hint>, modifier: Modifier = Modifier) {
    SoftkeyBar(
        left = hints.getOrNull(0)?.toSoftkey(),
        center = hints.getOrNull(1)?.toSoftkey(),
        right = hints.getOrNull(2)?.toSoftkey(),
        modifier = modifier,
    )
}

private fun Hint.toSoftkey(): Softkey = Softkey(key = key, label = label, onClick = onClick)
