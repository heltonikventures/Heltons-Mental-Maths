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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.roundToInt

class GameScoreTest {

    private val livesModes = listOf(GameMode.SURVIVAL, GameMode.MEMORY)

    @Test
    fun `survival and memory - bonus shrinks with the average time per problem`() {
        livesModes.forEach { gameMode ->
            assertEquals(19.9f, calculateScore(gameMode, correctAnswers = 1, totalAnswers = 1, activeTime = 1_000), 0.001f)
            assertEquals(19f, calculateScore(gameMode, correctAnswers = 1, totalAnswers = 1, activeTime = 10_000), 0.001f)
            assertEquals(15f, calculateScore(gameMode, correctAnswers = 1, totalAnswers = 1, activeTime = 50_000), 0.001f)
            assertEquals(10f, calculateScore(gameMode, correctAnswers = 1, totalAnswers = 1, activeTime = 100_000), 0.001f)
            assertEquals(10f, calculateScore(gameMode, correctAnswers = 1, totalAnswers = 1, activeTime = 200_000), 0.001f)
        }
    }

    @Test
    fun `survival and memory - average time includes wrong answers`() {
        livesModes.forEach { gameMode ->
            assertEquals(25f, calculateScore(gameMode, correctAnswers = 2, totalAnswers = 5, activeTime = 250_000), 0.001f)
        }
    }

    @Test
    fun `survival and memory - a tenth of a second changes the score by at least 0_01 points`() {
        livesModes.forEach { gameMode ->
            (100L..9_999_800L step 100L).forEach { activeTime ->
                val faster = calculateScore(gameMode, correctAnswers = 100, totalAnswers = 100, activeTime = activeTime)
                val slower = calculateScore(gameMode, correctAnswers = 100, totalAnswers = 100, activeTime = activeTime + 100L)
                assertTrue((faster * 10_000).roundToInt() > (slower * 10_000).roundToInt())
            }
        }
    }

    @Test
    fun `score without a correct answer is zero in every mode`() {
        GameMode.entries.forEach { gameMode ->
            assertEquals(0f, calculateScore(gameMode, correctAnswers = 0, totalAnswers = 3, activeTime = 3_000), 0f)
            assertEquals(0f, calculateScore(gameMode, correctAnswers = 0, totalAnswers = 0, activeTime = 0), 0f)
        }
    }

    @Test
    fun `sprint and timed - score is correct answers per minute times accuracy`() {
        listOf(GameMode.PROBLEMS, GameMode.TIMED).forEach { gameMode ->
            assertEquals(64f, calculateScore(gameMode, correctAnswers = 8, totalAnswers = 10, activeTime = 60_000), 0.001f)
        }
    }

    @Test
    fun `training - score is the accuracy`() {
        assertEquals(75f, calculateScore(GameMode.TRAINING, correctAnswers = 3, totalAnswers = 4, activeTime = 60_000), 0.001f)
    }
}
