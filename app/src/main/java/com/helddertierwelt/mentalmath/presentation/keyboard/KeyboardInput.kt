/*
Mental Math - Android app for practicing mental arithmetic
Copyright (C) 2025-2026 HeldDerTierwelt

This program is free software: you can redistribute it and/or modify
it under the terms of the GNU General Public License as published by
the Free Software Foundation, either version 3 of the License, or
(at your option) any later version.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
GNU General Public License for more details.

You should have received a copy of the GNU General Public License
along with this program.  If not, see https://www.gnu.org/licenses/gpl-3.0.md.
*/

package com.helddertierwelt.mentalmath.presentation.keyboard

import android.widget.Toast
import androidx.compose.foundation.focusable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.helddertierwelt.mentalmath.R

private var isKeyboardControlsToastShown = false

fun Modifier.onNavigationKey(
    onTouch: () -> Unit,
    isCursorVisible: () -> Boolean = { true },
    showCursor: () -> Unit = {},
    hasLongPress: (NavigationKey) -> Boolean = { false },
    onLongKey: (NavigationKey) -> Unit = {},
    onKey: (NavigationKey) -> Unit,
): Modifier = composed {
    val context = LocalContext.current
    val keyboardControlsToastText = stringResource(R.string.keyboard_controls_toast_text)
    var heldKey by remember { mutableStateOf<NavigationKey?>(null) }
    var heldPhysicalKey by remember { mutableStateOf<Key?>(null) }

    keyboardInput(onTouch) { event ->
        val key = event.toNavigationKey()
        val directionKeys = listOf(NavigationKey.UP, NavigationKey.DOWN, NavigationKey.LEFT, NavigationKey.RIGHT)
        val cursorKeys = directionKeys + NavigationKey.CONFIRM
        val isFirstPress = event.nativeKeyEvent.repeatCount == 0

        if (key != null && event.type == KeyEventType.KeyDown) {
            if (!isKeyboardControlsToastShown) {
                isKeyboardControlsToastShown = true
                Toast.makeText(context, keyboardControlsToastText, Toast.LENGTH_LONG).show()
            }

            if (key in cursorKeys && !isCursorVisible()) {
                if (isFirstPress) {
                    showCursor()
                }
            } else if (isFirstPress && hasLongPress(key)) {
                heldKey = key
                heldPhysicalKey = event.key
            } else if (!isFirstPress && heldKey == key) {
                heldKey = null
                heldPhysicalKey = null
                onLongKey(key)
            } else if (isFirstPress || key in directionKeys) {
                onKey(key)
            }
        }

        val releasedKey = heldKey
        if (event.type == KeyEventType.KeyUp && releasedKey != null && event.key == heldPhysicalKey) {
            heldKey = null
            heldPhysicalKey = null
            onKey(releasedKey)
        }

        val preventsSystemFocusNavigation = event.key == Key.Tab
        key != null || preventsSystemFocusNavigation
    }
}

fun Modifier.onGameKey(onKey: (GameKey) -> Unit): Modifier = keyboardInput(onTouch = {}) { event ->
    val key = event.toGameKey()
    val isFirstPress = event.nativeKeyEvent.repeatCount == 0

    if (key != null && event.type == KeyEventType.KeyDown) {
        if (isFirstPress || key == GameKey.Delete) {
            onKey(key)
        }
    }
    key != null
}

private fun Modifier.keyboardInput(
    onTouch: () -> Unit,
    onKeyEvent: (KeyEvent) -> Boolean,
): Modifier = composed {
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Modifier
        .pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    if (event.type == PointerEventType.Press) {
                        isKeyboardControlsToastShown = false
                        onTouch()
                    }
                }
            }
        }
        .focusRequester(focusRequester)
        .focusable()
        .onPreviewKeyEvent(onKeyEvent)
}
