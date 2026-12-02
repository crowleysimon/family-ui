package com.crowleysimon.family.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.crowleysimon.family.ui.input.isInitialPress

/**
 * Keypad-safe confirmation dialog for destructive actions:
 * - Swallows [Key.Call], [Key.Multiply] (`*`), and [Key.Pound] (`#`) so global
 *   shortcuts never fire behind the modal or accidentally confirm destruction.
 * - Dismisses on [Key.Back].
 * - Auto-focuses [cancelLabel] with a 3-frame retry for async dialog attachment
 *   and draws explicit 2 dp primary focus rings on both buttons.
 */
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    cancelLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    legend: (@Composable () -> Unit)? = null,
    onConfirmFocusedChange: ((Boolean) -> Unit)? = null,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.onPreviewKeyEvent { event ->
            if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
            when (event.key) {
                Key.Call -> isInitialPress(event.nativeKeyEvent.repeatCount)

                Key.Back -> {
                    if (isInitialPress(event.nativeKeyEvent.repeatCount)) onDismiss()
                    true
                }

                // Compose names hardware '*' Key.Multiply (shared KEYCODE_STAR).
                Key.Multiply, Key.Pound -> true

                else -> false
            }
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        title = { Text(title) },
        text = {
            if (legend == null) {
                Text(message)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(message)
                    legend()
                }
            }
        },
        confirmButton = {
            DialogButton(
                label = confirmLabel,
                onClick = onConfirm,
                modifier = Modifier.testTag("confirm-action"),
                destructive = true,
                onFocusedChange = onConfirmFocusedChange,
            )
        },
        dismissButton = {
            val cancelFocus = remember { FocusRequester() }
            DialogButton(
                label = cancelLabel,
                onClick = onDismiss,
                modifier = Modifier
                    .focusRequester(cancelFocus)
                    .testTag("confirm-cancel"),
            )
            // The dialog window can attach a frame or two after initial
            // composition; re-request briefly so Cancel owns focus first.
            LaunchedEffect(cancelFocus) {
                repeat(3) {
                    cancelFocus.requestFocus()
                    withFrameNanos { }
                }
            }
        },
    )
}

@Composable
private fun DialogButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    destructive: Boolean = false,
    onFocusedChange: ((Boolean) -> Unit)? = null,
) {
    var focused by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier.onFocusChanged { state ->
            focused = state.hasFocus
            onFocusedChange?.invoke(state.hasFocus)
        },
    ) {
        TextButton(
            onClick = onClick,
            modifier = modifier,
            colors = ButtonDefaults.textButtonColors(
                containerColor = if (focused) {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                } else {
                    Color.Transparent
                },
            ),
            border = BorderStroke(
                width = 2.dp,
                color = if (focused) MaterialTheme.colorScheme.primary else Color.Transparent,
            ),
        ) {
            Text(
                text = label,
                color = if (destructive) MaterialTheme.colorScheme.error else Color.Unspecified,
            )
        }
    }
}
