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
import com.helddertierwelt.mentalmath.data.entity.GameRecord
import com.helddertierwelt.mentalmath.data.entity.MathProblem
import com.helddertierwelt.mentalmath.data.repository.GameRecordRepository
import com.helddertierwelt.mentalmath.data.repository.MathProblemRepository
import com.helddertierwelt.mentalmath.domain.game.GameLimits
import com.helddertierwelt.mentalmath.domain.game.GameState
import com.helddertierwelt.mentalmath.domain.game.MemoryPhase
import com.helddertierwelt.mentalmath.domain.game.ProblemStatus
import com.helddertierwelt.mentalmath.domain.game.SolvedProblem
import com.helddertierwelt.mentalmath.domain.game.countProblems
import com.helddertierwelt.mentalmath.data.entity.toGameConfig
import com.helddertierwelt.mentalmath.domain.settings.SettingsState
import com.helddertierwelt.mentalmath.domain.settings.enums.GameMode
import com.helddertierwelt.mentalmath.fake.FakeGameRecordDao
import com.helddertierwelt.mentalmath.fake.FakeMathProblemDao
import com.helddertierwelt.mentalmath.testutil.FakeLifecycleOwner
import com.helddertierwelt.mentalmath.testutil.MainDispatcherRule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class GameViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val scheduler get() = mainDispatcherRule.testDispatcher.scheduler

    private val additionProblems = (1..9).flatMap { a ->
        (1..a).map { b -> MathProblem(operand1 = a, operand2 = b, difficulty = 1) }
    }
    private val gameRecordDao = FakeGameRecordDao()
    private val savedStateHandle = SavedStateHandle()

    private var viewModel = createViewModel(savedStateHandle = savedStateHandle)
    private val state: GameState get() = viewModel.gameState.value

    @Test
    fun `correct answer is counted as correct`() = runGameTest {
        startGame(GameMode.PROBLEMS)

        answerCorrectly()

        assertEquals(1, state.correctAnswers)
        assertEquals(ProblemStatus.CORRECT, state.solvedProblems.single().status)
    }

    @Test
    fun `wrong answer is counted as incorrect`() = runGameTest {
        startGame(GameMode.PROBLEMS)

        answerWrong()

        assertEquals(1, state.wrongAnswers)
        assertEquals(ProblemStatus.INCORRECT, state.solvedProblems.single().status)
    }

    @Test
    fun `empty answer is counted as skipped`() = runGameTest {
        startGame(GameMode.PROBLEMS)

        skipProblem()

        assertEquals(1, state.skippedAnswers)
        assertEquals(ProblemStatus.SKIPPED, state.solvedProblems.single().status)
    }

    @Test
    fun `the same problem never appears twice in a row`() = runGameTest {
        val twoProblems = listOf(
            MathProblem(operand1 = 2, operand2 = 1, difficulty = 1),
            MathProblem(operand1 = 3, operand2 = 1, difficulty = 1)
        )
        viewModel = createViewModel(problems = twoProblems)
        startGame(GameMode.PROBLEMS, limit = 5)

        repeat(50) { answerCorrectly() }

        state.solvedProblems.zipWithNext().forEach { (previous, next) ->
            assertNotEquals(previous.sortedOperands(), next.sortedOperands())
        }
    }

    @Test
    fun `problems mode ends after ten problems per limit`() = runGameTest {
        startGame(GameMode.PROBLEMS, limit = 1)

        repeat(9) { answerCorrectly() }
        assertTrue(state.isGameStarted)

        answerCorrectly()
        assertFalse(state.isGameStarted)
    }

    @Test
    fun `finished game is saved as game record`() = runGameTest {
        startGame(GameMode.PROBLEMS, limit = 1)

        repeat(7) { answerCorrectly() }
        repeat(3) { answerWrong() }

        val record = gameRecordDao.records.single()
        assertEquals(10, record.totalAnswers)
        assertEquals(7, record.correctAnswers)
        assertEquals(state.solvedProblems, record.solvedProblems)
    }

    @Test
    fun `timed mode ends after its time limit`() = runGameTest {
        startGame(GameMode.TIMED, limit = 1)

        advanceTime(59.seconds)
        assertTrue(state.isGameStarted)

        advanceTime(1.seconds)
        assertFalse(state.isGameStarted)
    }

    @Test
    fun `answering after the game has ended does not save it again`() = runGameTest {
        startGame(GameMode.TIMED, limit = 1)
        advanceTime(1.minutes)

        answerCorrectly()

        val record = gameRecordDao.records.single()
        assertEquals(0, record.totalAnswers)
        assertEquals(0, state.totalAnswers)
    }

    @Test
    fun `survival - running out of time costs a life`() = runGameTest {
        startGame(GameMode.SURVIVAL, limit = 1)

        advanceTime(20.seconds)

        assertEquals(2, state.lives)
        assertEquals(ProblemStatus.TIMEOUT, state.solvedProblems.single().status)
    }

    @Test
    fun `survival - wrong answer costs a life`() = runGameTest {
        startGame(GameMode.SURVIVAL)

        answerWrong()

        assertEquals(2, state.lives)
    }

    @Test
    fun `survival - game ends when all lives are lost`() = runGameTest {
        startGame(GameMode.SURVIVAL)

        repeat(3) { answerWrong() }

        assertEquals(0, state.lives)
        assertFalse(state.isGameStarted)
    }

    @Test
    fun `survival - answering resets the problem timer`() = runGameTest {
        startGame(GameMode.SURVIVAL, limit = 1)

        advanceTime(15.seconds)
        answerCorrectly()
        advanceTime(15.seconds)

        assertEquals(3, state.lives)
    }

    @Test
    fun `survival - time limit shrinks after every five answers`() = runGameTest {
        startGame(GameMode.SURVIVAL, limit = 1)

        repeat(5) { answerCorrectly() }
        advanceTime(18.seconds)

        assertEquals(2, state.lives)
    }

    @Test
    fun `survival - slow game gets a smaller time bonus`() = runGameTest {
        startGame(GameMode.SURVIVAL, limit = 5)

        repeat(2) {
            advanceTime(50.seconds)
            answerCorrectly()
        }
        repeat(3) { answerWrong() }

        val record = gameRecordDao.records.single()
        assertEquals(5, record.totalAnswers)
        assertEquals(27.98f, record.score, 0.03f)
    }

    @Test
    fun `time in the background is not counted`() = runGameTest {
        startGame(GameMode.TIMED, limit = 1)

        leaveApp()
        advanceTime(5.minutes)
        returnToApp()
        advanceTime(1.seconds)

        assertTrue(state.isGameStarted)
        assertTrue(state.activeTime.milliseconds < 2.seconds)
    }

    @Test
    fun `survival timer does not run in the background`() = runGameTest {
        startGame(GameMode.SURVIVAL, limit = 1)

        leaveApp()
        advanceTime(1.minutes)
        returnToApp()
        advanceTime(1.seconds)

        assertEquals(3, state.lives)
    }

    @Test
    fun `survival timer continues where it stopped after the background`() = runGameTest {
        startGame(GameMode.SURVIVAL, limit = 1)
        advanceTime(15.seconds)

        leaveApp()
        advanceTime(1.minutes)
        returnToApp()

        advanceTime(4.seconds)
        assertEquals(3, state.lives)

        advanceTime(1.seconds)
        assertEquals(2, state.lives)
    }

    @Test
    fun `problems still follow the seed after the app was killed in the background`() = runGameTest {
        val uninterruptedProblems = solveTenProblems(seed = 7)

        viewModel = createViewModel(savedStateHandle = savedStateHandle)
        startGame(GameMode.PROBLEMS, limit = 1, seed = 7)
        repeat(5) { answerCorrectly() }
        leaveApp()
        restoreAfterAppWasKilled()
        returnToApp()
        repeat(5) { answerCorrectly() }

        assertEquals(uninterruptedProblems, state.solvedProblems)
    }

    @Test
    fun `game is restored after the app was killed in the background`() = runGameTest {
        startGame(GameMode.PROBLEMS)
        repeat(3) { answerCorrectly() }
        leaveApp()
        val stateBeforeKill = state

        restoreAfterAppWasKilled()

        assertEquals(stateBeforeKill, state)
    }

    @Test
    fun `timer keeps running after the app was restored`() = runGameTest {
        startGame(GameMode.TIMED, limit = 1)
        leaveApp()

        restoreAfterAppWasKilled()
        returnToApp()
        advanceTime(1.minutes)

        assertFalse(state.isGameStarted)
    }

    @Test
    fun `closing the app during a game keeps it as cancelled game`() = runGameTest {
        startGame(GameMode.PROBLEMS)
        repeat(3) { answerCorrectly() }

        closeApp()

        val record = gameRecordDao.records.single()
        assertFalse(state.isGameStarted)
        assertEquals(42L, record.seed)
        assertEquals(0f, record.score)
    }

    @Test
    fun `started game is saved even if the app is gone without closing it`() = runGameTest {
        startGame(GameMode.PROBLEMS)
        answerCorrectly()

        viewModel.viewModelScope.cancel()
        scheduler.runCurrent()

        val record = gameRecordDao.records.single()
        assertEquals(42L, record.seed)
        assertEquals(0f, record.score)
    }

    @Test
    fun `finished game replaces its started record also after the app was killed`() = runGameTest {
        startGame(GameMode.PROBLEMS, limit = 1)
        repeat(5) { answerCorrectly() }
        leaveApp()

        restoreAfterAppWasKilled()
        returnToApp()
        repeat(5) { answerCorrectly() }

        val record = gameRecordDao.records.single()
        assertEquals(10, record.totalAnswers)
        assertTrue(record.score > 0f)
    }

    @Test
    fun `same seed produces the same problems`() = runGameTest {
        val firstProblems = solveTenProblems(seed = 7)

        viewModel = createViewModel()
        val secondProblems = solveTenProblems(seed = 7)

        assertEquals(firstProblems, secondProblems)
    }

    @Test
    fun `different seeds produce different problems`() = runGameTest {
        val firstProblems = solveTenProblems(seed = 7)

        viewModel = createViewModel()
        val secondProblems = solveTenProblems(seed = 8)

        assertNotEquals(firstProblems, secondProblems)
    }

    @Test
    fun `going to the background does not change the problems`() = runGameTest {
        val uninterruptedProblems = solveTenProblems(seed = 7)

        viewModel = createViewModel()
        startGame(GameMode.PROBLEMS, limit = 1, seed = 7)
        repeat(5) { answerCorrectly() }
        leaveApp()
        advanceTime(1.minutes)
        returnToApp()
        repeat(5) { answerCorrectly() }

        assertEquals(uninterruptedProblems, state.solvedProblems)
    }

    @Test
    fun `link game replays the problems of the shared game`() = runGameTest {
        val sharedProblems = solveTenProblems(seed = 7)
        val sharedGame = gameRecordDao.records.single()

        viewModel = createViewModel()
        startLinkGame(sharedGame)
        repeat(10) { answerCorrectly() }

        assertEquals(sharedProblems, state.solvedProblems)
    }

    @Test
    fun `resetting the app clears the game and the records`() = runGameTest {
        solveTenProblems(seed = 7)

        viewModel.resetGameData()
        scheduler.runCurrent()

        val record = gameRecordDao.records.single()
        assertEquals(GameState(), state)
        assertEquals(0, record.totalAnswers)
        assertEquals(emptyList<SolvedProblem>(), record.solvedProblems)
    }

    @Test
    fun `training keeps the problem after a wrong answer while retries are left`() = runGameTest {
        startGame(GameMode.TRAINING, limit = 2)
        val problem = currentProblem()

        answerWrong()

        assertEquals(problem, currentProblem())
        assertEquals("", state.input)
        assertEquals(1, state.attemptsOnCurrentProblem)
        assertEquals(0, state.completedProblems)
        assertEquals(1, state.solvedProblems.size)
        assertFalse(state.isShowingSolution)
    }

    @Test
    fun `training continues with a new problem after a correct answer`() = runGameTest {
        startGame(GameMode.TRAINING, limit = 2)
        val problem = currentProblem()

        answerWrong()
        answerCorrectly()

        assertNotEquals(problem, currentProblem())
        assertEquals(0, state.attemptsOnCurrentProblem)
        assertEquals(1, state.completedProblems)
        assertEquals(2, state.solvedProblems.size)
    }

    @Test
    fun `training shows the solution when the retries are used up`() = runGameTest {
        startGame(GameMode.TRAINING, limit = 2)

        answerWrong()
        val lastInput = state.operand1 + state.operand2 + 1
        answerWrong()

        assertTrue(state.isShowingSolution)
        assertEquals(lastInput.toString(), state.input)
        assertEquals(ProblemStatus.INCORRECT, state.problemStatus)
        assertEquals(1, state.completedProblems)
    }

    @Test
    fun `training without retries shows the solution after every wrong answer`() = runGameTest {
        startGame(GameMode.TRAINING, limit = 1)

        answerWrong()

        assertTrue(state.isShowingSolution)
    }

    @Test
    fun `training with unlimited retries never shows the solution after a wrong answer`() = runGameTest {
        startGame(GameMode.TRAINING, limit = 5)
        val problem = currentProblem()

        repeat(20) { answerWrong() }

        assertFalse(state.isShowingSolution)
        assertEquals(problem, currentProblem())
        assertEquals(20, state.solvedProblems.size)
        assertEquals(0, state.completedProblems)
    }

    @Test
    fun `training shows the solution after a skip`() = runGameTest {
        startGame(GameMode.TRAINING, limit = 5)

        answerWrong()
        skipProblem()

        assertTrue(state.isShowingSolution)
        assertEquals(1, state.completedProblems)
    }

    @Test
    fun `enter during the solution shows a new problem without recording an answer`() = runGameTest {
        startGame(GameMode.TRAINING, limit = 1)
        val problem = currentProblem()
        answerWrong()

        skipProblem()

        assertFalse(state.isShowingSolution)
        assertNotEquals(problem, currentProblem())
        assertEquals("", state.input)
        assertEquals(1, state.solvedProblems.size)
        assertEquals(1, state.completedProblems)
    }

    @Test
    fun `input is ignored during the solution`() = runGameTest {
        startGame(GameMode.TRAINING, limit = 1)
        answerWrong()
        val input = state.input

        viewModel.addLastDigit(5)
        viewModel.addFirstDigit(5)
        viewModel.removeLastDigit()
        viewModel.removeFirstDigit()

        assertEquals(input, state.input)
    }

    @Test
    fun `enter is locked shortly after the solution appears`() = runGameTest {
        startGame(GameMode.TRAINING, limit = 1)

        viewModel.onEnter()
        assertTrue(viewModel.disableEnterButton.value)

        waitForNextProblem()
        assertFalse(viewModel.disableEnterButton.value)
    }

    @Test
    fun `time stands still during the solution even after leaving the app`() = runGameTest {
        startGame(GameMode.TRAINING, limit = 1)
        answerWrong()
        val activeTime = state.activeTime

        advanceTime(10.seconds)
        leaveApp()
        advanceTime(5.seconds)
        returnToApp()
        advanceTime(5.seconds)
        assertEquals(activeTime, state.activeTime)

        skipProblem()
        advanceTime(3.seconds)
        assertTrue(state.activeTime in (activeTime + 3_000)..(activeTime + 3_500))
    }

    @Test
    fun `the solution survives the app being killed`() = runGameTest {
        startGame(GameMode.TRAINING, limit = 1)
        answerWrong()
        val activeTime = state.activeTime

        leaveApp()
        restoreAfterAppWasKilled()
        returnToApp()
        advanceTime(5.seconds)

        assertTrue(state.isShowingSolution)
        assertEquals(activeTime, state.activeTime)

        skipProblem()
        assertFalse(state.isShowingSolution)
    }

    @Test
    fun `training ends after the maximum number of completed problems`() = runGameTest {
        startGame(GameMode.TRAINING, limit = 5)

        repeat(GameLimits.TRAINING_MAX_PROBLEMS - 1) { answerCorrectly() }
        assertTrue(state.isGameStarted)

        answerCorrectly()
        assertFalse(state.isGameStarted)
    }

    @Test
    fun `retries do not count towards the end of the training`() = runGameTest {
        startGame(GameMode.TRAINING, limit = 5)

        repeat(GameLimits.TRAINING_MAX_PROBLEMS + 1) { answerWrong() }

        assertTrue(state.isGameStarted)
    }

    @Test
    fun `training ends without a solution when the last problem is answered wrong`() = runGameTest {
        startGame(GameMode.TRAINING, limit = 1)

        repeat(GameLimits.TRAINING_MAX_PROBLEMS - 1) { answerCorrectly() }
        answerWrong()

        assertFalse(state.isGameStarted)
        assertFalse(state.isShowingSolution)
    }

    @Test
    fun `ended training is saved with its accuracy as score`() = runGameTest {
        startGame(GameMode.TRAINING, limit = 3)
        answerCorrectly()
        answerWrong()

        viewModel.endGame()
        scheduler.runCurrent()

        val record = gameRecordDao.records.single()
        assertEquals(2, record.totalAnswers)
        assertEquals(1, record.correctAnswers)
        assertEquals(50f, record.score)
        assertEquals(state.solvedProblems, record.solvedProblems)
    }

    @Test
    fun `cancelled training keeps its record without answers`() = runGameTest {
        startGame(GameMode.TRAINING, limit = 3)
        answerCorrectly()

        viewModel.cancelGame()
        scheduler.runCurrent()

        assertEquals(0, gameRecordDao.records.single().totalAnswers)
    }

    @Test
    fun `game cancelled before the first answer is not saved`() = runGameTest {
        startGame(GameMode.PROBLEMS, limit = 1)

        viewModel.cancelGame()
        scheduler.runCurrent()

        assertTrue(gameRecordDao.records.isEmpty())
    }

    @Test
    fun `game cancelled after a skipped problem is saved`() = runGameTest {
        startGame(GameMode.PROBLEMS, limit = 1)
        skipProblem()

        viewModel.cancelGame()
        scheduler.runCurrent()

        assertEquals(1, gameRecordDao.records.size)
    }

    @Test
    fun `completed problems match the problems counted from the answers`() = runGameTest {
        startGame(GameMode.TRAINING, limit = 3)

        answerWrong()
        answerCorrectly()
        answerWrong()
        answerWrong()
        answerWrong()
        skipProblem()
        answerCorrectly()
        answerWrong()
        skipProblem()
        skipProblem()
        answerWrong()

        assertEquals(4, state.completedProblems)
        assertEquals(state.completedProblems, countProblems(state.solvedProblems, state.modeLimit))
    }

    @Test
    fun `retries do not change the order of the problems`() = runGameTest {
        startGame(GameMode.TRAINING, limit = 5, seed = 7)
        repeat(10) { answerCorrectly() }
        val withoutRetries = state.solvedProblems

        startGame(GameMode.TRAINING, limit = 5, seed = 7)
        repeat(10) {
            answerWrong()
            answerCorrectly()
        }

        assertEquals(withoutRetries, state.solvedProblems.filter { it.status == ProblemStatus.CORRECT })
    }

    // the problems have one digit per operand, a limit of 1 gives 500 ms per operand
    // the problem appears 80 ms after the start, startGame() returns after 250 ms

    @Test
    fun `memory - shows the first operand, then the second, each with its own time, then hides both`() = runGameTest {
        startGame(GameMode.MEMORY, limit = 1)
        assertEquals(MemoryPhase.FIRST_OPERAND, state.memoryPhase)

        advanceTime(400.milliseconds)
        assertEquals(MemoryPhase.SECOND_OPERAND, state.memoryPhase)

        advanceTime(400.milliseconds)
        assertEquals(MemoryPhase.SECOND_OPERAND, state.memoryPhase)

        advanceTime(100.milliseconds)
        assertEquals(MemoryPhase.HIDDEN, state.memoryPhase)
    }

    @Test
    fun `memory - time to memorize grows with the limit`() = runGameTest {
        startGame(GameMode.MEMORY, limit = 3)

        advanceTime(1.seconds)
        assertEquals(MemoryPhase.FIRST_OPERAND, state.memoryPhase)

        advanceTime(500.milliseconds)
        assertEquals(MemoryPhase.SECOND_OPERAND, state.memoryPhase)
    }

    @Test
    fun `memory - digits and backspace are ignored during the first operand`() = runGameTest {
        startGame(GameMode.MEMORY)

        viewModel.addLastDigit(5)
        viewModel.addFirstDigit(5)
        viewModel.removeLastDigit()
        viewModel.removeFirstDigit()

        assertEquals("", state.input)
        assertEquals(MemoryPhase.FIRST_OPERAND, state.memoryPhase)
    }

    @Test
    fun `memory - enter during the first operand shows the second without an answer`() = runGameTest {
        startGame(GameMode.MEMORY)

        viewModel.onEnter()

        assertEquals(MemoryPhase.SECOND_OPERAND, state.memoryPhase)
        assertEquals(0, state.totalAnswers)
        assertEquals(3, state.lives)
    }

    @Test
    fun `memory - enter is locked after the second operand appears by enter`() = runGameTest {
        startGame(GameMode.MEMORY)

        viewModel.onEnter()
        assertTrue(viewModel.disableEnterButton.value)

        advanceTime(250.milliseconds)
        assertFalse(viewModel.disableEnterButton.value)
    }

    @Test
    fun `memory - enter is locked after the second operand appears by itself`() = runGameTest {
        startGame(GameMode.MEMORY, limit = 1)
        assertFalse(viewModel.disableEnterButton.value)

        advanceTime(400.milliseconds)
        assertEquals(MemoryPhase.SECOND_OPERAND, state.memoryPhase)
        assertTrue(viewModel.disableEnterButton.value)

        advanceTime(250.milliseconds)
        assertFalse(viewModel.disableEnterButton.value)
    }

    @Test
    fun `memory - a digit during the second operand hides it and is entered`() = runGameTest {
        startGame(GameMode.MEMORY)
        viewModel.onEnter()

        viewModel.addLastDigit(3)
        assertEquals("3", state.input)
        assertEquals(MemoryPhase.HIDDEN, state.memoryPhase)

        viewModel.removeLastDigit()
        assertEquals("", state.input)
        assertEquals(MemoryPhase.HIDDEN, state.memoryPhase)
    }

    @Test
    fun `memory - skipping the second operand costs a life and keeps it visible until the next problem`() = runGameTest {
        startGame(GameMode.MEMORY)
        viewModel.onEnter()

        viewModel.onEnter()
        assertEquals(2, state.lives)
        assertEquals(ProblemStatus.SKIPPED, state.solvedProblems.single().status)
        assertEquals(MemoryPhase.SECOND_OPERAND, state.memoryPhase)

        waitForNextProblem()
        assertEquals(MemoryPhase.FIRST_OPERAND, state.memoryPhase)
    }

    @Test
    fun `memory - next problem starts with the first operand again`() = runGameTest {
        startGame(GameMode.MEMORY)

        viewModel.onEnter()
        answerCorrectly()

        assertEquals(1, state.correctAnswers)
        assertEquals(MemoryPhase.FIRST_OPERAND, state.memoryPhase)
    }

    @Test
    fun `memory - answering has no time limit`() = runGameTest {
        startGame(GameMode.MEMORY)

        advanceTime(5.minutes)
        assertTrue(state.isGameStarted)
        assertEquals(3, state.lives)
        assertEquals(MemoryPhase.HIDDEN, state.memoryPhase)

        answerCorrectly()
        assertEquals(1, state.correctAnswers)
    }

    @Test
    fun `memory - time to memorize stands still in the background and continues in the same phase`() = runGameTest {
        startGame(GameMode.MEMORY, limit = 1)

        leaveApp()
        advanceTime(1.minutes)
        returnToApp()

        advanceTime(200.milliseconds)
        assertEquals(MemoryPhase.FIRST_OPERAND, state.memoryPhase)

        advanceTime(200.milliseconds)
        assertEquals(MemoryPhase.SECOND_OPERAND, state.memoryPhase)
    }

    @Test
    fun `memory - a problem that appears in the background gets its full time afterwards`() = runGameTest {
        startGame(GameMode.MEMORY, limit = 1)
        viewModel.onEnter()
        viewModel.addLastDigit(1)
        viewModel.onEnter()

        leaveApp()
        advanceTime(1.minutes)
        assertEquals(MemoryPhase.FIRST_OPERAND, state.memoryPhase)
        returnToApp()

        advanceTime(400.milliseconds)
        assertEquals(MemoryPhase.FIRST_OPERAND, state.memoryPhase)

        advanceTime(200.milliseconds)
        assertEquals(MemoryPhase.SECOND_OPERAND, state.memoryPhase)
    }

    @Test
    fun `memory - the phase survives the app being killed`() = runGameTest {
        startGame(GameMode.MEMORY, limit = 5)
        viewModel.onEnter()

        leaveApp()
        restoreAfterAppWasKilled()
        returnToApp()
        advanceTime(1.seconds)

        assertEquals(MemoryPhase.SECOND_OPERAND, state.memoryPhase)
    }

    @Test
    fun `memory - game ends after three mistakes`() = runGameTest {
        startGame(GameMode.MEMORY)

        repeat(2) {
            viewModel.onEnter()
            answerWrong()
        }
        assertTrue(state.isGameStarted)

        viewModel.onEnter()
        answerWrong()
        assertFalse(state.isGameStarted)
    }

    @Test
    fun `memory - game ends after 100 answers`() = runGameTest {
        startGame(GameMode.MEMORY)

        repeat(99) {
            viewModel.onEnter()
            answerCorrectly()
        }
        assertTrue(state.isGameStarted)

        viewModel.onEnter()
        answerCorrectly()
        assertFalse(state.isGameStarted)
        assertEquals(3, state.lives)
    }

    @Test
    fun `memory - fast game gets almost the full time bonus`() = runGameTest {
        startGame(GameMode.MEMORY)

        repeat(2) {
            viewModel.onEnter()
            answerCorrectly()
        }
        repeat(3) {
            viewModel.onEnter()
            answerWrong()
        }

        assertEquals(29.95f, gameRecordDao.records.single().score, 0.04f)
    }

    @Test
    fun `memory - score without a correct answer is zero`() = runGameTest {
        startGame(GameMode.MEMORY)

        repeat(3) {
            viewModel.onEnter()
            answerWrong()
        }

        assertEquals(0f, gameRecordDao.records.single().score)
    }

    private fun runGameTest(testBody: () -> Unit) = runTest {
        testBody()
        // the game timer loops endlessly, runTest would wait for it forever
        viewModel.viewModelScope.cancel()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun createViewModel(
        problems: List<MathProblem> = additionProblems,
        savedStateHandle: SavedStateHandle = SavedStateHandle()
    ): GameViewModel {
        val problemDao = FakeMathProblemDao(problems)
        return GameViewModel(
            mathProblemRepository = MathProblemRepository(problemDao, problemDao, problemDao, problemDao),
            gameRecordRepository = GameRecordRepository(gameRecordDao),
            feedbackPlayer = {},
            timeProvider = { scheduler.currentTime },
            savedStateHandle = savedStateHandle,
            applicationScope = CoroutineScope(mainDispatcherRule.testDispatcher)
        )
    }

    private fun startGame(gameMode: GameMode, limit: Int = 1, seed: Long = 42) {
        val settings = SettingsState(
            gameMode = gameMode,
            limit = limit,
            isAdditionEnabled = true,
            additionRange = 1..1
        )
        viewModel.startGame(requireNotNull(settings.toGameConfig(seed)), settings)
        waitForNextProblem()
    }

    private fun startLinkGame(sharedGame: GameRecord) {
        viewModel.startGame(sharedGame.toGameConfig(), SettingsState(), isLinkGame = true)
        waitForNextProblem()
    }

    private fun solveTenProblems(seed: Long): List<SolvedProblem> {
        startGame(GameMode.PROBLEMS, limit = 1, seed = seed)
        repeat(10) { answerCorrectly() }
        return state.solvedProblems
    }

    private fun answerCorrectly() = answer(state.operand1 + state.operand2)

    private fun answerWrong() = answer(state.operand1 + state.operand2 + 1)

    private fun answer(result: Int) {
        result.toString().forEach { digit -> viewModel.addLastDigit(digit.digitToInt()) }
        viewModel.onEnter()
        waitForNextProblem()
    }

    private fun skipProblem() {
        viewModel.onEnter()
        waitForNextProblem()
    }

    private fun leaveApp() = viewModel.onPause(FakeLifecycleOwner)

    private fun returnToApp() = viewModel.onResume(FakeLifecycleOwner)

    private fun closeApp() {
        viewModel.onDestroy(FakeLifecycleOwner)
        scheduler.runCurrent()
    }

    private fun restoreAfterAppWasKilled() {
        viewModel.viewModelScope.cancel()
        viewModel = createViewModel(savedStateHandle = savedStateHandle)
    }

    private fun waitForNextProblem() = advanceTime(250.milliseconds)

    private fun advanceTime(duration: Duration) {
        scheduler.advanceTimeBy(duration)
        scheduler.runCurrent()
    }

    private fun SolvedProblem.sortedOperands() = listOf(operand1, operand2).sorted()

    private fun currentProblem() = listOf(state.operand1, state.operand2).sorted()
}
