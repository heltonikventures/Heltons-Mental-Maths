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

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.helddertierwelt.mentalmath.data.entity.MathProblem
import com.helddertierwelt.mentalmath.data.repository.GameRecordRepository
import com.helddertierwelt.mentalmath.data.repository.MathProblemRepository
import com.helddertierwelt.mentalmath.domain.settings.SettingsState
import com.helddertierwelt.mentalmath.domain.settings.enums.GameMode
import com.helddertierwelt.mentalmath.fake.FakeGameRecordDao
import com.helddertierwelt.mentalmath.fake.FakeMathProblemDao
import com.helddertierwelt.mentalmath.testutil.MainDispatcherRule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.time.Duration.Companion.seconds

// like in the app: coroutines on Main start right away, the database answers later
@OptIn(ExperimentalCoroutinesApi::class)
class GameViewModelImmediateDispatcherTest {

    private val scheduler = TestCoroutineScheduler()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(UnconfinedTestDispatcher(scheduler))

    @Test
    fun `timer keeps running after the started game was saved`() = runTest(scheduler) {
        val problemDao = FakeMathProblemDao(listOf(MathProblem(operand1 = 2, operand2 = 1, difficulty = 1), MathProblem(operand1 = 3, operand2 = 1, difficulty = 1)))
        val viewModel = GameViewModel(
            mathProblemRepository = MathProblemRepository(problemDao, problemDao, problemDao, problemDao),
            gameRecordRepository = GameRecordRepository(FakeGameRecordDao()),
            feedbackPlayer = {},
            timeProvider = { scheduler.currentTime },
            savedStateHandle = SavedStateHandle(),
            applicationScope = CoroutineScope(StandardTestDispatcher(scheduler))
        )
        val settings = SettingsState(gameMode = GameMode.TIMED, limit = 1, isAdditionEnabled = true, additionRange = 1..1)

        viewModel.startGame(requireNotNull(settings.toGameConfig(seed = 42)), settings)
        scheduler.advanceTimeBy(2.seconds)
        scheduler.runCurrent()

        val state = viewModel.gameState.value
        assertTrue(state.isTimerRunning)
        assertTrue(state.activeTime >= 1_900)
        assertTrue(state.gameRecordId > 0)
        viewModel.viewModelScope.cancel()
    }
}
