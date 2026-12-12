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
import com.helddertierwelt.mentalmath.data.entity.GameScore
import com.helddertierwelt.mentalmath.data.entity.toGameConfig
import com.helddertierwelt.mentalmath.data.repository.GameRecordRepository
import com.helddertierwelt.mentalmath.domain.feedback.FeedbackPlayer
import com.helddertierwelt.mentalmath.domain.feedback.FeedbackType
import com.helddertierwelt.mentalmath.domain.game.DailyChallenge
import com.helddertierwelt.mentalmath.domain.settings.LinkGame
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class ResultViewModel @Inject constructor(
    private val gameRecordRepository: GameRecordRepository,
    private val feedbackPlayer: FeedbackPlayer,
    ) : ViewModel() {

    private val _showLoadedGameRecord = MutableStateFlow(false)
    val showLoadedGameRecord = _showLoadedGameRecord.asStateFlow()

    sealed interface PopUp {
        data object SurvivalCompleted : PopUp
        data object MemoryCompleted : PopUp
        data object TrainingCompleted : PopUp
        data object DailyChallengeDone : PopUp
        data object LinkGameResult : PopUp
    }

    private val _popUps = MutableStateFlow<List<PopUp>>(emptyList())
    val popUps = _popUps.asStateFlow()

    private val _scoreFromLink = MutableStateFlow<Float?>(null)
    val scoreFromLink = _scoreFromLink.asStateFlow()

    private val _navigatedFromHistory = MutableStateFlow(false)
    val navigatedFromHistory = _navigatedFromHistory.asStateFlow()

    private val _seedFromLink = MutableStateFlow(0L)
    val seedFromLink = _seedFromLink.asStateFlow()

    private val _bestGameScores = MutableStateFlow<List<GameScore>>(emptyList())
    val bestGameScores = _bestGameScores.asStateFlow()

    private val _dailyStreak = MutableStateFlow(0)
    val dailyStreak = _dailyStreak.asStateFlow()

    val loadedGameRecord: StateFlow<GameRecord> = gameRecordRepository.loadedGameRecord
    val lastGameRecord: StateFlow<GameRecord> = gameRecordRepository.lastGameRecord

    fun setShowLoadedGameRecord(value: Boolean) {
        _showLoadedGameRecord.value = value
    }

    fun showPopUps(popUps: List<PopUp>) {
        _popUps.value = popUps
    }

    fun closePopUp(popUp: PopUp) {
        _popUps.value -= popUp
    }

    fun setScoreFromLink(value: Float?) {
        _scoreFromLink.value = value
    }

    fun setNavigatedFromHistory(value: Boolean) {
        _navigatedFromHistory.value = value
    }

    fun setSeedFromLink(value: Long) {
        _seedFromLink.value = value
    }

    fun setLoadedGameRecord(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            gameRecordRepository.setLoadedGameRecord(id)
        }
    }

    fun closeAllPopUps() {
        _popUps.value = emptyList()
    }

    fun resetStatistics() {
        setNavigatedFromHistory(false)
        closeAllPopUps()
        setShowLoadedGameRecord(false)
        setScoreFromLink(null)
        setSeedFromLink(0L)
    }

    fun prepareGameFromLink(linkGame: LinkGame) {
        setNavigatedFromHistory(false)
        setScoreFromLink(linkGame.challengerScore)
        setSeedFromLink(linkGame.config.seed)
    }

    suspend fun loadDailyStreak() {
        val playedDailies = gameRecordRepository.findPlayedDailies()
        _dailyStreak.value = DailyChallenge.status(playedDailies, LocalDate.now()).streak
    }

    fun loadBestGameScores() {
        val gameRecord = if (_showLoadedGameRecord.value) loadedGameRecord.value else lastGameRecord.value
        viewModelScope.launch(Dispatchers.IO) {
            _bestGameScores.value = gameRecordRepository.findBestGameScores(gameRecord.toGameConfig())
        }
    }

    fun playFeedback(feedbackType: FeedbackType) {
        feedbackPlayer.play(feedbackType)
    }

    fun playResultFeedback() {
        val gameRecord = lastGameRecord.value
        val correctPercentage = gameRecord.correctAnswers.toFloat() / gameRecord.totalAnswers.coerceAtLeast(1)

        val feedbackType = when {
            correctPercentage == 1f -> FeedbackType.RESULT_PERFECT
            correctPercentage >= 0.8f -> FeedbackType.RESULT_GOOD
            correctPercentage >= 0.6f -> FeedbackType.RESULT_OKAY
            else -> FeedbackType.RESULT_BAD
        }
        playDelayedFeedback(feedbackType)
    }

    fun playDelayedFeedback(feedbackType: FeedbackType) {
        viewModelScope.launch {
            delay(400.milliseconds)
            playFeedback(feedbackType)
        }
    }
}