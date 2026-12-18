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

package com.helddertierwelt.mentalmath.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.helddertierwelt.mentalmath.data.entity.DailyGame
import com.helddertierwelt.mentalmath.data.entity.GameRecord
import com.helddertierwelt.mentalmath.data.entity.GameScore
import com.helddertierwelt.mentalmath.domain.settings.enums.GameMode

@Dao
interface GameRecordDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(gameScore: GameRecord): Long

    @Query("SELECT * FROM game_records WHERE id = :id")
    suspend fun findById(id: Int): GameRecord?

    @Query(
        """SELECT EXISTS(SELECT 1 FROM game_records WHERE
        gameMode = :gameMode AND
        modeLimit = :modeLimit AND
        additionRangeStart = :additionRangeStart AND
        additionRangeEnd = :additionRangeEnd AND
        subtractionRangeStart = :subtractionRangeStart AND
        subtractionRangeEnd = :subtractionRangeEnd AND
        multiplicationRangeStart = :multiplicationRangeStart AND
        multiplicationRangeEnd = :multiplicationRangeEnd AND
        divisionRangeStart = :divisionRangeStart AND
        divisionRangeEnd = :divisionRangeEnd AND
        seed = :seed
        LIMIT 1)"""
    )
    suspend fun wasAlreadyPlayed(
        gameMode: GameMode,
        modeLimit: Int,
        additionRangeStart: Int,
        additionRangeEnd: Int,
        subtractionRangeStart: Int,
        subtractionRangeEnd: Int,
        multiplicationRangeStart: Int,
        multiplicationRangeEnd: Int,
        divisionRangeStart: Int,
        divisionRangeEnd: Int,
        seed: Long
    ): Boolean

    @Query(
        """SELECT EXISTS(
        SELECT 1
        FROM game_records
        WHERE
            gameMode = :gameMode AND
            modeLimit = :modeLimit AND
            additionRangeStart = :additionRangeStart AND
            additionRangeEnd = :additionRangeEnd AND
            subtractionRangeStart = :subtractionRangeStart AND
            subtractionRangeEnd = :subtractionRangeEnd AND
            multiplicationRangeStart = :multiplicationRangeStart AND
            multiplicationRangeEnd = :multiplicationRangeEnd AND
            divisionRangeStart = :divisionRangeStart AND
            divisionRangeEnd = :divisionRangeEnd AND
            score > 0
        )"""
    )
    suspend fun hasGamesWithScore(
        gameMode: GameMode,
        modeLimit: Int,
        additionRangeStart: Int,
        additionRangeEnd: Int,
        subtractionRangeStart: Int,
        subtractionRangeEnd: Int,
        multiplicationRangeStart: Int,
        multiplicationRangeEnd: Int,
        divisionRangeStart: Int,
        divisionRangeEnd: Int
    ): Boolean

    @Query(
        """
    SELECT id, score
    FROM game_records
    WHERE
        gameMode = :gameMode AND
        modeLimit = :modeLimit AND
        additionRangeStart = :additionRangeStart AND
        additionRangeEnd = :additionRangeEnd AND
        subtractionRangeStart = :subtractionRangeStart AND
        subtractionRangeEnd = :subtractionRangeEnd AND
        multiplicationRangeStart = :multiplicationRangeStart AND
        multiplicationRangeEnd = :multiplicationRangeEnd AND
        divisionRangeStart = :divisionRangeStart AND
        divisionRangeEnd = :divisionRangeEnd AND
        score > 0
    ORDER BY score DESC, id DESC
    LIMIT 10
    """
    )
    suspend fun findBestGameScores(
        gameMode: GameMode,
        modeLimit: Int,
        additionRangeStart: Int,
        additionRangeEnd: Int,
        subtractionRangeStart: Int,
        subtractionRangeEnd: Int,
        multiplicationRangeStart: Int,
        multiplicationRangeEnd: Int,
        divisionRangeStart: Int,
        divisionRangeEnd: Int
    ): List<GameScore>

    @Query("DELETE FROM game_records")
    suspend fun deleteAll()

    @Query("DELETE FROM game_records WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("SELECT * FROM game_records WHERE score > 0 ORDER BY id DESC")
    suspend fun findAll(): List<GameRecord>

    @Query("SELECT COUNT(*) FROM game_records WHERE totalAnswers > 0")
    suspend fun countCompletedGames(): Int

    @Query(
        """
    SELECT seed, totalAnswers
    FROM game_records
    WHERE
        seed BETWEEN :firstSeed AND :lastSeed AND
        seed = CAST(REPLACE(SUBSTR(startedAt, 1, 10), '-', '') AS INTEGER) AND
        gameMode = 'PROBLEMS'
    ORDER BY seed DESC, totalAnswers DESC
    """
    )
    suspend fun findDailyGames(firstSeed: Long, lastSeed: Long): List<DailyGame>

    @Query(
        """UPDATE game_records SET 
        totalAnswers = 0,
        correctAnswers = 0,
        activeTime = 0,
        score = 0,
        solvedProblems = '1|'
        """
    )
    suspend fun resetAllRecords()
}