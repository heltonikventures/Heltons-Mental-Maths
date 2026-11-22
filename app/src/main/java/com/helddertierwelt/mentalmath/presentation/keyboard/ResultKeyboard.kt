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

enum class ResultButton {
    SHARE, DONATION, DONE
}

class ResultKeyboard {
    var button by mutableStateOf<ResultButton?>(null)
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
    Modifier.keyboardCursor(keyboard.button == ResultButton.DONATION)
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

    Modifier.keyboardInput(onTouch = { keyboard.button = null }) { key, _ ->
        val hasDonation = keyboard.donationAction != null

        when (key) {
            KeyboardKey.UP -> {
                when (keyboard.button) {
                    ResultButton.SHARE -> keyboard.button = ResultButton.DONE
                    ResultButton.DONATION -> keyboard.button = null
                    ResultButton.DONE -> {
                        if (hasDonation) {
                            keyboard.button = ResultButton.DONATION
                        } else {
                            keyboard.button = null
                        }
                    }
                    null -> {
                        if (scrollState.canScrollBackward) {
                            coroutineScope.launch { scrollState.animateScrollBy(-scrollStep) }
                        } else if (isShareAvailable) {
                            keyboard.button = ResultButton.SHARE
                        } else {
                            keyboard.button = ResultButton.DONE
                        }
                    }
                }
            }

            KeyboardKey.DOWN -> {
                when (keyboard.button) {
                    ResultButton.SHARE -> keyboard.button = null
                    ResultButton.DONATION -> keyboard.button = ResultButton.DONE
                    ResultButton.DONE -> {
                        if (isShareAvailable) {
                            keyboard.button = ResultButton.SHARE
                        } else {
                            keyboard.button = null
                        }
                    }
                    null -> {
                        if (scrollState.canScrollForward) {
                            coroutineScope.launch { scrollState.animateScrollBy(scrollStep) }
                        } else if (hasDonation) {
                            keyboard.button = ResultButton.DONATION
                        } else {
                            keyboard.button = ResultButton.DONE
                        }
                    }
                }
            }

            KeyboardKey.CONFIRM -> {
                when (keyboard.button) {
                    ResultButton.SHARE -> onShare()
                    ResultButton.DONATION -> keyboard.donationAction?.invoke()
                    ResultButton.DONE -> onDone()
                    null -> {}
                }
            }

            KeyboardKey.ENTER, KeyboardKey.BACK -> onDone()

            KeyboardKey.SCORE -> {
                if (isShareAvailable) {
                    onShare()
                }
            }

            else -> {}
        }
    }
}
