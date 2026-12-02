package com.crowleysimon.family.ui.input

import androidx.compose.ui.input.key.Key

/**
 * Whether a key event is the initial press or an auto-repeat.
 *
 * ACTION keys (OK, Enter, Call, 1-9 number shortcuts) act only on the initial
 * press; NAVIGATION keys (Up/Down/Left/Right) act on every event so holding a
 * direction scrolls continuously.
 */
fun isInitialPress(repeatCount: Int): Boolean = repeatCount == 0

/**
 * True for keys that perform an action rather than move focus.
 */
fun isActionKey(key: Key): Boolean = when (key) {
    Key.DirectionCenter, Key.Enter, Key.Call -> true
    else -> key.numberShortcut() != null
}

/**
 * The digit 1-9 this key represents, or null.
 *
 * Named constants rather than `keyCode` arithmetic: constructing Compose [Key]
 * values from runtime ints in test sources can trip Lint FIR analysis, and a
 * `when` over the named constants is immediately auditable.
 */
fun Key.numberShortcut(): Int? = when (this) {
    Key.One -> 1
    Key.Two -> 2
    Key.Three -> 3
    Key.Four -> 4
    Key.Five -> 5
    Key.Six -> 6
    Key.Seven -> 7
    Key.Eight -> 8
    Key.Nine -> 9
    else -> null
}

/**
 * The literal digit `'0'`–`'9'` this key represents, or null. Used by focused
 * text fields so hardware keypad digits type numeric characters instead of
 * being remapped by a T9 IME.
 */
fun Key.literalDigit(): Char? = when (this) {
    Key.Zero -> '0'
    Key.One -> '1'
    Key.Two -> '2'
    Key.Three -> '3'
    Key.Four -> '4'
    Key.Five -> '5'
    Key.Six -> '6'
    Key.Seven -> '7'
    Key.Eight -> '8'
    Key.Nine -> '9'
    else -> null
}
