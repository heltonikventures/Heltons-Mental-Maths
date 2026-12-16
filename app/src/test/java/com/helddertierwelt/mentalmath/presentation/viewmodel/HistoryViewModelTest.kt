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

package com.helddertierwelt.mentalmath.presentation.viewmodel

import com.helddertierwelt.mentalmath.data.entity.GameRecord
import com.helddertierwelt.mentalmath.data.repository.GameRecordRepository
import com.helddertierwelt.mentalmath.domain.game.Operation
import com.helddertierwelt.mentalmath.domain.settings.enums.GameMode
import com.helddertierwelt.mentalmath.fake.FakeGameRecordDao
import com.helddertierwelt.mentalmath.testutil.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class HistoryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val gameRecordDao = FakeGameRecordDao()

    private val viewModel = HistoryViewModel(
        gameRecordRepository = GameRecordRepository(gameRecordDao),
        feedbackPlayer = {}
    )

    private fun loadGames(vararg games: GameRecord) = runBlocking {
        games.forEach { gameRecordDao.insert(it) }
        viewModel.loadAllGames()
        withTimeout(5000) {
            viewModel.allGames.first { it.size == games.size }
        }
    }

    private fun additionGame(id: Int, start: Int, end: Int): GameRecord {
        return GameRecord(id = id, additionRangeStart = start, additionRangeEnd = end, score = 1f)
    }

    private fun game(id: Int, gameMode: GameMode = GameMode.TIMED, vararg ranges: Pair<Operation, IntRange>): GameRecord {
        val rangeMap = ranges.toMap()
        return GameRecord(
            id = id,
            gameMode = gameMode,
            additionRangeStart = rangeMap[Operation.ADDITION]?.first ?: 0,
            additionRangeEnd = rangeMap[Operation.ADDITION]?.last ?: 0,
            subtractionRangeStart = rangeMap[Operation.SUBTRACTION]?.first ?: 0,
            subtractionRangeEnd = rangeMap[Operation.SUBTRACTION]?.last ?: 0,
            multiplicationRangeStart = rangeMap[Operation.MULTIPLICATION]?.first ?: 0,
            multiplicationRangeEnd = rangeMap[Operation.MULTIPLICATION]?.last ?: 0,
            divisionRangeStart = rangeMap[Operation.DIVISION]?.first ?: 0,
            divisionRangeEnd = rangeMap[Operation.DIVISION]?.last ?: 0,
            score = 1f
        )
    }

    private fun filteredIds(): Set<Int> {
        return viewModel.filteredAndSortedGames().map { it.id }.toSet()
    }

    @Test
    fun `mode filter starts without a mode`() {
        assertNull(viewModel.modeFilter.value)
    }

    @Test
    fun `mode filter rotates through all modes and back to no mode`() {
        val expectedModes = listOf(
            GameMode.PROBLEMS,
            GameMode.TIMED,
            GameMode.SURVIVAL,
            GameMode.MEMORY,
            GameMode.TRAINING,
            null
        )

        for (expectedMode in expectedModes) {
            viewModel.selectNextModeFilter()
            assertEquals(expectedMode, viewModel.modeFilter.value)
        }
    }

    @Test
    fun `operation filter starts empty`() {
        assertEquals(emptyMap<Operation, IntRange?>(), viewModel.operationFilter.value)
    }

    @Test
    fun `first operation click selects only this operation`() {
        viewModel.toggleOperationFilter(Operation.ADDITION)

        assertEquals(mapOf(Operation.ADDITION to null), viewModel.operationFilter.value)
    }

    @Test
    fun `further clicks add and remove operations`() {
        viewModel.toggleOperationFilter(Operation.ADDITION)
        viewModel.toggleOperationFilter(Operation.MULTIPLICATION)

        assertEquals(mapOf(Operation.ADDITION to null, Operation.MULTIPLICATION to null), viewModel.operationFilter.value)

        viewModel.toggleOperationFilter(Operation.ADDITION)

        assertEquals(mapOf(Operation.MULTIPLICATION to null), viewModel.operationFilter.value)
    }

    @Test
    fun `removing the last operation returns to no filter`() {
        viewModel.toggleOperationFilter(Operation.DIVISION)
        viewModel.toggleOperationFilter(Operation.DIVISION)

        assertEquals(emptyMap<Operation, IntRange?>(), viewModel.operationFilter.value)
    }

    @Test
    fun `reset clears mode and operation filter`() {
        viewModel.selectNextModeFilter()
        viewModel.toggleOperationFilter(Operation.SUBTRACTION)

        viewModel.resetHistory()

        assertNull(viewModel.modeFilter.value)
        assertEquals(emptyMap<Operation, IntRange?>(), viewModel.operationFilter.value)
    }

    @Test
    fun `opening the range filter does not change the filter`() {
        viewModel.openRangeFilter(Operation.ADDITION)

        assertEquals(Operation.ADDITION, viewModel.rangeFilterOperation.value)
        assertEquals(emptyMap<Operation, IntRange?>(), viewModel.operationFilter.value)
    }

    @Test
    fun `confirming the range filter selects the operation with this range`() {
        viewModel.openRangeFilter(Operation.SUBTRACTION)
        viewModel.confirmRangeFilter(Operation.SUBTRACTION, 2..4)

        assertNull(viewModel.rangeFilterOperation.value)
        assertEquals(mapOf(Operation.SUBTRACTION to 2..4), viewModel.operationFilter.value)
    }

    @Test
    fun `cancelling the range filter keeps the previous filter`() {
        viewModel.toggleOperationFilter(Operation.ADDITION)
        viewModel.openRangeFilter(Operation.ADDITION)
        viewModel.cancelRangeFilter()

        assertNull(viewModel.rangeFilterOperation.value)
        assertEquals(mapOf(Operation.ADDITION to null), viewModel.operationFilter.value)
    }

    @Test
    fun `toggling an operation off and on forgets its range`() {
        viewModel.confirmRangeFilter(Operation.ADDITION, 3..5)
        viewModel.toggleOperationFilter(Operation.ADDITION)
        viewModel.toggleOperationFilter(Operation.ADDITION)

        assertEquals(mapOf(Operation.ADDITION to null), viewModel.operationFilter.value)
    }

    @Test
    fun `reset closes the range filter`() {
        viewModel.openRangeFilter(Operation.DIVISION)

        viewModel.resetHistory()

        assertNull(viewModel.rangeFilterOperation.value)
    }

    @Test
    fun `operation without range matches every range`() {
        loadGames(additionGame(1, 3, 5), additionGame(2, 1, 9))

        viewModel.toggleOperationFilter(Operation.ADDITION)

        assertEquals(setOf(1, 2), filteredIds())
    }

    @Test
    fun `range filter matches only the exact range`() {
        loadGames(
            additionGame(1, 2, 5),
            additionGame(2, 3, 4),
            additionGame(3, 1, 3),
            additionGame(4, 3, 3),
            additionGame(5, 1, 9),
        )

        viewModel.confirmRangeFilter(Operation.ADDITION, 2..5)
        assertEquals(setOf(1), filteredIds())

        viewModel.confirmRangeFilter(Operation.ADDITION, 3..3)
        assertEquals(setOf(4), filteredIds())

        viewModel.confirmRangeFilter(Operation.ADDITION, 1..9)
        assertEquals(setOf(5), filteredIds())
    }

    @Test
    fun `confirming a range keeps the other selected operations`() {
        viewModel.toggleOperationFilter(Operation.MULTIPLICATION)
        viewModel.confirmRangeFilter(Operation.ADDITION, 2..4)

        assertEquals(
            mapOf(Operation.MULTIPLICATION to null, Operation.ADDITION to 2..4),
            viewModel.operationFilter.value
        )
    }

    @Test
    fun `confirming again replaces the range`() {
        viewModel.confirmRangeFilter(Operation.DIVISION, 2..4)
        viewModel.confirmRangeFilter(Operation.DIVISION, 5..5)

        assertEquals(mapOf(Operation.DIVISION to 5..5), viewModel.operationFilter.value)
    }

    @Test
    fun `cancelling without a selected operation does not select it`() {
        viewModel.openRangeFilter(Operation.MULTIPLICATION)
        viewModel.cancelRangeFilter()

        assertEquals(emptyMap<Operation, IntRange?>(), viewModel.operationFilter.value)
    }

    @Test
    fun `every operation with a range must match exactly`() {
        loadGames(
            game(1, GameMode.TIMED, Operation.ADDITION to 2..4, Operation.MULTIPLICATION to 3..3),
            game(2, GameMode.TIMED, Operation.ADDITION to 2..4, Operation.MULTIPLICATION to 3..4),
            game(3, GameMode.TIMED, Operation.ADDITION to 1..4, Operation.MULTIPLICATION to 3..3),
        )

        viewModel.confirmRangeFilter(Operation.ADDITION, 2..4)
        viewModel.confirmRangeFilter(Operation.MULTIPLICATION, 3..3)

        assertEquals(setOf(1), filteredIds())
    }

    @Test
    fun `range and any range can be mixed`() {
        loadGames(
            game(1, GameMode.TIMED, Operation.ADDITION to 2..4, Operation.MULTIPLICATION to 3..3),
            game(2, GameMode.TIMED, Operation.ADDITION to 2..4, Operation.MULTIPLICATION to 1..9),
            game(3, GameMode.TIMED, Operation.ADDITION to 1..4, Operation.MULTIPLICATION to 3..3),
        )

        viewModel.confirmRangeFilter(Operation.ADDITION, 2..4)
        viewModel.toggleOperationFilter(Operation.MULTIPLICATION)

        assertEquals(setOf(1, 2), filteredIds())
    }

    @Test
    fun `matching range does not help when the operations differ`() {
        loadGames(
            game(1, GameMode.TIMED, Operation.ADDITION to 2..4),
            game(2, GameMode.TIMED, Operation.ADDITION to 2..4, Operation.SUBTRACTION to 1..2),
        )

        viewModel.confirmRangeFilter(Operation.ADDITION, 2..4)

        assertEquals(setOf(1), filteredIds())
    }

    @Test
    fun `range filter and mode filter work together`() {
        loadGames(
            game(1, GameMode.PROBLEMS, Operation.DIVISION to 3..5),
            game(2, GameMode.TIMED, Operation.DIVISION to 3..5),
            game(3, GameMode.PROBLEMS, Operation.DIVISION to 3..6),
        )

        viewModel.selectNextModeFilter()
        viewModel.confirmRangeFilter(Operation.DIVISION, 3..5)

        assertEquals(GameMode.PROBLEMS, viewModel.modeFilter.value)
        assertEquals(setOf(1), filteredIds())
    }

    @Test
    fun `removing the operation shows all games again`() {
        loadGames(
            game(1, GameMode.TIMED, Operation.ADDITION to 2..4),
            game(2, GameMode.TIMED, Operation.ADDITION to 5..6),
        )

        viewModel.confirmRangeFilter(Operation.ADDITION, 2..4)
        viewModel.toggleOperationFilter(Operation.ADDITION)

        assertEquals(setOf(1, 2), filteredIds())
    }
}
