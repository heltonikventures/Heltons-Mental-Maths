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

    private val _operationFilter = MutableStateFlow<Set<Operation>>(emptySet())
    val operationFilter = _operationFilter.asStateFlow()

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

    fun setOperationFilter(operationFilter: Set<Operation>) {
        _operationFilter.value = operationFilter
    }

    fun selectNextModeFilter() {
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
            setOperationFilter(currentOperations - operation)
        } else {
            setOperationFilter(currentOperations + operation)
        }
    }

    fun setIsEntryClicked(isEntryClicked: Boolean) {
        _isEntryClicked.value = isEntryClicked
    }

    fun resetHistory() {
        setSortMode(SortMode.TIME_DESCENDING)
        setModeFilter(null)
        setOperationFilter(emptySet())
        setIsEntryClicked(false)
        loadAllGames()
    }

    fun playFeedback(feedbackType: FeedbackType) {
        feedbackPlayer.play(feedbackType)
    }
}