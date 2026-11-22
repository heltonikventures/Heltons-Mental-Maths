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
import com.helddertierwelt.mentalmath.data.entity.GameRecord
import com.helddertierwelt.mentalmath.domain.game.Operation
import com.helddertierwelt.mentalmath.presentation.viewmodel.HistoryViewModel

enum class HistoryFilter {
    MODE, ADDITION, SUBTRACTION, MULTIPLICATION, DIVISION
}

enum class HistoryButton {
    SORT, DONE
}

class HistoryKeyboard {
    var button by mutableStateOf<HistoryButton?>(null)
    var filter by mutableStateOf<HistoryFilter?>(null)
    var entryId by mutableStateOf<Int?>(null)

    fun markedEntryId(entries: List<GameRecord>): Int? {
        val currentEntryId = entryId
        if (currentEntryId == null) {
            return null
        }
        if (entries.any { it.id == currentEntryId }) {
            return currentEntryId
        }
        return entries.firstOrNull()?.id
    }

    fun mark(button: HistoryButton? = null, filter: HistoryFilter? = null, entryId: Int? = null) {
        this.button = button
        this.filter = filter
        this.entryId = entryId
    }
}

@Composable
fun rememberHistoryKeyboard(): HistoryKeyboard {
    return remember { HistoryKeyboard() }
}

fun Modifier.historyKeyboardInput(
    keyboard: HistoryKeyboard,
    historyViewModel: HistoryViewModel,
    onOpenEntry: (Int) -> Unit,
    onDone: () -> Unit,
): Modifier = keyboardInput(onTouch = { keyboard.mark() }) { key, _ ->
    val entries = historyViewModel.filteredAndSortedGames()
    val entryIds = entries.map { it.id }
    val entryId = keyboard.markedEntryId(entries)
    val filter = keyboard.filter
    val button = keyboard.button
    val filters = HistoryFilter.entries
    val isNavigationKey = key in listOf(KeyboardKey.UP, KeyboardKey.DOWN, KeyboardKey.LEFT, KeyboardKey.RIGHT, KeyboardKey.CONFIRM)

    if (isNavigationKey && button == null && filter == null && entryId == null) {
        keyboard.mark(filter = HistoryFilter.MODE)
    } else {
        when (key) {
            KeyboardKey.LEFT -> {
                if (filter != null) {
                    keyboard.filter = filters.moveCursor(filter, -1)
                }
            }

            KeyboardKey.RIGHT -> {
                if (filter != null) {
                    keyboard.filter = filters.moveCursor(filter, 1)
                }
            }

            KeyboardKey.UP -> {
                when {
                    button == HistoryButton.SORT -> keyboard.mark(button = HistoryButton.DONE)
                    filter != null -> keyboard.mark(button = HistoryButton.SORT)
                    entryId != null -> {
                        val index = entryIds.indexOf(entryId)
                        if (index == 0) {
                            keyboard.mark(filter = HistoryFilter.MODE)
                        } else {
                            keyboard.mark(entryId = entryIds[index - 1])
                        }
                    }
                    button == HistoryButton.DONE -> {
                        if (entryIds.isEmpty()) {
                            keyboard.mark(filter = HistoryFilter.MODE)
                        } else {
                            keyboard.mark(entryId = entryIds.last())
                        }
                    }
                }
            }

            KeyboardKey.DOWN -> {
                when {
                    button == HistoryButton.SORT -> keyboard.mark(filter = HistoryFilter.MODE)
                    filter != null -> {
                        if (entryIds.isEmpty()) {
                            keyboard.mark(button = HistoryButton.DONE)
                        } else {
                            keyboard.mark(entryId = entryIds.first())
                        }
                    }
                    entryId != null -> {
                        val index = entryIds.indexOf(entryId)
                        if (index == entryIds.lastIndex) {
                            keyboard.mark(button = HistoryButton.DONE)
                        } else {
                            keyboard.mark(entryId = entryIds[index + 1])
                        }
                    }
                    button == HistoryButton.DONE -> keyboard.mark(button = HistoryButton.SORT)
                }
            }

            KeyboardKey.CONFIRM -> {
                when {
                    button == HistoryButton.SORT -> historyViewModel.selectNextSortMode()
                    button == HistoryButton.DONE -> onDone()
                    entryId != null -> {
                        if (!historyViewModel.isEntryClicked.value) {
                            onOpenEntry(entryId)
                        }
                    }
                    filter == HistoryFilter.MODE -> historyViewModel.selectNextModeFilter()
                    filter == HistoryFilter.ADDITION -> historyViewModel.toggleOperationFilter(Operation.ADDITION)
                    filter == HistoryFilter.SUBTRACTION -> historyViewModel.toggleOperationFilter(Operation.SUBTRACTION)
                    filter == HistoryFilter.MULTIPLICATION -> historyViewModel.toggleOperationFilter(Operation.MULTIPLICATION)
                    filter == HistoryFilter.DIVISION -> historyViewModel.toggleOperationFilter(Operation.DIVISION)
                }
            }

            KeyboardKey.ADDITION -> {
                historyViewModel.toggleOperationFilter(Operation.ADDITION)
                keepCursorOnFilteredEntry(keyboard, historyViewModel)
            }

            KeyboardKey.SUBTRACTION -> {
                historyViewModel.toggleOperationFilter(Operation.SUBTRACTION)
                keepCursorOnFilteredEntry(keyboard, historyViewModel)
            }

            KeyboardKey.MULTIPLICATION -> {
                historyViewModel.toggleOperationFilter(Operation.MULTIPLICATION)
                keepCursorOnFilteredEntry(keyboard, historyViewModel)
            }

            KeyboardKey.DIVISION -> {
                historyViewModel.toggleOperationFilter(Operation.DIVISION)
                keepCursorOnFilteredEntry(keyboard, historyViewModel)
            }

            KeyboardKey.MENU -> {
                historyViewModel.selectNextModeFilter()
                keepCursorOnFilteredEntry(keyboard, historyViewModel)
            }

            KeyboardKey.SCORE -> historyViewModel.selectNextSortMode()
            KeyboardKey.ENTER, KeyboardKey.BACK -> onDone()
            else -> {}
        }
    }
}

private fun keepCursorOnFilteredEntry(keyboard: HistoryKeyboard, historyViewModel: HistoryViewModel) {
    val entryId = keyboard.entryId
    val entryIds = historyViewModel.filteredAndSortedGames().map { it.id }
    if (entryId != null) {
        if (entryIds.isEmpty()) {
            keyboard.mark(filter = HistoryFilter.MODE)
        } else if (entryId !in entryIds) {
            keyboard.mark(entryId = entryIds.first())
        }
    }
}
