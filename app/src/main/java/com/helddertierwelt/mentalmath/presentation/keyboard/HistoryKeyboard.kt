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
import com.helddertierwelt.mentalmath.domain.game.Operation
import com.helddertierwelt.mentalmath.presentation.viewmodel.HistoryViewModel

enum class HistoryFilter {
    MODE, ADDITION, SUBTRACTION, MULTIPLICATION, DIVISION
}

sealed interface HistoryPosition {
    data object SortButton : HistoryPosition
    data class Filter(val filter: HistoryFilter) : HistoryPosition
    data class Entry(val gameId: Int) : HistoryPosition
    data object DoneButton : HistoryPosition
}

class HistoryKeyboard {
    var position by mutableStateOf<HistoryPosition?>(null)
}

enum class RangeFilterPosition {
    SLIDER, CONFIRM, CANCEL
}

class RangeFilterKeyboard(startPosition: RangeFilterPosition?) {
    var position by mutableStateOf(startPosition)
}

@Composable
fun rememberHistoryKeyboard(): HistoryKeyboard {
    return remember { HistoryKeyboard() }
}

@Composable
fun rememberRangeFilterKeyboard(startPosition: RangeFilterPosition?): RangeFilterKeyboard {
    return remember { RangeFilterKeyboard(startPosition) }
}

fun Modifier.historyKeyboardInput(
    keyboard: HistoryKeyboard,
    historyViewModel: HistoryViewModel,
    onOpenEntry: (Int) -> Unit,
    onDone: () -> Unit,
): Modifier = onNavigationKey(
    onTouch = { keyboard.position = null },
    isCursorVisible = { keyboard.position != null },
    showCursor = { keyboard.position = HistoryPosition.Filter(HistoryFilter.MODE) },
    hasLongPress = { key ->
        val position = keyboard.position
        val isOnOperationFilter = position is HistoryPosition.Filter && position.filter != HistoryFilter.MODE
        val operationKeys = listOf(
            NavigationKey.ADDITION,
            NavigationKey.SUBTRACTION,
            NavigationKey.MULTIPLICATION,
            NavigationKey.DIVISION
        )
        key in operationKeys || (key == NavigationKey.CONFIRM && isOnOperationFilter)
    },
    onLongKey = { key ->
        val position = keyboard.position
        when (key) {
            NavigationKey.ADDITION -> {
                keyboard.position = HistoryPosition.Filter(HistoryFilter.ADDITION)
                historyViewModel.openRangeFilter(Operation.ADDITION)
            }
            NavigationKey.SUBTRACTION -> {
                keyboard.position = HistoryPosition.Filter(HistoryFilter.SUBTRACTION)
                historyViewModel.openRangeFilter(Operation.SUBTRACTION)
            }
            NavigationKey.MULTIPLICATION -> {
                keyboard.position = HistoryPosition.Filter(HistoryFilter.MULTIPLICATION)
                historyViewModel.openRangeFilter(Operation.MULTIPLICATION)
            }
            NavigationKey.DIVISION -> {
                keyboard.position = HistoryPosition.Filter(HistoryFilter.DIVISION)
                historyViewModel.openRangeFilter(Operation.DIVISION)
            }
            NavigationKey.CONFIRM -> if (position is HistoryPosition.Filter) {
                when (position.filter) {
                    HistoryFilter.ADDITION -> historyViewModel.openRangeFilter(Operation.ADDITION)
                    HistoryFilter.SUBTRACTION -> historyViewModel.openRangeFilter(Operation.SUBTRACTION)
                    HistoryFilter.MULTIPLICATION -> historyViewModel.openRangeFilter(Operation.MULTIPLICATION)
                    HistoryFilter.DIVISION -> historyViewModel.openRangeFilter(Operation.DIVISION)
                    HistoryFilter.MODE -> {}
                }
            }
            else -> {}
        }
    },
) { key ->
    val position = keyboard.position

    when (key) {
        NavigationKey.UP, NavigationKey.DOWN -> {
            val firstFilter = HistoryPosition.Filter(HistoryFilter.MODE)
            val entries = historyViewModel.filteredAndSortedGames().map { HistoryPosition.Entry(it.id) }
            val positionsTopToBottom = listOf(HistoryPosition.SortButton, firstFilter) + entries + HistoryPosition.DoneButton
            val positionInList = if (position is HistoryPosition.Filter) firstFilter else position
            val step = if (key == NavigationKey.UP) -1 else 1
            if (positionInList != null) {
                keyboard.position = positionsTopToBottom.moveCursor(positionInList, step)
            }
        }

        NavigationKey.LEFT, NavigationKey.RIGHT -> {
            if (position is HistoryPosition.Filter) {
                val step = if (key == NavigationKey.LEFT) -1 else 1
                keyboard.position = HistoryPosition.Filter(HistoryFilter.entries.moveCursor(position.filter, step))
            }
        }

        NavigationKey.CONFIRM -> {
            when (position) {
                HistoryPosition.SortButton -> historyViewModel.selectNextSortMode()
                is HistoryPosition.Filter -> toggleFilter(position.filter, historyViewModel)
                is HistoryPosition.Entry -> {
                    if (!historyViewModel.isEntryClicked.value) {
                        onOpenEntry(position.gameId)
                    }
                }
                HistoryPosition.DoneButton -> onDone()
                null -> {}
            }
        }

        NavigationKey.ADDITION -> {
            toggleFilter(HistoryFilter.ADDITION, historyViewModel)
            keepCursorOnFilteredEntry(keyboard, historyViewModel)
        }

        NavigationKey.SUBTRACTION -> {
            toggleFilter(HistoryFilter.SUBTRACTION, historyViewModel)
            keepCursorOnFilteredEntry(keyboard, historyViewModel)
        }

        NavigationKey.MULTIPLICATION -> {
            toggleFilter(HistoryFilter.MULTIPLICATION, historyViewModel)
            keepCursorOnFilteredEntry(keyboard, historyViewModel)
        }

        NavigationKey.DIVISION -> {
            toggleFilter(HistoryFilter.DIVISION, historyViewModel)
            keepCursorOnFilteredEntry(keyboard, historyViewModel)
        }

        NavigationKey.LEFT_TOP_BUTTON -> {
            toggleFilter(HistoryFilter.MODE, historyViewModel)
            keepCursorOnFilteredEntry(keyboard, historyViewModel)
        }

        NavigationKey.RIGHT_TOP_BUTTON -> historyViewModel.selectNextSortMode()
        NavigationKey.ENTER, NavigationKey.BACK -> onDone()
    }
}

private fun toggleFilter(filter: HistoryFilter, historyViewModel: HistoryViewModel) {
    when (filter) {
        HistoryFilter.MODE -> historyViewModel.selectNextModeFilter()
        HistoryFilter.ADDITION -> historyViewModel.toggleOperationFilter(Operation.ADDITION)
        HistoryFilter.SUBTRACTION -> historyViewModel.toggleOperationFilter(Operation.SUBTRACTION)
        HistoryFilter.MULTIPLICATION -> historyViewModel.toggleOperationFilter(Operation.MULTIPLICATION)
        HistoryFilter.DIVISION -> historyViewModel.toggleOperationFilter(Operation.DIVISION)
    }
}

private fun keepCursorOnFilteredEntry(keyboard: HistoryKeyboard, historyViewModel: HistoryViewModel) {
    val position = keyboard.position
    val entries = historyViewModel.filteredAndSortedGames().map { HistoryPosition.Entry(it.id) }

    if (position is HistoryPosition.Entry && position !in entries) {
        if (entries.isEmpty()) {
            keyboard.position = HistoryPosition.Filter(HistoryFilter.MODE)
        } else {
            keyboard.position = entries.first()
        }
    }
}

fun Modifier.rangeFilterKeyboardInput(
    keyboard: RangeFilterKeyboard,
    range: IntRange,
    onRangeChange: (IntRange) -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
): Modifier = onNavigationKey(
    onTouch = { keyboard.position = null },
    isCursorVisible = { keyboard.position != null },
    showCursor = { keyboard.position = RangeFilterPosition.SLIDER },
) { key ->
    val position = keyboard.position

    when (key) {
        NavigationKey.UP, NavigationKey.DOWN -> {
            if (position == RangeFilterPosition.SLIDER) {
                keyboard.position = RangeFilterPosition.CONFIRM
            } else {
                keyboard.position = RangeFilterPosition.SLIDER
            }
        }

        NavigationKey.LEFT, NavigationKey.RIGHT -> {
            when (position) {
                RangeFilterPosition.SLIDER -> onRangeChange(moveHandleOutward(range, isLeftHandle = key == NavigationKey.LEFT))
                RangeFilterPosition.CONFIRM -> keyboard.position = RangeFilterPosition.CANCEL
                RangeFilterPosition.CANCEL -> keyboard.position = RangeFilterPosition.CONFIRM
                null -> {}
            }
        }

        NavigationKey.CONFIRM -> {
            when (position) {
                RangeFilterPosition.SLIDER, RangeFilterPosition.CONFIRM -> onConfirm()
                RangeFilterPosition.CANCEL -> onCancel()
                null -> {}
            }
        }

        NavigationKey.ENTER -> onConfirm()
        NavigationKey.BACK -> onCancel()

        NavigationKey.LEFT_TOP_BUTTON,
        NavigationKey.RIGHT_TOP_BUTTON,
        NavigationKey.ADDITION,
        NavigationKey.SUBTRACTION,
        NavigationKey.MULTIPLICATION,
        NavigationKey.DIVISION -> {}
    }
}
