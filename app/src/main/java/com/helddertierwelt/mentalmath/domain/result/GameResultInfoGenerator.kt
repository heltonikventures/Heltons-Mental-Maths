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

package com.helddertierwelt.mentalmath.domain.result

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import kotlin.math.roundToInt

object GameResultInfoGenerator {

    fun getGameResultType(currentScore: Float, linkScore: Float?): GameResultType {
        if (linkScore == null) return GameResultType.WAITING

        val ownScore = (currentScore * 10_000).roundToInt()
        val opponentScore = (linkScore * 10_000).roundToInt()

        return when {
            opponentScore == 0 && ownScore > 0 -> GameResultType.EASY_WIN
            opponentScore == 0 -> GameResultType.ANYONE_HERE
            ownScore == opponentScore -> GameResultType.DRAW
            currentScore / linkScore > 1.1f -> GameResultType.WIN
            ownScore > opponentScore -> GameResultType.CLOSE_WIN
            currentScore / linkScore >= 0.9f -> GameResultType.CLOSE_DEFEAT
            else -> GameResultType.DEFEAT
        }
    }

    @Composable
    fun getGamePopUpInfo(
        currentScore: Float,
        linkScore: Float?,
        seed: Long,
        showScoreDecimals: Boolean
    ): GameResultInfo {
        val type = getGameResultType(currentScore, linkScore)

        return GameResultInfo(
            icon = type.icon,
            color = type.color,
            title = stringResource(type.title),
            description = type.getRandomDescription(currentScore, linkScore, seed, showScoreDecimals),
            feedbackType = type.feedbackType
        )
    }
}