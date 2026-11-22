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

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

enum class ResultPosition {
    SHARE, LIST, DONATION, DONE
}

class ResultKeyboard {
    var position by mutableStateOf(ResultPosition.LIST)
    var donationAction: (() -> Unit)? = null
}

@Composable
fun rememberResultKeyboard(): ResultKeyboard {
    return remember { ResultKeyboard() }
}

fun Modifier.donationEntry(keyboard: ResultKeyboard, onConfirm: () -> Unit): Modifier = composed {
    SideEffect {
        keyboard.donationAction = onConfirm
    }
    Modifier.keyboardCursor(keyboard.position == ResultPosition.DONATION)
}

fun Modifier.resultKeyboardInput(
    keyboard: ResultKeyboard,
    scrollState: ScrollState,
    isShareAvailable: Boolean,
    onDone: () -> Unit,
    onShare: () -> Unit,
): Modifier = composed {
    val coroutineScope = rememberCoroutineScope()
    val scrollStep = with(LocalDensity.current) { 96.dp.toPx() }

    Modifier.onNavigationKey(onTouch = { keyboard.position = ResultPosition.LIST }) { key ->
        val position = keyboard.position
        val positionsTopToBottom = mutableListOf<ResultPosition>()
        if (isShareAvailable) {
            positionsTopToBottom += ResultPosition.SHARE
        }
        positionsTopToBottom += ResultPosition.LIST
        if (keyboard.donationAction != null) {
            positionsTopToBottom += ResultPosition.DONATION
        }
        positionsTopToBottom += ResultPosition.DONE

        when (key) {
            NavigationKey.UP -> {
                if (position == ResultPosition.LIST && scrollState.canScrollBackward) {
                    coroutineScope.launch { scrollState.animateScrollBy(-scrollStep) }
                } else {
                    keyboard.position = positionsTopToBottom.moveCursor(position, -1)
                }
            }

            NavigationKey.DOWN -> {
                if (position == ResultPosition.LIST && scrollState.canScrollForward) {
                    coroutineScope.launch { scrollState.animateScrollBy(scrollStep) }
                } else {
                    keyboard.position = positionsTopToBottom.moveCursor(position, 1)
                }
            }

            NavigationKey.CONFIRM -> {
                when (position) {
                    ResultPosition.SHARE -> onShare()
                    ResultPosition.DONATION -> keyboard.donationAction?.invoke()
                    ResultPosition.DONE -> onDone()
                    ResultPosition.LIST -> {}
                }
            }

            NavigationKey.RIGHT_TOP_BUTTON -> {
                if (isShareAvailable) {
                    onShare()
                }
            }

            NavigationKey.ENTER, NavigationKey.BACK -> onDone()

            NavigationKey.LEFT,
            NavigationKey.RIGHT,
            NavigationKey.LEFT_TOP_BUTTON,
            NavigationKey.ADDITION,
            NavigationKey.SUBTRACTION,
            NavigationKey.MULTIPLICATION,
            NavigationKey.DIVISION -> {}
        }
    }
}
