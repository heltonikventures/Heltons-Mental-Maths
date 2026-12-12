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

import com.helddertierwelt.mentalmath.data.entity.toGameRecord
import com.helddertierwelt.mentalmath.domain.game.DailyChallenge
import com.helddertierwelt.mentalmath.domain.game.PlayedDaily
import com.helddertierwelt.mentalmath.fake.FakeGameRecordDao
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneOffset

class GameRecordRepositoryDailyTest {

    private val gameRecordDao = FakeGameRecordDao()
    private val repository = GameRecordRepository(gameRecordDao)

    private fun dailyGame(day: Int, playedOnDay: Int, totalAnswers: Int) =
        DailyChallenge.configFor(LocalDate.of(2026, 12, day)).toGameRecord().copy(
            totalAnswers = totalAnswers,
            startedAt = OffsetDateTime.of(2026, 12, playedOnDay, 20, 0, 0, 0, ZoneOffset.ofHours(1))
        )

    @Test
    fun `dailies are found newest first`() = runTest {
        gameRecordDao.insert(dailyGame(day = 8, playedOnDay = 8, totalAnswers = 20))
        gameRecordDao.insert(dailyGame(day = 9, playedOnDay = 9, totalAnswers = 5))

        assertEquals(
            listOf(
                PlayedDaily(LocalDate.of(2026, 12, 9), isCompleted = false),
                PlayedDaily(LocalDate.of(2026, 12, 8), isCompleted = true)
            ),
            repository.findPlayedDailies()
        )
    }

    @Test
    fun `daily replayed from a link on a later day is no daily`() = runTest {
        gameRecordDao.insert(dailyGame(day = 8, playedOnDay = 10, totalAnswers = 20))

        assertEquals(emptyList<PlayedDaily>(), repository.findPlayedDailies())
    }

    @Test
    fun `games without start time are no dailies`() = runTest {
        gameRecordDao.insert(dailyGame(day = 8, playedOnDay = 8, totalAnswers = 20).copy(startedAt = null))

        assertEquals(emptyList<PlayedDaily>(), repository.findPlayedDailies())
    }
}
