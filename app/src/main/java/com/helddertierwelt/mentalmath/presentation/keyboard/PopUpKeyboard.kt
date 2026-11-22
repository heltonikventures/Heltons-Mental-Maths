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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

enum class PopUpPosition {
    CONFIRM, CANCEL
}

class PopUpKeyboard {
    var position by mutableStateOf<PopUpPosition?>(null)
}

@Composable
fun rememberPopUpKeyboard(): PopUpKeyboard {
    return remember { PopUpKeyboard() }
}

fun Modifier.popUpKeyboardInput(
    keyboard: PopUpKeyboard,
    onConfirm: () -> Unit,
    onCancel: (() -> Unit)?,
    onDismissRequest: () -> Unit,
): Modifier = onNavigationKey(
    onTouch = { keyboard.position = null },
    isCursorVisible = { keyboard.position != null },
    showCursor = { keyboard.position = PopUpPosition.CONFIRM },
) { key ->
    val position = keyboard.position
    val positions = if (onCancel != null) {
        listOf(PopUpPosition.CONFIRM, PopUpPosition.CANCEL)
    } else {
        listOf(PopUpPosition.CONFIRM)
    }

    when (key) {
        NavigationKey.UP, NavigationKey.DOWN, NavigationKey.LEFT, NavigationKey.RIGHT -> {
            if (position != null) {
                keyboard.position = positions.moveCursor(position, 1)
            }
        }

        NavigationKey.CONFIRM -> {
            when (position) {
                PopUpPosition.CONFIRM -> onConfirm()
                PopUpPosition.CANCEL -> onCancel?.invoke()
                null -> {}
            }
        }

        NavigationKey.ENTER -> onConfirm()

        NavigationKey.BACK -> {
            if (onCancel != null) {
                onCancel()
            } else {
                onDismissRequest()
            }
        }

        NavigationKey.LEFT_TOP_BUTTON,
        NavigationKey.RIGHT_TOP_BUTTON,
        NavigationKey.ADDITION,
        NavigationKey.SUBTRACTION,
        NavigationKey.MULTIPLICATION,
        NavigationKey.DIVISION -> {}
    }
}
