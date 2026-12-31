package com.crowleysimon.family.ui.components

import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalHapticFeedback
import com.crowleysimon.family.ui.input.isInitialPress
import com.crowleysimon.family.ui.input.numberShortcut

/**
 * Legacy helper retained for source compatibility with v1 callers.
 */
@Suppress("DEPRECATION")
fun <T> listPositionAt(
    items: List<T>,
    index: Int,
    isSelectable: (T) -> Boolean,
): ListPosition {
    if (index !in items.indices || !isSelectable(items[index])) return ListPosition.Single
    val hasPrev = index > 0 && isSelectable(items[index - 1])
    val hasNext = index < items.lastIndex && isSelectable(items[index + 1])
    return when {
        !hasPrev && !hasNext -> ListPosition.Single
        !hasPrev -> ListPosition.First
        !hasNext -> ListPosition.Last
        else -> ListPosition.Middle
    }
}

/**
 * Computes a look-ahead scroll target index for [DpadList] so at least 1 row
 * of context remains visible above/below the focused item whenever moving
 * within the list. Returns `null` when no scroll is needed or inputs are
 * out of bounds.
 */
internal fun computeLookAheadScrollTarget(
    selectedIndex: Int,
    firstVisible: Int,
    lastVisible: Int,
    totalCount: Int,
    headerOffset: Int = 0,
): Int? {
    if (totalCount <= 1 || selectedIndex !in 0 until totalCount) return null
    if (firstVisible < 0 || lastVisible < firstVisible) return null
    val maxLazyIndex = (totalCount + headerOffset - 1).coerceAtLeast(0)
    val lazySelected = (selectedIndex + headerOffset).coerceIn(0, maxLazyIndex)

    if (selectedIndex == 0 && headerOffset > 0 && firstVisible > 0) {
        return 0
    }
    if (lazySelected > firstVisible && lazySelected < lastVisible) {
        return null
    }
    val visibleSpan = (lastVisible - firstVisible).coerceAtLeast(1)
    return if (lazySelected <= firstVisible) {
        if (selectedIndex == 0) 0 else (lazySelected - 1).coerceAtLeast(0)
    } else {
        val targetBottom = (lazySelected + 1).coerceAtMost(maxLazyIndex)
        (targetBottom - visibleSpan).coerceIn(0, maxLazyIndex)
    }
}

@Composable
fun <T> DpadList(
    items: List<T>,
    keyOf: (T) -> Any,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    onConfirm: (T) -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester = remember { FocusRequester() },
    autoFocus: Boolean = true,
    isSelectable: (T) -> Boolean = { true },
    wrapUp: Boolean = true,
    numberedItems: Int = 0,
    /**
     * The item index that digit 1 selects: lists with a leading unnumbered
     * action row (such as "New alarm") start their 1-9 shortcuts at index 1.
     */
    firstNumberedIndex: Int = 0,
    listState: LazyListState = rememberLazyListState(),
    /** Hides the focus ring when another overlay or header owns visual focus. */
    selectionVisible: Boolean = true,
    /**
     * Optional block rendered as the list's first item so tall hero content
     * scrolls with the rows on short screens without affecting item indices.
     */
    header: (@Composable () -> Unit)? = null,
    hapticsEnabled: Boolean = true,
    onVerticalMove: ((index: Int, down: Boolean) -> Boolean)? = null,
    onHorizontal: ((direction: Int) -> Boolean)? = null,
    row: @Composable (item: T, focused: Boolean) -> Unit,
) {
    var hasFocus by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(autoFocus) {
        if (autoFocus) focusRequester.requestFocus()
    }
    LaunchedEffect(selectedIndex, items.size) {
        if (items.isNotEmpty()) {
            val index = selectedIndex.coerceIn(0, items.lastIndex)
            val headerOffset = if (header != null) 1 else 0
            val lazySelected = index + headerOffset
            val layoutInfo = listState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo
            if (visibleItems.isEmpty()) {
                if (index > 0) {
                    listState.animateScrollToItem(lazySelected)
                }
            } else {
                val viewportStart = layoutInfo.viewportStartOffset
                val viewportEnd = layoutInfo.viewportEndOffset
                val fullyVisible = visibleItems.filter {
                    it.offset >= viewportStart && it.offset + it.size <= viewportEnd
                }
                val firstVisible = fullyVisible.firstOrNull()?.index ?: visibleItems.first().index
                val lastVisible = fullyVisible.lastOrNull()?.index ?: visibleItems.last().index
                val target = computeLookAheadScrollTarget(
                    selectedIndex = index,
                    firstVisible = firstVisible,
                    lastVisible = lastVisible,
                    totalCount = items.size,
                    headerOffset = headerOffset,
                )
                if (target != null) {
                    listState.animateScrollToItem(target)
                }
                // Variable-height safety check: ensure the selected item itself
                // is completely inside the viewport after look-ahead scrolling.
                val updatedInfo = listState.layoutInfo
                val selectedInfo = updatedInfo.visibleItemsInfo.firstOrNull { it.index == lazySelected }
                when {
                    selectedInfo == null -> listState.animateScrollToItem(lazySelected)
                    selectedInfo.offset + selectedInfo.size > updatedInfo.viewportEndOffset -> {
                        listState.scrollBy(
                            (selectedInfo.offset + selectedInfo.size - updatedInfo.viewportEndOffset).toFloat(),
                        )
                    }
                    selectedInfo.offset < updatedInfo.viewportStartOffset -> {
                        listState.scrollBy(
                            (selectedInfo.offset - updatedInfo.viewportStartOffset).toFloat(),
                        )
                    }
                }
            }
        }
    }
    LaunchedEffect(items) {
        if (items.isNotEmpty() && !isSelectable(items[selectedIndex.coerceIn(0, items.lastIndex)])) {
            val first = items.indexOfFirst(isSelectable)
            if (first >= 0 && first != selectedIndex) onSelectedIndexChange(first)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .focusRequester(focusRequester)
            .onFocusChanged { hasFocus = it.isFocused }
            .focusable()
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                // A text field nested inside a row must receive directional, OK,
                // and digit keys; list handling applies only while the list
                // container itself owns focus.
                if (!hasFocus) return@onPreviewKeyEvent false
                val number = event.key.numberShortcut()
                if (number != null) {
                    if (!isInitialPress(event.nativeKeyEvent.repeatCount)) {
                        return@onPreviewKeyEvent false
                    }
                    if (number > numberedItems) return@onPreviewKeyEvent false
                    val index = (firstNumberedIndex..items.lastIndex)
                        .filter { isSelectable(items[it]) }
                        .getOrNull(number - 1)
                    val item = index?.let { items[it] }
                    if (index != null && item != null) {
                        onSelectedIndexChange(index)
                        onConfirm(item)
                    }
                    return@onPreviewKeyEvent true
                }
                when (event.key) {
                    Key.DirectionUp -> {
                        if (onVerticalMove?.invoke(selectedIndex, false) == true) {
                            true
                        } else {
                            val start = (selectedIndex - 1).coerceAtMost(items.lastIndex)
                            val above = (start downTo 0).firstOrNull { isSelectable(items[it]) }
                            val target = above
                                ?: if (wrapUp) {
                                    (items.lastIndex downTo 0).firstOrNull { isSelectable(items[it]) }
                                } else {
                                    null
                                }
                            if (target != null) {
                                if (hapticsEnabled && target != selectedIndex) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                onSelectedIndexChange(target)
                                true
                            } else {
                                false
                            }
                        }
                    }

                    Key.DirectionDown -> {
                        if (onVerticalMove?.invoke(selectedIndex, true) == true) {
                            true
                        } else {
                            val start = (selectedIndex + 1).coerceAtLeast(0)
                            val below = (start..items.lastIndex).firstOrNull { isSelectable(items[it]) }
                            val target = below
                                ?: (0..items.lastIndex).firstOrNull { isSelectable(items[it]) }
                            if (target != null) {
                                if (hapticsEnabled && target != selectedIndex) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                onSelectedIndexChange(target)
                                true
                            } else {
                                false
                            }
                        }
                    }

                    Key.DirectionLeft -> onHorizontal?.invoke(-1) ?: false

                    Key.DirectionRight -> onHorizontal?.invoke(1) ?: false

                    Key.DirectionCenter, Key.Enter -> {
                        if (!isInitialPress(event.nativeKeyEvent.repeatCount)) {
                            return@onPreviewKeyEvent true
                        }
                        items.getOrNull(selectedIndex)?.takeIf(isSelectable)?.let(onConfirm)
                        true
                    }

                    else -> false
                }
            },
    ) {
        LazyColumn(state = listState) {
            if (header != null) {
                item(key = "dpad-list-header") { header() }
            }
            itemsIndexed(items, key = { _, item -> keyOf(item) }) { index, item ->
                @Suppress("DEPRECATION")
                val position = listPositionAt(items, index, isSelectable)
                Box(modifier = Modifier.animateItem()) {
                    @Suppress("DEPRECATION")
                    CompositionLocalProvider(LocalListPosition provides position) {
                        row(item, selectionVisible && index == selectedIndex && hasFocus)
                    }
                }
            }
        }
    }
}
