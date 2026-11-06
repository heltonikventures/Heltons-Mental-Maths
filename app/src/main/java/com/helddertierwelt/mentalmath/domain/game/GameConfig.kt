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

package com.helddertierwelt.mentalmath.domain.game

import com.helddertierwelt.mentalmath.domain.settings.enums.GameMode
import java.security.SecureRandom

data class GameConfig(
    val gameMode: GameMode,
    val modeLimit: Int,
    val operatorRanges: Map<Operation, IntRange>,
    val seed: Long
)

fun newSeed(): Long {
    var seed: Long
    do {
        seed = SecureRandom().nextLong()
    } while (seed < 0)
    return seed
}

fun randomGameConfig(seed: Long = newSeed()): GameConfig {
    val gameMode = listOf(GameMode.PROBLEMS, GameMode.TIMED, GameMode.SURVIVAL, GameMode.MEMORY).random()
    val limit = GameLimits.MODE_LIMIT_RANGE.random()
    val ranges = (1..9).flatMap { a ->
        (a..9).map { b -> a..b }
    }

    val operationSelection = (1..15).random()
    val operations = listOf(Operation.ADDITION, Operation.SUBTRACTION, Operation.MULTIPLICATION, Operation.DIVISION)
    val operatorRanges = buildMap {
        operations.forEachIndexed { index, operation ->
            if (((operationSelection shr index) and 1) == 1) {
                put(operation, ranges.random())
            }
        }
    }

    return GameConfig(
        gameMode = gameMode,
        modeLimit = limit,
        operatorRanges = operatorRanges,
        seed = seed
    )
}

fun GameState.toGameConfig(): GameConfig {
    return GameConfig(
        gameMode = gameMode,
        modeLimit = modeLimit,
        operatorRanges = enabledOperators,
        seed = seed
    )
}
