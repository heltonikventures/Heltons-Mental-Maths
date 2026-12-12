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
import java.time.DateTimeException
import java.time.Duration
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZonedDateTime
import kotlin.random.Random

data class PlayedDaily(
    val date: LocalDate,
    val isCompleted: Boolean
)

data class DailyStatus(
    val today: LocalDate,
    val lastPlayedDate: LocalDate?,
    val isLastCompleted: Boolean,
    val streak: Int
) {
    val isPlayable: Boolean
        get() = lastPlayedDate == null || lastPlayedDate < today
}

object DailyChallenge {

    const val FIRST_SEED = 20170101L
    const val LAST_SEED = 99991231L
    private const val MODE_LIMIT = 2
    const val PROBLEM_COUNT = MODE_LIMIT * GameLimits.PROBLEMS_PER_LIMIT
    private val DIFFICULTY_RANGE = 2..6

    fun seedOf(date: LocalDate): Long {
        return date.year * 10_000L + date.monthValue * 100L + date.dayOfMonth
    }

    fun dateOf(seed: Long): LocalDate? {
        if (seed !in FIRST_SEED..LAST_SEED) return null

        val year = (seed / 10_000).toInt()
        val month = (seed / 100 % 100).toInt()
        val day = (seed % 100).toInt()
        return try {
            LocalDate.of(year, month, day)
        } catch (e: DateTimeException) {
            null
        }
    }

    fun configFor(date: LocalDate): GameConfig {
        val seed = seedOf(date)
        val random = Random(seed)
        val ranges = DIFFICULTY_RANGE.flatMap { start ->
            (start..DIFFICULTY_RANGE.last).map { end -> start..end }
        }

        val operationSelection = random.nextInt(1, 16)
        val operations = listOf(Operation.ADDITION, Operation.SUBTRACTION, Operation.MULTIPLICATION, Operation.DIVISION)
        val operatorRanges = buildMap {
            operations.forEachIndexed { index, operation ->
                if (((operationSelection shr index) and 1) == 1) {
                    put(operation, ranges.random(random))
                }
            }
        }

        return GameConfig(
            gameMode = GameMode.PROBLEMS,
            modeLimit = MODE_LIMIT,
            operatorRanges = operatorRanges,
            seed = seed
        )
    }

    fun dailyDateOf(config: GameConfig): LocalDate? {
        val date = dateOf(config.seed) ?: return null
        return if (configFor(date) == config) date else null
    }

    fun isDailyGame(config: GameConfig, startedAt: OffsetDateTime?): Boolean {
        return startedAt != null && dailyDateOf(config) == startedAt.toLocalDate()
    }

    fun status(playedDailies: List<PlayedDaily>, today: LocalDate): DailyStatus {
        val dailies = playedDailies.distinctBy { it.date }
        val newest = dailies.firstOrNull()

        var expectedDate = if (newest != null && newest.date >= today) newest.date else today.minusDays(1)
        var streak = 0
        for ((date, isCompleted) in dailies) {
            if (date == expectedDate && isCompleted) {
                streak++
                expectedDate = expectedDate.minusDays(1)
            } else {
                break
            }
        }

        return DailyStatus(
            today = today,
            lastPlayedDate = newest?.date,
            isLastCompleted = newest?.isCompleted == true,
            streak = streak
        )
    }

    fun timeUntilNextDaily(status: DailyStatus, now: ZonedDateTime): Duration {
        val nextDailyDate = (status.lastPlayedDate ?: status.today).plusDays(1)
        return Duration.between(now, nextDailyDate.atStartOfDay(now.zone))
    }

    fun timeUntilNextDay(now: ZonedDateTime): Duration {
        val tomorrow = now.toLocalDate().plusDays(1)
        return Duration.between(now, tomorrow.atStartOfDay(now.zone))
    }
}
