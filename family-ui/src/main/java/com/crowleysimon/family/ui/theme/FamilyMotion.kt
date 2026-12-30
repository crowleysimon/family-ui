package com.crowleysimon.family.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.tween

/**
 * Calibrated non-bouncy hardware motion constants for `family-ui` v2.
 */
object FamilyMotion {
    const val FastMs = 120
    val EaseOut: Easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

    fun <T> fastSpec(): TweenSpec<T> = tween(
        durationMillis = FastMs,
        easing = EaseOut,
    )
}
