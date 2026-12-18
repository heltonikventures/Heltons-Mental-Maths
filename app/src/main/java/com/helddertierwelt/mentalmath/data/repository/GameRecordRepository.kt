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

package com.helddertierwelt.mentalmath.data.repository

import com.helddertierwelt.mentalmath.data.dao.GameRecordDao
import com.helddertierwelt.mentalmath.data.entity.GameRecord
import com.helddertierwelt.mentalmath.data.entity.GameScore
import com.helddertierwelt.mentalmath.data.entity.storedRangeEnd
import com.helddertierwelt.mentalmath.data.entity.storedRangeStart
import com.helddertierwelt.mentalmath.domain.game.DailyChallenge
import com.helddertierwelt.mentalmath.domain.game.GameConfig
import com.helddertierwelt.mentalmath.domain.game.Operation
import com.helddertierwelt.mentalmath.domain.game.PlayedDaily
import com.helddertierwelt.mentalmath.domain.settings.enums.GameMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

class GameRecordRepository @Inject constructor(
    private val gameRecordDao: GameRecordDao
) {

    private val _lastGameRecord = MutableStateFlow(
        GameRecord(
            id = -1,
            gameMode = GameMode.TIMED,
            modeLimit = 0,
            additionRangeStart = 0,
            additionRangeEnd = 0,
            subtractionRangeStart = 0,
            subtractionRangeEnd = 0,
            multiplicationRangeStart = 0,
            multiplicationRangeEnd = 0,
            divisionRangeStart = 0,
            divisionRangeEnd = 0,
            totalAnswers = 0,
            correctAnswers = 0,
            activeTime = 0L,
            score = 0f,
            solvedProblems = emptyList(),
            seed = 0
        )
    )
    val lastGameRecord: StateFlow<GameRecord> = _lastGameRecord.asStateFlow()

    private val _loadedGameRecord = MutableStateFlow(
        GameRecord(
            id = -1,
            gameMode = GameMode.TIMED,
            modeLimit = 0,
            additionRangeStart = 0,
            additionRangeEnd = 0,
            subtractionRangeStart = 0,
            subtractionRangeEnd = 0,
            multiplicationRangeStart = 0,
            multiplicationRangeEnd = 0,
            divisionRangeStart = 0,
            divisionRangeEnd = 0,
            totalAnswers = 0,
            correctAnswers = 0,
            activeTime = 0L,
            score = 0f,
            solvedProblems = emptyList(),
            seed = 0
        )
    )
    val loadedGameRecord: StateFlow<GameRecord> = _loadedGameRecord.asStateFlow()

    fun setLastGameRecord(gameRecord: GameRecord) {
        _lastGameRecord.value = gameRecord
    }

    suspend fun setLoadedGameRecord(id: Int) {
        val gameRecord = gameRecordDao.findById(id) ?: return
        _loadedGameRecord.value = gameRecord
    }

    suspend fun insertGameRecord(gameRecord: GameRecord): Long {
        val newId = gameRecordDao.insert(gameRecord)
        return newId
    }

    suspend fun findBestGameScores(config: GameConfig): List<GameScore> {
        return gameRecordDao.findBestGameScores(
            config.gameMode,
            config.modeLimit,
            config.storedRangeStart(Operation.ADDITION),
            config.storedRangeEnd(Operation.ADDITION),
            config.storedRangeStart(Operation.SUBTRACTION),
            config.storedRangeEnd(Operation.SUBTRACTION),
            config.storedRangeStart(Operation.MULTIPLICATION),
            config.storedRangeEnd(Operation.MULTIPLICATION),
            config.storedRangeStart(Operation.DIVISION),
            config.storedRangeEnd(Operation.DIVISION)
        )
    }

    // the seed of the config is ignored
    suspend fun hasGamesWithScore(config: GameConfig): Boolean {
        return gameRecordDao.hasGamesWithScore(
            config.gameMode,
            config.modeLimit,
            config.storedRangeStart(Operation.ADDITION),
            config.storedRangeEnd(Operation.ADDITION),
            config.storedRangeStart(Operation.SUBTRACTION),
            config.storedRangeEnd(Operation.SUBTRACTION),
            config.storedRangeStart(Operation.MULTIPLICATION),
            config.storedRangeEnd(Operation.MULTIPLICATION),
            config.storedRangeStart(Operation.DIVISION),
            config.storedRangeEnd(Operation.DIVISION)
        )
    }

    suspend fun wasAlreadyPlayed(config: GameConfig): Boolean {
        return gameRecordDao.wasAlreadyPlayed(
            config.gameMode,
            config.modeLimit,
            config.storedRangeStart(Operation.ADDITION),
            config.storedRangeEnd(Operation.ADDITION),
            config.storedRangeStart(Operation.SUBTRACTION),
            config.storedRangeEnd(Operation.SUBTRACTION),
            config.storedRangeStart(Operation.MULTIPLICATION),
            config.storedRangeEnd(Operation.MULTIPLICATION),
            config.storedRangeStart(Operation.DIVISION),
            config.storedRangeEnd(Operation.DIVISION),
            config.seed
        )
    }

    suspend fun deleteAllGameRecords() {
        gameRecordDao.deleteAll()
    }

    suspend fun deleteGameRecord(id: Int) {
        gameRecordDao.deleteById(id)
    }

    suspend fun findAllGameRecords(): List<GameRecord> {
        return gameRecordDao.findAll()
    }

    suspend fun countCompletedGames(): Int {
        return gameRecordDao.countCompletedGames()
    }

    suspend fun findPlayedDailies(): List<PlayedDaily> {
        val dailyGames = gameRecordDao.findDailyGames(DailyChallenge.FIRST_SEED, DailyChallenge.LAST_SEED)
        return dailyGames.mapNotNull { dailyGame ->
            val date = DailyChallenge.dateOf(dailyGame.seed)
            if (date != null) {
                PlayedDaily(date = date, isCompleted = dailyGame.totalAnswers >= DailyChallenge.PROBLEM_COUNT)
            } else {
                null
            }
        }
    }

    suspend fun resetAllGameRecords() {
        gameRecordDao.resetAllRecords()
    }

    fun resetLastGameRecord() {
        _lastGameRecord.value = GameRecord(
            id = -1,
            gameMode = GameMode.TIMED,
            modeLimit = 0,
            additionRangeStart = 0,
            additionRangeEnd = 0,
            subtractionRangeStart = 0,
            subtractionRangeEnd = 0,
            multiplicationRangeStart = 0,
            multiplicationRangeEnd = 0,
            divisionRangeStart = 0,
            divisionRangeEnd = 0,
            totalAnswers = 0,
            correctAnswers = 0,
            activeTime = 0L,
            score = 0f,
            solvedProblems = emptyList(),
            seed = 0
        )
    }

    fun resetLoadedGameRecord() {
        _loadedGameRecord.value = GameRecord(
            id = -1,
            gameMode = GameMode.TIMED,
            modeLimit = 0,
            additionRangeStart = 0,
            additionRangeEnd = 0,
            subtractionRangeStart = 0,
            subtractionRangeEnd = 0,
            multiplicationRangeStart = 0,
            multiplicationRangeEnd = 0,
            divisionRangeStart = 0,
            divisionRangeEnd = 0,
            totalAnswers = 0,
            correctAnswers = 0,
            activeTime = 0L,
            score = 0f,
            solvedProblems = emptyList(),
            seed = 0
        )
    }

    suspend fun reset() {
        resetAllGameRecords()
        resetLastGameRecord()
        resetLoadedGameRecord()
    }
}