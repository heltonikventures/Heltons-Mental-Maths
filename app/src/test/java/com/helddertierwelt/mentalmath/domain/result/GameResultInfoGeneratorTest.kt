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

import com.helddertierwelt.mentalmath.domain.game.calculateScore
import com.helddertierwelt.mentalmath.domain.result.GameResultInfoGenerator.getGameResultType
import com.helddertierwelt.mentalmath.domain.settings.enums.GameMode
import org.junit.Assert.assertEquals
import org.junit.Test

class GameResultInfoGeneratorTest {

    private fun survivalScore(activeTime: Long) =
        calculateScore(GameMode.SURVIVAL, correctAnswers = 100, totalAnswers = 100, activeTime = activeTime)

    @Test
    fun `the faster player wins even if the rounded scores are equal`() {
        assertEquals(GameResultType.CLOSE_WIN, getGameResultType(survivalScore(153_000), 1009.845f))
        assertEquals(GameResultType.CLOSE_DEFEAT, getGameResultType(survivalScore(155_000), 1009.847f))
    }

    @Test
    fun `the same time is a draw`() {
        assertEquals(GameResultType.DRAW, getGameResultType(survivalScore(153_000), 1009.847f))
    }

    @Test
    fun `result depends on the distance between the scores`() {
        assertEquals(GameResultType.WAITING, getGameResultType(10f, null))
        assertEquals(GameResultType.EASY_WIN, getGameResultType(10f, 0f))
        assertEquals(GameResultType.ANYONE_HERE, getGameResultType(0f, 0f))
        assertEquals(GameResultType.WIN, getGameResultType(20f, 10f))
        assertEquals(GameResultType.DEFEAT, getGameResultType(10f, 20f))
    }
}
