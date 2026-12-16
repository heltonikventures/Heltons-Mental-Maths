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

package com.helddertierwelt.mentalmath.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.helddertierwelt.mentalmath.data.entity.GameRecord
import com.helddertierwelt.mentalmath.data.entity.rangeOf
import com.helddertierwelt.mentalmath.data.repository.GameRecordRepository
import com.helddertierwelt.mentalmath.domain.feedback.FeedbackPlayer
import com.helddertierwelt.mentalmath.domain.feedback.FeedbackType
import com.helddertierwelt.mentalmath.domain.game.Operation
import com.helddertierwelt.mentalmath.domain.settings.enums.GameMode
import com.helddertierwelt.mentalmath.presentation.component.history.SortMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val gameRecordRepository: GameRecordRepository,
    private val feedbackPlayer: FeedbackPlayer,
    ) : ViewModel() {

    private val _allGames = MutableStateFlow<List<GameRecord>>(emptyList())
    val allGames = _allGames.asStateFlow()

    private val _isEntryClicked = MutableStateFlow(false)
    val isEntryClicked = _isEntryClicked.asStateFlow()

    private val _sortMode = MutableStateFlow(SortMode.TIME_DESCENDING)
    val sortMode = _sortMode.asStateFlow()

    private val _modeFilter = MutableStateFlow<GameMode?>(null)
    val modeFilter = _modeFilter.asStateFlow()

    private val _operationFilter = MutableStateFlow<Map<Operation, IntRange?>>(emptyMap())
    val operationFilter = _operationFilter.asStateFlow()

    private val _rangeFilterOperation = MutableStateFlow<Operation?>(null)
    val rangeFilterOperation = _rangeFilterOperation.asStateFlow()

    fun loadAllGames() {
        viewModelScope.launch(Dispatchers.IO) {
            val allGames = gameRecordRepository.findAllGameRecords()
            _allGames.value = allGames
        }
    }

    fun setSortMode(sortMode: SortMode) {
        _sortMode.value = sortMode
    }

    fun setModeFilter(modeFilter: GameMode?) {
        _modeFilter.value = modeFilter
    }

    fun setOperationFilter(operationFilter: Map<Operation, IntRange?>) {
        _operationFilter.value = operationFilter
    }

    fun setRangeFilterOperation(operation: Operation?) {
        _rangeFilterOperation.value = operation
    }

    fun selectNextSortMode() {
        playFeedback(FeedbackType.TAP)
        setSortMode(
            when (_sortMode.value) {
                SortMode.TIME_DESCENDING -> SortMode.TIME_ASCENDING
                SortMode.TIME_ASCENDING -> SortMode.SETTINGS_DESCENDING
                SortMode.SETTINGS_DESCENDING -> SortMode.SETTINGS_ASCENDING
                SortMode.SETTINGS_ASCENDING -> SortMode.TIME_DESCENDING
            }
        )
    }

    fun selectNextModeFilter() {
        playFeedback(FeedbackType.TAP)
        val currentMode = _modeFilter.value
        setModeFilter(
            when (currentMode) {
                null -> GameMode.PROBLEMS
                GameMode.TRAINING -> null
                else -> currentMode.next()
            }
        )
    }

    fun toggleOperationFilter(operation: Operation) {
        val currentOperations = _operationFilter.value
        if (operation in currentOperations) {
            playFeedback(FeedbackType.DISABLE)
            setOperationFilter(currentOperations - operation)
        } else {
            playFeedback(FeedbackType.ENABLE)
            setOperationFilter(currentOperations + (operation to null))
        }
    }

    fun openRangeFilter(operation: Operation) {
        playFeedback(FeedbackType.TAP)
        setRangeFilterOperation(operation)
    }

    fun confirmRangeFilter(operation: Operation, range: IntRange) {
        playFeedback(FeedbackType.TAP)
        setOperationFilter(_operationFilter.value + (operation to range))
        setRangeFilterOperation(null)
    }

    fun cancelRangeFilter() {
        playFeedback(FeedbackType.TAP)
        setRangeFilterOperation(null)
    }

    fun filteredAndSortedGames(): List<GameRecord> {
        val modeFilter = _modeFilter.value
        val operationFilter = _operationFilter.value
        val filteredGames = _allGames.value.filter { game ->
            val activeOperations = Operation.entries.filter { game.rangeOf(it) != null }.toSet()
            val modeMatches = modeFilter == null || game.gameMode == modeFilter
            val operationsMatch = operationFilter.isEmpty() || activeOperations == operationFilter.keys
            val rangesMatch = operationFilter.all { [operation, range] ->
                range == null || game.rangeOf(operation) == range
            }
            modeMatches && operationsMatch && rangesMatch
        }

        val gamesSortedBySettings = filteredGames.sortedWith(
            compareBy<GameRecord> { it.gameMode }
                .thenByDescending { it.modeLimit }
                .thenByDescending { it.additionRangeEnd }
                .thenByDescending { it.additionRangeStart }
                .thenByDescending { it.subtractionRangeEnd }
                .thenByDescending { it.subtractionRangeStart }
                .thenByDescending { it.multiplicationRangeEnd }
                .thenByDescending { it.multiplicationRangeStart }
                .thenByDescending { it.divisionRangeEnd }
                .thenByDescending { it.divisionRangeStart }
                .thenByDescending { it.score }
        )

        return when (_sortMode.value) {
            SortMode.TIME_DESCENDING -> filteredGames
            SortMode.TIME_ASCENDING -> filteredGames.asReversed()
            SortMode.SETTINGS_DESCENDING -> gamesSortedBySettings
            SortMode.SETTINGS_ASCENDING -> gamesSortedBySettings.asReversed()
        }
    }

    fun setIsEntryClicked(isEntryClicked: Boolean) {
        _isEntryClicked.value = isEntryClicked
    }

    fun resetHistory() {
        setSortMode(SortMode.TIME_DESCENDING)
        setModeFilter(null)
        setOperationFilter(emptyMap())
        setRangeFilterOperation(null)
        setIsEntryClicked(false)
        loadAllGames()
    }

    fun playFeedback(feedbackType: FeedbackType) {
        feedbackPlayer.play(feedbackType)
    }
}