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
import com.helddertierwelt.mentalmath.domain.feedback.FeedbackType
import com.helddertierwelt.mentalmath.domain.game.GameLimits
import com.helddertierwelt.mentalmath.domain.game.Operation
import com.helddertierwelt.mentalmath.domain.settings.enums.GameMode
import com.helddertierwelt.mentalmath.presentation.viewmodel.SettingsViewModel

enum class SettingsPosition {
    MENU_BUTTON, SCORE_BUTTON, MODE, ADDITION, SUBTRACTION, MULTIPLICATION, DIVISION, START
}

class SettingsKeyboard {
    var position by mutableStateOf<SettingsPosition?>(null)
    var menuEntry by mutableStateOf<MenuEntry?>(null)
    var scoreIndex by mutableStateOf<Int?>(null)
    val menuActions = mutableMapOf<MenuEntry, () -> Unit>()
    val scoreActions = mutableMapOf<Int, () -> Unit>()

    fun hideCursor() {
        position = null
        menuEntry = null
        scoreIndex = null
    }
}

@Composable
fun rememberSettingsKeyboard(): SettingsKeyboard {
    return remember { SettingsKeyboard() }
}

fun Modifier.settingsKeyboardInput(
    keyboard: SettingsKeyboard,
    settingsViewModel: SettingsViewModel,
    onStartGame: () -> Unit,
    onScoreUnavailable: () -> Unit,
): Modifier = onNavigationKey(
    onTouch = { keyboard.hideCursor() },
    isCursorVisible = {
        if (settingsViewModel.isMenuOpen.value) {
            keyboard.menuEntry != null || keyboard.position != null
        } else if (settingsViewModel.isScoreOpen.value) {
            keyboard.scoreIndex != null || keyboard.position != null
        } else {
            keyboard.position != null
        }
    },
    showCursor = {
        if (settingsViewModel.isMenuOpen.value) {
            keyboard.menuEntry = MenuEntry.LOGO
        } else if (settingsViewModel.isScoreOpen.value) {
            keyboard.scoreIndex = settingsViewModel.bestGameScores.value.indices.firstOrNull()
        } else {
            keyboard.position = SettingsPosition.MODE
        }
    },
) { key ->
    if (settingsViewModel.isMenuOpen.value) {
        onMenuKey(key, keyboard, settingsViewModel, onScoreUnavailable)
    } else if (settingsViewModel.isScoreOpen.value) {
        onScoreKey(key, keyboard, settingsViewModel)
    } else {
        onSettingsKey(key, keyboard, settingsViewModel, onStartGame, onScoreUnavailable)
    }
}

private fun onSettingsKey(
    key: NavigationKey,
    keyboard: SettingsKeyboard,
    settingsViewModel: SettingsViewModel,
    onStartGame: () -> Unit,
    onScoreUnavailable: () -> Unit,
) {
    val settingsState = settingsViewModel.settingsState.value
    val position = keyboard.position

    when (key) {
        NavigationKey.UP, NavigationKey.DOWN -> {
            val positionsTopToBottom = listOf(
                SettingsPosition.MENU_BUTTON,
                SettingsPosition.MODE,
                SettingsPosition.ADDITION,
                SettingsPosition.SUBTRACTION,
                SettingsPosition.MULTIPLICATION,
                SettingsPosition.DIVISION,
                SettingsPosition.START
            )
            val positionInList = if (position == SettingsPosition.SCORE_BUTTON) SettingsPosition.MENU_BUTTON else position
            val step = if (key == NavigationKey.UP) -1 else 1
            if (positionInList != null) {
                keyboard.position = positionsTopToBottom.moveCursor(positionInList, step)
            }
        }

        NavigationKey.LEFT, NavigationKey.RIGHT -> {
            val isLeft = key == NavigationKey.LEFT
            when (position) {
                SettingsPosition.MENU_BUTTON -> keyboard.position = SettingsPosition.SCORE_BUTTON
                SettingsPosition.SCORE_BUTTON -> keyboard.position = SettingsPosition.MENU_BUTTON
                SettingsPosition.MODE -> {
                    val limits = GameLimits.MODE_LIMIT_RANGE.toList()
                    val step = if (isLeft) -1 else 1
                    settingsViewModel.updateLimit(limits.moveCursor(settingsState.limit, step))
                    settingsViewModel.checkForGamesWithScore()
                }
                SettingsPosition.ADDITION -> moveRangeHandle(Operation.ADDITION, isLeft, settingsViewModel)
                SettingsPosition.SUBTRACTION -> moveRangeHandle(Operation.SUBTRACTION, isLeft, settingsViewModel)
                SettingsPosition.MULTIPLICATION -> moveRangeHandle(Operation.MULTIPLICATION, isLeft, settingsViewModel)
                SettingsPosition.DIVISION -> moveRangeHandle(Operation.DIVISION, isLeft, settingsViewModel)
                SettingsPosition.START, null -> {}
            }
        }

        NavigationKey.CONFIRM -> {
            when (position) {
                SettingsPosition.MENU_BUTTON -> toggleMenu(keyboard, settingsViewModel)
                SettingsPosition.SCORE_BUTTON -> toggleScore(keyboard, settingsViewModel, onScoreUnavailable)
                SettingsPosition.MODE -> {
                    settingsViewModel.setGameMode(settingsState.gameMode.next())
                    settingsViewModel.checkForGamesWithScore()
                }
                SettingsPosition.ADDITION -> toggleOperation(Operation.ADDITION, settingsViewModel)
                SettingsPosition.SUBTRACTION -> toggleOperation(Operation.SUBTRACTION, settingsViewModel)
                SettingsPosition.MULTIPLICATION -> toggleOperation(Operation.MULTIPLICATION, settingsViewModel)
                SettingsPosition.DIVISION -> toggleOperation(Operation.DIVISION, settingsViewModel)
                SettingsPosition.START -> startGame(settingsViewModel, onStartGame)
                null -> {}
            }
        }

        NavigationKey.ADDITION -> toggleOperation(Operation.ADDITION, settingsViewModel)
        NavigationKey.SUBTRACTION -> toggleOperation(Operation.SUBTRACTION, settingsViewModel)
        NavigationKey.MULTIPLICATION -> toggleOperation(Operation.MULTIPLICATION, settingsViewModel)
        NavigationKey.DIVISION -> toggleOperation(Operation.DIVISION, settingsViewModel)
        NavigationKey.ENTER -> startGame(settingsViewModel, onStartGame)
        NavigationKey.LEFT_TOP_BUTTON -> toggleMenu(keyboard, settingsViewModel)
        NavigationKey.RIGHT_TOP_BUTTON -> toggleScore(keyboard, settingsViewModel, onScoreUnavailable)
        NavigationKey.BACK -> {}
    }
}

fun toggleMenu(keyboard: SettingsKeyboard, settingsViewModel: SettingsViewModel) {
    settingsViewModel.playFeedback(FeedbackType.TAP)
    settingsViewModel.toggleMenuOpen()
    keyboard.hideCursor()
}

fun toggleScore(
    keyboard: SettingsKeyboard,
    settingsViewModel: SettingsViewModel,
    onScoreUnavailable: () -> Unit = {},
) {
    val isScoreOpen = settingsViewModel.isScoreOpen.value
    val isTraining = settingsViewModel.settingsState.value.gameMode == GameMode.TRAINING
    val hasScores = !isTraining && settingsViewModel.hasGamesWithScore.value

    if (isScoreOpen || hasScores) {
        settingsViewModel.playFeedback(FeedbackType.TAP)
        if (!isScoreOpen) {
            settingsViewModel.loadBestGameScores()
        }
        settingsViewModel.toggleScoreOpen()
        keyboard.hideCursor()
    } else {
        onScoreUnavailable()
    }
}

private fun startGame(settingsViewModel: SettingsViewModel, onStartGame: () -> Unit) {
    if (settingsViewModel.isAnyOperationEnabled() && !settingsViewModel.isStartButtonClicked.value) {
        onStartGame()
    }
}

private fun toggleOperation(operation: Operation, settingsViewModel: SettingsViewModel) {
    when (operation) {
        Operation.ADDITION -> settingsViewModel.toggleAddition()
        Operation.SUBTRACTION -> settingsViewModel.toggleSubtraction()
        Operation.MULTIPLICATION -> settingsViewModel.toggleMultiplication()
        Operation.DIVISION -> settingsViewModel.toggleDivide()
    }
    settingsViewModel.checkForGamesWithScore()
}

private fun moveRangeHandle(operation: Operation, isLeftHandle: Boolean, settingsViewModel: SettingsViewModel) {
    val settingsState = settingsViewModel.settingsState.value
    when (operation) {
        Operation.ADDITION -> if (settingsState.isAdditionEnabled) {
            settingsViewModel.updatePlusRange(moveHandleOutward(settingsState.additionRange, isLeftHandle))
        }
        Operation.SUBTRACTION -> if (settingsState.isSubtractionEnabled) {
            settingsViewModel.updateMinusRange(moveHandleOutward(settingsState.subtractionRange, isLeftHandle))
        }
        Operation.MULTIPLICATION -> if (settingsState.isMultiplicationEnabled) {
            settingsViewModel.updateMultiplyRange(moveHandleOutward(settingsState.multiplicationRange, isLeftHandle))
        }
        Operation.DIVISION -> if (settingsState.isDivisionEnabled) {
            settingsViewModel.updateDivideRange(moveHandleOutward(settingsState.divisionRange, isLeftHandle))
        }
    }
    settingsViewModel.checkForGamesWithScore()
}

private fun moveHandleOutward(range: IntRange, isLeftHandle: Boolean): IntRange {
    val lowest = 1
    val highest = 9
    return if (isLeftHandle) {
        if (range.first == lowest) range.last..range.last else (range.first - 1)..range.last
    } else {
        if (range.last == highest) range.first..range.first else range.first..(range.last + 1)
    }
}
