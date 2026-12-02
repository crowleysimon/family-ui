package com.crowleysimon.family.ui.input

import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString

/** Prefixes positions 0..8 with their 1-9 hardware shortcut digit. */
fun numberedLabel(position: Int, label: String): String =
    if (position in 0..8) "${position + 1} $label" else label

/** Returns the 1..9 hardware shortcut digit for positions 0..8, or null for row 10+. */
fun shortcutNumberFor(position: Int): Int? =
    if (position in 0..8) position + 1 else null

/**
 * Exposes `"<digit> <label>"` in semantics while keeping the visual [Text]
 * clean alongside a left-aligned [com.crowleysimon.family.ui.components.Keycap]
 * badge, without stripping [androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult].
 */
fun Modifier.numberedSemantics(position: Int, label: String): Modifier =
    if (position in 0..8) {
        this.semantics { text = AnnotatedString(numberedLabel(position, label)) }
    } else {
        this
    }
