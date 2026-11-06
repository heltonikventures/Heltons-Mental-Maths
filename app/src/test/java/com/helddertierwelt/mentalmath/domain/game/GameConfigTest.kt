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

import com.helddertierwelt.mentalmath.data.entity.GameRecord
import com.helddertierwelt.mentalmath.data.entity.toGameConfig
import com.helddertierwelt.mentalmath.data.entity.toGameRecord
import com.helddertierwelt.mentalmath.domain.settings.SettingsState
import com.helddertierwelt.mentalmath.domain.settings.enums.GameMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameConfigTest {

    @Test
    fun `random game is never a training`() {
        repeat(200) {
            assertNotEquals(GameMode.TRAINING, randomGameConfig().gameMode)
        }
    }

    @Test
    fun `random game can be a memory game`() {
        assertTrue(List(200) { randomGameConfig().gameMode }.contains(GameMode.MEMORY))
    }

    @Test
    fun `settings without an enabled operation give no game`() {
        val settings = SettingsState(isAdditionEnabled = false, isSubtractionEnabled = false)

        assertNull(settings.toGameConfig(seed = 42))
    }

    @Test
    fun `settings give a game with only the enabled operations`() {
        val settings = SettingsState(
            gameMode = GameMode.SURVIVAL,
            limit = 3,
            isAdditionEnabled = true,
            additionRange = 2..7,
            isDivisionEnabled = true,
            divisionRange = 4..9,
            multiplicationRange = 1..5
        )

        val config = settings.toGameConfig(seed = 42)

        val expected = GameConfig(
            gameMode = GameMode.SURVIVAL,
            modeLimit = 3,
            operatorRanges = mapOf(Operation.ADDITION to 2..7, Operation.DIVISION to 4..9),
            seed = 42
        )
        assertEquals(expected, config)
    }

    @Test
    fun `game survives the way into the database and back`() {
        val config = GameConfig(
            gameMode = GameMode.TIMED,
            modeLimit = 5,
            operatorRanges = mapOf(Operation.SUBTRACTION to 1..8, Operation.MULTIPLICATION to 3..6),
            seed = 1234567890123456789L
        )

        assertEquals(config, config.toGameRecord().toGameConfig())
    }

    @Test
    fun `disabled operations are stored as 0 to 0`() {
        val record = GameConfig(
            gameMode = GameMode.PROBLEMS,
            modeLimit = 1,
            operatorRanges = mapOf(Operation.ADDITION to 1..2),
            seed = 42
        ).toGameRecord()

        assertEquals(1, record.additionRangeStart)
        assertEquals(2, record.additionRangeEnd)
        assertEquals(0, record.subtractionRangeStart)
        assertEquals(0, record.subtractionRangeEnd)
        assertEquals(0, record.divisionRangeEnd)
    }

    @Test
    fun `a range starting at 0 counts as disabled`() {
        val record = GameRecord(additionRangeStart = 0, additionRangeEnd = 5, subtractionRangeStart = 2, subtractionRangeEnd = 3)

        assertEquals(mapOf(Operation.SUBTRACTION to 2..3), record.toGameConfig().operatorRanges)
    }

    @Test
    fun `operations keep a fixed order so the same seed gives the same problems`() {
        val record = GameRecord(divisionRangeStart = 1, divisionRangeEnd = 2, additionRangeStart = 3, additionRangeEnd = 4)

        assertEquals(listOf(Operation.ADDITION, Operation.DIVISION), record.toGameConfig().operatorRanges.keys.toList())
    }

    @Test
    fun `random games are always playable`() {
        repeat(200) {
            val config = randomGameConfig(seed = 42)

            assertTrue(config.modeLimit in 1..5)
            assertTrue(config.operatorRanges.isNotEmpty())
            config.operatorRanges.values.forEach { range ->
                assertTrue(range.first in 1..9 && range.last in 1..9 && range.first <= range.last)
            }
        }
    }

    @Test
    fun `new seeds are never negative`() {
        repeat(200) {
            assertTrue(newSeed() >= 0)
        }
    }
}
