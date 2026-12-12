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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime

class DailyChallengeTest {

    private val today = LocalDate.of(2026, 12, 10)

    @Test
    fun `seed is the date as a number`() {
        assertEquals(20261210L, DailyChallenge.seedOf(today))
        assertEquals(20270101L, DailyChallenge.seedOf(LocalDate.of(2027, 1, 1)))
    }

    @Test
    fun `date is read back from the seed`() {
        assertEquals(today, DailyChallenge.dateOf(20261210L))
    }

    @Test
    fun `seeds that are no valid date give no date`() {
        assertNull(DailyChallenge.dateOf(20261399L))
        assertNull(DailyChallenge.dateOf(20161231L))
        assertNull(DailyChallenge.dateOf(4_815_162_342_123_456_789L))
    }

    @Test
    fun `every device gets the same challenge on the same day`() {
        assertEquals(DailyChallenge.configFor(today), DailyChallenge.configFor(today))
    }

    @Test
    fun `daily challenge is always 20 problems with difficulties between 2 and 6`() {
        repeat(365) { day ->
            val config = DailyChallenge.configFor(today.plusDays(day.toLong()))

            assertEquals(GameMode.PROBLEMS, config.gameMode)
            assertEquals(2, config.modeLimit)
            assertTrue(config.operatorRanges.isNotEmpty())
            config.operatorRanges.values.forEach { range ->
                assertTrue(range.first in 2..6 && range.last in 2..6 && range.first <= range.last)
            }
        }
    }

    @Test
    fun `every combination of operations is possible`() {
        val combinations = List(2000) { day ->
            DailyChallenge.configFor(today.plusDays(day.toLong())).operatorRanges.keys
        }.toSet()

        assertEquals(15, combinations.size)
    }

    @Test
    fun `daily challenge is recognized by its config`() {
        val config = DailyChallenge.configFor(today)

        assertEquals(today, DailyChallenge.dailyDateOf(config))
        assertNull(DailyChallenge.dailyDateOf(config.copy(modeLimit = 3)))
        assertNull(DailyChallenge.dailyDateOf(config.copy(seed = 42)))
    }

    @Test
    fun `game only counts as daily on the day of its seed`() {
        val config = DailyChallenge.configFor(today)
        val berlin = ZoneOffset.ofHours(1)

        assertTrue(DailyChallenge.isDailyGame(config, OffsetDateTime.of(2026, 12, 10, 0, 30, 0, 0, berlin)))
        assertFalse(DailyChallenge.isDailyGame(config, OffsetDateTime.of(2026, 12, 11, 8, 0, 0, 0, berlin)))
        assertFalse(DailyChallenge.isDailyGame(config, null))
    }

    @Test
    fun `streak counts the completed days in a row`() {
        val status = DailyChallenge.status(
            listOf(completed(10), completed(9), completed(8)),
            today
        )

        assertFalse(status.isPlayable)
        assertEquals(3, status.streak)
    }

    @Test
    fun `streak lives on while today is still open`() {
        val status = DailyChallenge.status(listOf(completed(9), completed(8)), today)

        assertTrue(status.isPlayable)
        assertEquals(2, status.streak)
    }

    @Test
    fun `cancelled daily ends the streak`() {
        val status = DailyChallenge.status(listOf(cancelled(10), completed(9)), today)

        assertFalse(status.isPlayable)
        assertFalse(status.isLastCompleted)
        assertEquals(0, status.streak)
    }

    @Test
    fun `missed day ends the streak`() {
        val status = DailyChallenge.status(listOf(completed(8), completed(7)), today)

        assertTrue(status.isPlayable)
        assertEquals(0, status.streak)
    }

    @Test
    fun `daily from a later day locks today after travelling west`() {
        val status = DailyChallenge.status(listOf(completed(11), completed(10)), today)

        assertFalse(status.isPlayable)
        assertEquals(2, status.streak)
    }

    @Test
    fun `reset games keep today locked but have no streak`() {
        val status = DailyChallenge.status(listOf(cancelled(10), cancelled(9)), today)

        assertFalse(status.isPlayable)
        assertEquals(0, status.streak)
    }

    @Test
    fun `same daily played twice counts once`() {
        val status = DailyChallenge.status(
            listOf(completed(10), cancelled(10), completed(9)),
            today
        )

        assertEquals(2, status.streak)
    }

    @Test
    fun `no dailies give a playable daily without streak`() {
        val status = DailyChallenge.status(emptyList(), today)

        assertTrue(status.isPlayable)
        assertNull(status.lastPlayedDate)
        assertEquals(0, status.streak)
    }

    @Test
    fun `next daily starts at midnight after the last played daily`() {
        val berlin = ZoneId.of("Europe/Berlin")
        val now = ZonedDateTime.of(2026, 12, 10, 22, 30, 0, 0, berlin)

        val playedToday = DailyChallenge.status(listOf(completed(10)), today)
        val playedTomorrow = DailyChallenge.status(listOf(completed(11)), today)

        assertEquals(Duration.ofMinutes(90), DailyChallenge.timeUntilNextDaily(playedToday, now))
        assertEquals(Duration.ofMinutes(90 + 24 * 60), DailyChallenge.timeUntilNextDaily(playedTomorrow, now))
    }

    @Test
    fun `time until the next day ends at midnight`() {
        val now = ZonedDateTime.of(2026, 12, 10, 23, 59, 0, 0, ZoneId.of("Europe/Berlin"))

        assertEquals(Duration.ofMinutes(1), DailyChallenge.timeUntilNextDay(now))
    }

    private fun completed(day: Int) = PlayedDaily(LocalDate.of(2026, 12, day), isCompleted = true)

    private fun cancelled(day: Int) = PlayedDaily(LocalDate.of(2026, 12, day), isCompleted = false)
}
