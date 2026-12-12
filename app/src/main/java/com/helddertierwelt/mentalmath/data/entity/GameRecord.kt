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

package com.helddertierwelt.mentalmath.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.helddertierwelt.mentalmath.domain.game.GameConfig
import com.helddertierwelt.mentalmath.domain.game.Operation
import com.helddertierwelt.mentalmath.domain.game.SolvedProblem
import com.helddertierwelt.mentalmath.domain.settings.enums.GameMode
import java.time.OffsetDateTime

@Entity(
    tableName = "game_records",
    indices = [
        Index(
            value = [
                "gameMode",
                "modeLimit",
                "additionRangeStart",
                "additionRangeEnd",
                "subtractionRangeStart",
                "subtractionRangeEnd",
                "multiplicationRangeStart",
                "multiplicationRangeEnd",
                "divisionRangeStart",
                "divisionRangeEnd"
            ]
        ),
        Index(value = ["seed", "startedAt", "totalAnswers", "gameMode"])
    ]
)
data class GameRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val gameMode: GameMode = GameMode.TIMED,
    val modeLimit: Int = 0,

    // a disabled operation is stored as 0 to 0, difficulty levels start at 1
    val additionRangeStart: Int = 0,
    val additionRangeEnd: Int = 0,

    val subtractionRangeStart: Int = 0,
    val subtractionRangeEnd: Int = 0,

    val multiplicationRangeStart: Int = 0,
    val multiplicationRangeEnd: Int = 0,

    val divisionRangeStart: Int = 0,
    val divisionRangeEnd: Int = 0,

    val totalAnswers: Int = 0,
    val correctAnswers: Int = 0,

    val activeTime: Long = 0L,

    val score: Float = 0f,

    val seed: Long = 0L,

    val startedAt: OffsetDateTime? = null,

    val solvedProblems: List<SolvedProblem> = emptyList()
)

fun GameRecord.rangeOf(operation: Operation): IntRange? {
    val (start, end) = when (operation) {
        Operation.ADDITION -> additionRangeStart to additionRangeEnd
        Operation.SUBTRACTION -> subtractionRangeStart to subtractionRangeEnd
        Operation.MULTIPLICATION -> multiplicationRangeStart to multiplicationRangeEnd
        Operation.DIVISION -> divisionRangeStart to divisionRangeEnd
    }
    return if (start != 0 && end != 0) start..end else null
}

fun GameRecord.toGameConfig(): GameConfig {
    val operations = listOf(Operation.ADDITION, Operation.SUBTRACTION, Operation.MULTIPLICATION, Operation.DIVISION)
    val operatorRanges = buildMap {
        operations.forEach { operation ->
            val range = rangeOf(operation)
            if (range != null) {
                put(operation, range)
            }
        }
    }

    return GameConfig(
        gameMode = gameMode,
        modeLimit = modeLimit,
        operatorRanges = operatorRanges,
        seed = seed
    )
}

fun GameConfig.storedRangeStart(operation: Operation) = operatorRanges[operation]?.first ?: 0

fun GameConfig.storedRangeEnd(operation: Operation) = operatorRanges[operation]?.last ?: 0

fun GameConfig.toGameRecord(): GameRecord {
    return GameRecord(
        gameMode = gameMode,
        modeLimit = modeLimit,
        additionRangeStart = storedRangeStart(Operation.ADDITION),
        additionRangeEnd = storedRangeEnd(Operation.ADDITION),
        subtractionRangeStart = storedRangeStart(Operation.SUBTRACTION),
        subtractionRangeEnd = storedRangeEnd(Operation.SUBTRACTION),
        multiplicationRangeStart = storedRangeStart(Operation.MULTIPLICATION),
        multiplicationRangeEnd = storedRangeEnd(Operation.MULTIPLICATION),
        divisionRangeStart = storedRangeStart(Operation.DIVISION),
        divisionRangeEnd = storedRangeEnd(Operation.DIVISION),
        seed = seed
    )
}