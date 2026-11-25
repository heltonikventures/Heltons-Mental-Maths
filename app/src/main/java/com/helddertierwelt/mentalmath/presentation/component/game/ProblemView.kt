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

package com.helddertierwelt.mentalmath.presentation.component.game

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.helddertierwelt.mentalmath.domain.game.GameState

@Composable
fun ProblemView(
    gameState: GameState,
    hideOperand1: Boolean,
    hideOperand2: Boolean,
    toastEvent: ToastEvent?,
    onInputClick: () -> Unit,
    onProblemClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(modifier = modifier) {
            Box(
                modifier = Modifier.matchParentSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                QuickToastHost(
                    event = toastEvent,
                    durationMs = 1000
                )
            }
            Box(
                modifier = Modifier.matchParentSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    ProblemDisplay(
                        operand1 = gameState.operand1,
                        operand2 = gameState.operand2,
                        operator = gameState.operator.symbol,
                        hideOperand1 = hideOperand1,
                        hideOperand2 = hideOperand2,
                        formMode = gameState.formMode,
                        onClick = onProblemClick
                    )
                    ProblemInput(
                        input = gameState.input,
                        solution = if (gameState.isShowingSolution) gameState.solvedProblems.lastOrNull()?.correctResult else null,
                        problemStatus = gameState.problemStatus,
                        inputDirectionMode = gameState.inputDirectionMode,
                        onClick = onInputClick
                    )
                }
            }
        }
    }
}
