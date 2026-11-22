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

import androidx.compose.ui.Modifier
import com.helddertierwelt.mentalmath.domain.feedback.FeedbackType
import com.helddertierwelt.mentalmath.domain.game.MemoryPhase
import com.helddertierwelt.mentalmath.domain.settings.enums.InputDirectionMode
import com.helddertierwelt.mentalmath.presentation.viewmodel.GameViewModel

fun Modifier.gameKeyboardInput(
    gameViewModel: GameViewModel,
    onToggleInputDirection: () -> Unit,
    onToggleFormMode: () -> Unit,
    onClose: () -> Unit,
): Modifier = keyboardInput(isGame = true) { key, event ->
    val gameState = gameViewModel.gameState.value
    val isInputLocked = gameState.isShowingSolution || gameState.memoryPhase == MemoryPhase.FIRST_OPERAND

    when (key) {
        KeyboardKey.DIGIT -> {
            val digit = event.digit()
            if (digit != null && !isInputLocked) {
                gameViewModel.playFeedback(FeedbackType.NUMPAD)
                when (gameState.inputDirectionMode) {
                    InputDirectionMode.LEFT_TO_RIGHT -> gameViewModel.addLastDigit(digit)
                    InputDirectionMode.RIGHT_TO_LEFT -> gameViewModel.addFirstDigit(digit)
                }
            }
        }

        KeyboardKey.DELETE -> {
            if (!isInputLocked) {
                gameViewModel.playFeedback(FeedbackType.BACKSPACE)
                when (gameState.inputDirectionMode) {
                    InputDirectionMode.LEFT_TO_RIGHT -> gameViewModel.removeLastDigit()
                    InputDirectionMode.RIGHT_TO_LEFT -> gameViewModel.removeFirstDigit()
                }
            }
        }

        KeyboardKey.ENTER -> {
            if (!gameViewModel.disableEnterButton.value) {
                gameViewModel.onEnter()
            }
        }

        KeyboardKey.DIVISION -> onToggleInputDirection()
        KeyboardKey.MULTIPLICATION -> onToggleFormMode()
        KeyboardKey.BACK -> onClose()
        else -> {}
    }
}
