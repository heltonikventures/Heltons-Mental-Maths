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

import androidx.compose.foundation.focusable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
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

enum class KeyboardKey {
    UP, DOWN, LEFT, RIGHT, CONFIRM, ENTER, BACK, MENU, SCORE,
    ADDITION, SUBTRACTION, MULTIPLICATION, DIVISION, DIGIT, DELETE
}

fun Modifier.keyboardInput(
    isGame: Boolean = false,
    onTouch: () -> Unit = {},
    onKey: (KeyboardKey, KeyEvent) -> Unit,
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
                        onTouch()
                    }
                }
            }
        }
        .focusRequester(focusRequester)
        .focusable()
        .onPreviewKeyEvent { event ->
            val keyboardKey = if (isGame) event.toGameKey() else event.toNavigationKey()
            val repeatableKeys = if (isGame) {
                listOf(KeyboardKey.DELETE)
            } else {
                listOf(KeyboardKey.UP, KeyboardKey.DOWN, KeyboardKey.LEFT, KeyboardKey.RIGHT)
            }
            val isRepeat = event.nativeKeyEvent.repeatCount > 0
            if (keyboardKey != null && event.type == KeyEventType.KeyDown && (!isRepeat || keyboardKey in repeatableKeys)) {
                onKey(keyboardKey, event)
            }
            keyboardKey != null || event.key == Key.Tab
        }
}

fun <T> List<T>.moveCursor(current: T?, step: Int): T {
    val index = indexOf(current)
    if (index == -1) {
        return first()
    }
    return this[(index + step + size) % size]
}

fun KeyEvent.digit(): Int? {
    return when (key) {
        Key.Zero, Key.NumPad0 -> 0
        Key.One, Key.NumPad1 -> 1
        Key.Two, Key.NumPad2 -> 2
        Key.Three, Key.NumPad3 -> 3
        Key.Four, Key.NumPad4 -> 4
        Key.Five, Key.NumPad5 -> 5
        Key.Six, Key.NumPad6 -> 6
        Key.Seven, Key.NumPad7 -> 7
        Key.Eight, Key.NumPad8 -> 8
        Key.Nine, Key.NumPad9 -> 9
        else -> null
    }
}

private fun KeyEvent.toOperationKey(): KeyboardKey? {
    val character = nativeKeyEvent.unicodeChar.toChar()
    return when {
        character == '+' || key == Key.NumPadAdd -> KeyboardKey.ADDITION
        character == '-' || key == Key.NumPadSubtract -> KeyboardKey.SUBTRACTION
        character == '*' || key == Key.NumPadMultiply -> KeyboardKey.MULTIPLICATION
        character == '/' || key == Key.NumPadDivide -> KeyboardKey.DIVISION
        else -> null
    }
}

private fun KeyEvent.toNavigationKey(): KeyboardKey? {
    return toOperationKey() ?: when (key) {
        Key.NumPad8, Key.Eight, Key.W -> KeyboardKey.UP
        Key.NumPad2, Key.Two, Key.S -> KeyboardKey.DOWN
        Key.NumPad4, Key.Four, Key.A -> KeyboardKey.LEFT
        Key.NumPad6, Key.Six, Key.D -> KeyboardKey.RIGHT
        Key.NumPad5, Key.Five, Key.Spacebar -> KeyboardKey.CONFIRM
        Key.NumPad7, Key.Seven, Key.Q -> KeyboardKey.MENU
        Key.NumPad9, Key.Nine, Key.E -> KeyboardKey.SCORE
        Key.Enter, Key.NumPadEnter -> KeyboardKey.ENTER
        Key.Escape -> KeyboardKey.BACK
        else -> null
    }
}

private fun KeyEvent.toGameKey(): KeyboardKey? {
    val operationKey = toOperationKey()
    if (operationKey == KeyboardKey.SUBTRACTION) {
        return KeyboardKey.DELETE
    }
    if (operationKey != null) {
        return operationKey
    }
    if (digit() != null) {
        return KeyboardKey.DIGIT
    }
    return when (key) {
        Key.Backspace, Key.Delete -> KeyboardKey.DELETE
        Key.Spacebar -> KeyboardKey.DIVISION
        Key.Tab -> KeyboardKey.MULTIPLICATION
        Key.Enter, Key.NumPadEnter -> KeyboardKey.ENTER
        Key.Escape -> KeyboardKey.BACK
        else -> null
    }
}
