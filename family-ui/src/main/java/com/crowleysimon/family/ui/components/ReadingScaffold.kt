package com.crowleysimon.family.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.crowleysimon.family.ui.theme.FamilyTheme
import kotlinx.coroutines.launch

/**
 * Shared long-form reading container for Browser Reader, RSS Article, Email
 * Thread, and Notes. Smoothly scrolls ~⅓ viewport per `↑`/`↓` press (including
 * key repeats) and overlays a quiet `2.dp` [ScrollRail] on the trailing edge
 * whenever content exceeds the viewport.
 */
@Composable
fun ReadingScaffold(
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
    focusRequester: FocusRequester = remember { FocusRequester() },
    autoFocus: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scope = rememberCoroutineScope()
    var viewportHeightPx by remember { mutableIntStateOf(0) }

    LaunchedEffect(autoFocus) {
        if (autoFocus) focusRequester.requestFocus()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { viewportHeightPx = it.height }
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                val step = (viewportHeightPx / 3).coerceAtLeast(64)
                when (event.key) {
                    Key.DirectionDown -> {
                        val target = (scrollState.value + step).coerceAtMost(scrollState.maxValue)
                        scope.launch { scrollState.scrollTo(target) }
                        true
                    }

                    Key.DirectionUp -> {
                        val target = (scrollState.value - step).coerceAtLeast(0)
                        scope.launch { scrollState.scrollTo(target) }
                        true
                    }

                    else -> false
                }
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            content = content,
        )
        if (scrollState.maxValue > 0) {
            ScrollRail(
                scrollState = scrollState,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .padding(end = 2.dp, top = 8.dp, bottom = 8.dp),
            )
        }
    }
}

/**
 * Quiet `2.dp` vertical scroll-position indicator rail pinned along the
 * trailing edge of [ReadingScaffold].
 */
@Composable
fun ScrollRail(
    scrollState: ScrollState,
    modifier: Modifier = Modifier,
) {
    val colors = FamilyTheme.colors
    Canvas(
        modifier = modifier
            .width(2.dp)
            .testTag("scroll-rail"),
    ) {
        val radius = CornerRadius(size.width / 2f, size.width / 2f)
        drawRoundRect(
            color = colors.divider,
            topLeft = Offset.Zero,
            size = size,
            cornerRadius = radius,
        )
        val maxScroll = scrollState.maxValue
        if (maxScroll > 0 && size.height > 0f) {
            val totalContent = maxScroll + size.height
            val thumbFraction = (size.height / totalContent).coerceIn(0.15f, 1f)
            val thumbHeight = size.height * thumbFraction
            val progress = (scrollState.value.toFloat() / maxScroll.toFloat()).coerceIn(0f, 1f)
            val thumbTop = (size.height - thumbHeight) * progress
            drawRoundRect(
                color = colors.accent,
                topLeft = Offset(0f, thumbTop),
                size = Size(size.width, thumbHeight),
                cornerRadius = radius,
            )
        }
    }
}
