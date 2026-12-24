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
import kotlin.math.max
import kotlin.math.pow

fun calculateScore(gameMode: GameMode, correctAnswers: Int, totalAnswers: Int, activeTime: Long): Float {
    if (correctAnswers == 0) return 0f

    val seconds = max(0.1f, activeTime / 100L / 10f)

    return when (gameMode) {
        GameMode.PROBLEMS, GameMode.TIMED -> {
            val minutes = seconds / 60f
            10f * correctAnswers.toFloat().pow(2f) / (minutes * totalAnswers)
        }

        GameMode.SURVIVAL, GameMode.MEMORY -> {
            val averageSeconds = seconds / totalAnswers
            val bonus = 1f - averageSeconds / GameLimits.SCORE_NO_BONUS_SECONDS
            10f * correctAnswers + 10f * bonus.coerceAtLeast(0f)
        }

        GameMode.TRAINING -> correctAnswers.toFloat() / totalAnswers * 100f
    }
}
