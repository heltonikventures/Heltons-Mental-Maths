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

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import com.helddertierwelt.mentalmath.domain.feedback.FeedbackType
import com.helddertierwelt.mentalmath.domain.game.GameLimits
import com.helddertierwelt.mentalmath.domain.settings.SettingsGroup
import com.helddertierwelt.mentalmath.domain.settings.enums.GameMode
import com.helddertierwelt.mentalmath.presentation.viewmodel.SettingsViewModel

enum class SettingsRow {
    MENU, SCORE, MODE, ADDITION, SUBTRACTION, MULTIPLICATION, DIVISION, START
}

enum class MenuEntry {
    LOGO, SHARE_GAME, RANDOM_GAME, HISTORY,
    GAME_SETTINGS, FORM, INPUT_DIRECTION, INPUT_MODE,
    APP_SETTINGS, THEME, SOUND, VIBRATION, NOTIFICATION, LANGUAGE,
    SUPPORT, FEEDBACK, RECOMMEND, DONATE,
    ABOUT, RESET
}

class SettingsKeyboard {
    var row by mutableStateOf<SettingsRow?>(null)
    var menuEntry by mutableStateOf<MenuEntry?>(null)
    var scoreIndex by mutableStateOf<Int?>(null)
    val menuActions = mutableMapOf<MenuEntry, () -> Unit>()
    val scoreActions = mutableMapOf<Int, () -> Unit>()
    var isHoldBlocked = false

    fun hideCursor() {
        row = null
        menuEntry = null
        scoreIndex = null
    }
}

@Composable
fun rememberSettingsKeyboard(): SettingsKeyboard {
    return remember { SettingsKeyboard() }
}

fun Modifier.menuEntry(keyboard: SettingsKeyboard, entry: MenuEntry, onConfirm: () -> Unit): Modifier = composed {
    SideEffect {
        keyboard.menuActions[entry] = onConfirm
    }
    Modifier.keyboardCursor(keyboard.menuEntry == entry)
}

fun Modifier.scoreEntry(keyboard: SettingsKeyboard, index: Int, onConfirm: () -> Unit): Modifier = composed {
    SideEffect {
        keyboard.scoreActions[index] = onConfirm
    }
    Modifier.keyboardCursor(keyboard.scoreIndex == index)
}

fun Modifier.settingsKeyboardInput(
    keyboard: SettingsKeyboard,
    settingsViewModel: SettingsViewModel,
    onStartGame: () -> Unit,
): Modifier = keyboardInput(onTouch = { keyboard.hideCursor() }) { key, event ->
    val settingsState = settingsViewModel.settingsState.value
    val isScoreAvailable = settingsState.gameMode != GameMode.TRAINING && settingsViewModel.hasGamesWithScore.value
    val isRepeat = event.nativeKeyEvent.repeatCount > 0

    if (!isRepeat) {
        keyboard.isHoldBlocked = false
    }

    if (!keyboard.isHoldBlocked) {
        if (settingsViewModel.isMenuOpen.value) {
            onMenuKey(key, keyboard, settingsViewModel, isScoreAvailable)
        } else if (settingsViewModel.isScoreOpen.value) {
            onScoreKey(key, keyboard, settingsViewModel)
        } else {
            onSettingsKey(key, keyboard, settingsViewModel, isScoreAvailable, onStartGame)
        }
    }
}

private fun onSettingsKey(
    key: KeyboardKey,
    keyboard: SettingsKeyboard,
    settingsViewModel: SettingsViewModel,
    isScoreAvailable: Boolean,
    onStartGame: () -> Unit,
) {
    val settingsState = settingsViewModel.settingsState.value
    val row = keyboard.row
    val verticalRows = listOf(
        SettingsRow.MENU,
        SettingsRow.MODE,
        SettingsRow.ADDITION,
        SettingsRow.SUBTRACTION,
        SettingsRow.MULTIPLICATION,
        SettingsRow.DIVISION,
        SettingsRow.START
    )
    val verticalRow = if (row == SettingsRow.SCORE) SettingsRow.MENU else row
    val isNavigationKey = key in listOf(KeyboardKey.UP, KeyboardKey.DOWN, KeyboardKey.LEFT, KeyboardKey.RIGHT, KeyboardKey.CONFIRM)

    if (isNavigationKey && row == null) {
        keyboard.row = SettingsRow.MODE
        return
    }

    when (key) {
        KeyboardKey.UP -> keyboard.row = verticalRows.moveCursor(verticalRow, -1)
        KeyboardKey.DOWN -> keyboard.row = verticalRows.moveCursor(verticalRow, 1)

        KeyboardKey.CONFIRM -> {
            when (row) {
                SettingsRow.MENU -> toggleMenu(keyboard, settingsViewModel)
                SettingsRow.SCORE -> toggleScore(keyboard, settingsViewModel, isScoreAvailable)
                SettingsRow.MODE -> settingsViewModel.setGameMode(settingsState.gameMode.next())
                SettingsRow.ADDITION -> settingsViewModel.toggleAddition()
                SettingsRow.SUBTRACTION -> settingsViewModel.toggleSubtraction()
                SettingsRow.MULTIPLICATION -> settingsViewModel.toggleMultiplication()
                SettingsRow.DIVISION -> settingsViewModel.toggleDivide()
                SettingsRow.START -> startGame(settingsViewModel, onStartGame)
                null -> {}
            }
            settingsViewModel.checkForGamesWithScore()
        }

        KeyboardKey.LEFT -> {
            when (row) {
                SettingsRow.MENU -> keyboard.row = SettingsRow.SCORE
                SettingsRow.SCORE -> keyboard.row = SettingsRow.MENU
                SettingsRow.MODE -> {
                    val limitRange = GameLimits.MODE_LIMIT_RANGE
                    if (settingsState.limit == limitRange.first) {
                        settingsViewModel.updateLimit(limitRange.last)
                    } else {
                        settingsViewModel.updateLimit(settingsState.limit - 1)
                    }
                }
                SettingsRow.ADDITION -> if (settingsState.isAdditionEnabled) {
                    settingsViewModel.updatePlusRange(lowerStart(settingsState.additionRange))
                }
                SettingsRow.SUBTRACTION -> if (settingsState.isSubtractionEnabled) {
                    settingsViewModel.updateMinusRange(lowerStart(settingsState.subtractionRange))
                }
                SettingsRow.MULTIPLICATION -> if (settingsState.isMultiplicationEnabled) {
                    settingsViewModel.updateMultiplyRange(lowerStart(settingsState.multiplicationRange))
                }
                SettingsRow.DIVISION -> if (settingsState.isDivisionEnabled) {
                    settingsViewModel.updateDivideRange(lowerStart(settingsState.divisionRange))
                }
                SettingsRow.START, null -> {}
            }
            settingsViewModel.checkForGamesWithScore()
        }

        KeyboardKey.RIGHT -> {
            when (row) {
                SettingsRow.MENU -> keyboard.row = SettingsRow.SCORE
                SettingsRow.SCORE -> keyboard.row = SettingsRow.MENU
                SettingsRow.MODE -> {
                    val limitRange = GameLimits.MODE_LIMIT_RANGE
                    if (settingsState.limit == limitRange.last) {
                        settingsViewModel.updateLimit(limitRange.first)
                    } else {
                        settingsViewModel.updateLimit(settingsState.limit + 1)
                    }
                }
                SettingsRow.ADDITION -> if (settingsState.isAdditionEnabled) {
                    settingsViewModel.updatePlusRange(raiseEnd(settingsState.additionRange))
                }
                SettingsRow.SUBTRACTION -> if (settingsState.isSubtractionEnabled) {
                    settingsViewModel.updateMinusRange(raiseEnd(settingsState.subtractionRange))
                }
                SettingsRow.MULTIPLICATION -> if (settingsState.isMultiplicationEnabled) {
                    settingsViewModel.updateMultiplyRange(raiseEnd(settingsState.multiplicationRange))
                }
                SettingsRow.DIVISION -> if (settingsState.isDivisionEnabled) {
                    settingsViewModel.updateDivideRange(raiseEnd(settingsState.divisionRange))
                }
                SettingsRow.START, null -> {}
            }
            settingsViewModel.checkForGamesWithScore()
        }

        KeyboardKey.ADDITION -> {
            settingsViewModel.toggleAddition()
            settingsViewModel.checkForGamesWithScore()
        }

        KeyboardKey.SUBTRACTION -> {
            settingsViewModel.toggleSubtraction()
            settingsViewModel.checkForGamesWithScore()
        }

        KeyboardKey.MULTIPLICATION -> {
            settingsViewModel.toggleMultiplication()
            settingsViewModel.checkForGamesWithScore()
        }

        KeyboardKey.DIVISION -> {
            settingsViewModel.toggleDivide()
            settingsViewModel.checkForGamesWithScore()
        }

        KeyboardKey.ENTER -> startGame(settingsViewModel, onStartGame)
        KeyboardKey.MENU -> toggleMenu(keyboard, settingsViewModel)
        KeyboardKey.SCORE -> toggleScore(keyboard, settingsViewModel, isScoreAvailable)
        else -> {}
    }
}

private fun startGame(settingsViewModel: SettingsViewModel, onStartGame: () -> Unit) {
    if (settingsViewModel.isAnyOperationEnabled() && !settingsViewModel.isStartButtonClicked.value) {
        onStartGame()
    }
}

private fun toggleMenu(keyboard: SettingsKeyboard, settingsViewModel: SettingsViewModel) {
    settingsViewModel.playFeedback(FeedbackType.TAP)
    settingsViewModel.toggleMenuOpen()
    keyboard.hideCursor()
}

private fun toggleScore(keyboard: SettingsKeyboard, settingsViewModel: SettingsViewModel, isScoreAvailable: Boolean) {
    if (isScoreAvailable) {
        settingsViewModel.playFeedback(FeedbackType.TAP)
        if (!settingsViewModel.isScoreOpen.value) {
            settingsViewModel.loadBestGameScores()
        }
        settingsViewModel.toggleScoreOpen()
        keyboard.hideCursor()
    }
}

private fun onMenuKey(
    key: KeyboardKey,
    keyboard: SettingsKeyboard,
    settingsViewModel: SettingsViewModel,
    isScoreAvailable: Boolean,
) {
    val entries = menuEntries(settingsViewModel.expandedGroup.value)

    when (key) {
        KeyboardKey.UP -> keyboard.menuEntry = entries.moveCursor(keyboard.menuEntry, -1)
        KeyboardKey.DOWN -> keyboard.menuEntry = entries.moveCursor(keyboard.menuEntry, 1)
        KeyboardKey.LEFT, KeyboardKey.RIGHT -> {
            toggleMenu(keyboard, settingsViewModel)
            keyboard.isHoldBlocked = true
        }

        KeyboardKey.CONFIRM -> {
            val entry = keyboard.menuEntry
            if (entry == null) {
                keyboard.menuEntry = entries.first()
            } else {
                keyboard.menuActions[entry]?.invoke()
            }
        }

        KeyboardKey.MENU, KeyboardKey.BACK -> toggleMenu(keyboard, settingsViewModel)
        KeyboardKey.SCORE -> toggleScore(keyboard, settingsViewModel, isScoreAvailable)

        else -> {}
    }
}

private fun onScoreKey(
    key: KeyboardKey,
    keyboard: SettingsKeyboard,
    settingsViewModel: SettingsViewModel,
) {
    val scoreIndices = settingsViewModel.bestGameScores.value.indices.toList()

    when (key) {
        KeyboardKey.UP -> {
            if (scoreIndices.isNotEmpty()) {
                keyboard.scoreIndex = scoreIndices.moveCursor(keyboard.scoreIndex, -1)
            }
        }

        KeyboardKey.DOWN -> {
            if (scoreIndices.isNotEmpty()) {
                keyboard.scoreIndex = scoreIndices.moveCursor(keyboard.scoreIndex, 1)
            }
        }

        KeyboardKey.LEFT, KeyboardKey.RIGHT -> {
            toggleScore(keyboard, settingsViewModel, isScoreAvailable = true)
            keyboard.isHoldBlocked = true
        }

        KeyboardKey.CONFIRM -> {
            val index = keyboard.scoreIndex
            if (index == null) {
                if (scoreIndices.isNotEmpty()) {
                    keyboard.scoreIndex = scoreIndices.first()
                }
            } else {
                keyboard.scoreActions[index]?.invoke()
            }
        }

        KeyboardKey.SCORE, KeyboardKey.BACK -> toggleScore(keyboard, settingsViewModel, isScoreAvailable = true)
        KeyboardKey.MENU -> toggleMenu(keyboard, settingsViewModel)

        else -> {}
    }
}

private fun menuEntries(expandedGroup: SettingsGroup?): List<MenuEntry> {
    val entries = mutableListOf(
        MenuEntry.LOGO,
        MenuEntry.SHARE_GAME,
        MenuEntry.RANDOM_GAME,
        MenuEntry.HISTORY,
        MenuEntry.GAME_SETTINGS
    )
    if (expandedGroup == SettingsGroup.GAME) {
        entries += listOf(MenuEntry.FORM, MenuEntry.INPUT_DIRECTION, MenuEntry.INPUT_MODE)
    }
    entries += MenuEntry.APP_SETTINGS
    if (expandedGroup == SettingsGroup.APP) {
        entries += listOf(MenuEntry.THEME, MenuEntry.SOUND, MenuEntry.VIBRATION, MenuEntry.NOTIFICATION)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            entries += MenuEntry.LANGUAGE
        }
    }
    entries += MenuEntry.SUPPORT
    if (expandedGroup == SettingsGroup.SUPPORT) {
        entries += listOf(MenuEntry.FEEDBACK, MenuEntry.RECOMMEND, MenuEntry.DONATE)
    }
    entries += listOf(MenuEntry.ABOUT, MenuEntry.RESET)
    return entries
}

private fun lowerStart(range: IntRange): IntRange {
    return if (range.first == 1) {
        range.last..range.last
    } else {
        (range.first - 1)..range.last
    }
}

private fun raiseEnd(range: IntRange): IntRange {
    return if (range.last == 9) {
        range.first..range.first
    } else {
        range.first..(range.last + 1)
    }
}
