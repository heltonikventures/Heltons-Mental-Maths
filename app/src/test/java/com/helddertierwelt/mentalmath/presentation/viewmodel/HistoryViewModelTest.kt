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

import com.helddertierwelt.mentalmath.data.repository.GameRecordRepository
import com.helddertierwelt.mentalmath.domain.game.Operation
import com.helddertierwelt.mentalmath.domain.settings.enums.GameMode
import com.helddertierwelt.mentalmath.fake.FakeGameRecordDao
import com.helddertierwelt.mentalmath.testutil.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class HistoryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val viewModel = HistoryViewModel(
        gameRecordRepository = GameRecordRepository(FakeGameRecordDao()),
        feedbackPlayer = {}
    )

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
        assertEquals(emptySet<Operation>(), viewModel.operationFilter.value)
    }

    @Test
    fun `first operation click selects only this operation`() {
        viewModel.toggleOperationFilter(Operation.ADDITION)

        assertEquals(setOf(Operation.ADDITION), viewModel.operationFilter.value)
    }

    @Test
    fun `further clicks add and remove operations`() {
        viewModel.toggleOperationFilter(Operation.ADDITION)
        viewModel.toggleOperationFilter(Operation.MULTIPLICATION)

        assertEquals(setOf(Operation.ADDITION, Operation.MULTIPLICATION), viewModel.operationFilter.value)

        viewModel.toggleOperationFilter(Operation.ADDITION)

        assertEquals(setOf(Operation.MULTIPLICATION), viewModel.operationFilter.value)
    }

    @Test
    fun `removing the last operation returns to no filter`() {
        viewModel.toggleOperationFilter(Operation.DIVISION)
        viewModel.toggleOperationFilter(Operation.DIVISION)

        assertEquals(emptySet<Operation>(), viewModel.operationFilter.value)
    }

    @Test
    fun `reset clears mode and operation filter`() {
        viewModel.selectNextModeFilter()
        viewModel.toggleOperationFilter(Operation.SUBTRACTION)

        viewModel.resetHistory()

        assertNull(viewModel.modeFilter.value)
        assertEquals(emptySet<Operation>(), viewModel.operationFilter.value)
    }
}
