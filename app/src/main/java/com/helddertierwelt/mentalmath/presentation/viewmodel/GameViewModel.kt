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

import android.app.Activity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.helddertierwelt.mentalmath.data.entity.GameRecord
import com.helddertierwelt.mentalmath.data.entity.MathProblem
import com.helddertierwelt.mentalmath.data.entity.toGameRecord
import com.helddertierwelt.mentalmath.data.module.ApplicationScope
import com.helddertierwelt.mentalmath.data.repository.GameRecordRepository
import com.helddertierwelt.mentalmath.data.repository.MathProblemRepository
import com.helddertierwelt.mentalmath.domain.feedback.FeedbackPlayer
import com.helddertierwelt.mentalmath.domain.feedback.FeedbackType
import com.helddertierwelt.mentalmath.domain.game.GameConfig
import com.helddertierwelt.mentalmath.domain.game.GameState
import com.helddertierwelt.mentalmath.domain.game.Operation
import com.helddertierwelt.mentalmath.domain.game.ProblemStatus
import com.helddertierwelt.mentalmath.domain.game.SolvedProblem
import com.helddertierwelt.mentalmath.domain.game.TRAINING_MAX_PROBLEMS
import com.helddertierwelt.mentalmath.domain.game.hasRetryLeft
import com.helddertierwelt.mentalmath.domain.game.toGameConfig
import com.helddertierwelt.mentalmath.domain.settings.SettingsState
import com.helddertierwelt.mentalmath.domain.settings.enums.FormMode
import com.helddertierwelt.mentalmath.domain.settings.enums.GameMode
import com.helddertierwelt.mentalmath.domain.settings.enums.InputDirectionMode
import com.helddertierwelt.mentalmath.domain.time.TimeProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class GameViewModel @Inject constructor(
    @ApplicationScope private val applicationScope: CoroutineScope,
    private val mathProblemRepository: MathProblemRepository,
    private val gameRecordRepository: GameRecordRepository,
    private val feedbackPlayer: FeedbackPlayer,
    private val savedStateHandle: SavedStateHandle,
    private val timeProvider: TimeProvider,
) : ViewModel(), DefaultLifecycleObserver {

    private val _gameState = MutableStateFlow(
        savedStateHandle.get<GameState>("game_state") ?: GameState()
    )
    val gameState = _gameState.asStateFlow()

    private var timerJob: Job? = null
    private var startedGameRecordId: Deferred<Long>? = null

    sealed interface GameEvent {
        data object GameFinished : GameEvent
    }

    private val _gameEvents = MutableSharedFlow<GameEvent>()
    val gameEvents = _gameEvents.asSharedFlow()

    private var random: Random = savedStateHandle.get<Random>("random") ?: Random(timeProvider.now())
    private val randomMutex = Mutex()

    private val _disableEnterButton = MutableStateFlow(false)
    val disableEnterButton = _disableEnterButton.asStateFlow()

    // Input ---------------------------------------------------------------------------------------

    fun addLastDigit(number: Int) {
        if (_gameState.value.isShowingSolution) return
        if (_gameState.value.input.length < 7) {
            if (_gameState.value.input == "0") {
                clearInput()
            }
            saveState(_gameState.value.copy(input = _gameState.value.input + number))
        }
    }

    fun addFirstDigit(number: Int) {
        if (_gameState.value.isShowingSolution) return
        if (_gameState.value.input.length < 7) {
            saveState(_gameState.value.copy(input = number.toString() + _gameState.value.input))
        }
    }

    fun removeLastDigit() {
        if (_gameState.value.isShowingSolution) return
        if (_gameState.value.input.isNotEmpty()) {
            saveState(_gameState.value.copy(input = _gameState.value.input.dropLast(1)))
        }
    }

    fun removeFirstDigit() {
        if (_gameState.value.isShowingSolution) return
        if (_gameState.value.input.isNotEmpty()) {
            saveState(_gameState.value.copy(input = _gameState.value.input.drop(1)))
        }
    }

    fun clearInput() {
        saveState(_gameState.value.copy(input = ""))
    }

    fun toggleInputDirection(): InputDirectionMode {
        playFeedback(FeedbackType.TAP)

        val newInputDirectionMode = when (_gameState.value.inputDirectionMode) {
            InputDirectionMode.LEFT_TO_RIGHT -> InputDirectionMode.RIGHT_TO_LEFT
            InputDirectionMode.RIGHT_TO_LEFT -> InputDirectionMode.LEFT_TO_RIGHT
        }

        saveState(
            _gameState.value.copy(inputDirectionMode = newInputDirectionMode)
        )
        return newInputDirectionMode
    }

    fun toggleFormMode(): FormMode {
        playFeedback(FeedbackType.TAP)

        val newFormMode = when (_gameState.value.formMode) {
            FormMode.HORIZONTAL -> FormMode.VERTICAL
            FormMode.VERTICAL -> FormMode.HORIZONTAL
        }

        saveState(
            _gameState.value.copy(formMode = newFormMode)
        )
        return newFormMode
    }


    // Game ---------------------------------------------------------------------------------------

    fun startGame(config: GameConfig, settingsState: SettingsState, isLinkGame: Boolean = false) {
        saveState(
            GameState(
                gameMode = config.gameMode,
                modeLimit = config.modeLimit,
                enabledOperators = config.operatorRanges,
                seed = config.seed,
                isLinkGame = isLinkGame,
                inputDirectionMode = settingsState.inputDirectionMode,
                formMode = settingsState.formMode
            )
        )
        _disableEnterButton.value = false
        random = Random(config.seed)
        savedStateHandle["random"] = random
        nextProblem()
        setStartTimestamps()
        saveState(_gameState.value.copy(isGameStarted = true))
        saveStartedGameRecord()
        startTimer()
    }

    private fun shouldEndGame(): Boolean {
        val state = _gameState.value

        return when (state.gameMode) {
            GameMode.PROBLEMS -> {
                val problemLimit = state.modeLimit * 10
                state.totalAnswers >= problemLimit
            }

            GameMode.TIMED -> {
                val totalTime = state.modeLimit.toLong() * 60_000L
                state.activeTime >= totalTime
            }

            GameMode.SURVIVAL -> state.lives <= 0 || state.totalAnswers >= 100

            GameMode.TRAINING -> state.completedProblems >= TRAINING_MAX_PROBLEMS

        }
    }

    fun endGame() {
        if (!_gameState.value.isGameStarted) return

        pauseTimer()
        val state = _gameState.value
        saveState(state.copy(isGameStarted = false))

        viewModelScope.launch {
            saveFinishedGameRecord(state)
            _gameEvents.emit(GameEvent.GameFinished)
        }
    }

    fun cancelGame() {
        playFeedback(FeedbackType.STOP)
        pauseTimer()
        saveState(_gameState.value.copy(isGameStarted = false))
    }

    fun resetGameData() {
        saveState(GameState())
        applicationScope.launch {
            gameRecordRepository.reset()
        }
    }


    // Submit ---------------------------------------------------------------------------------------

    fun submitAnswer() {
        val state = _gameState.value
        if (!state.isGameStarted) return

        if (state.isShowingSolution) {
            playFeedback(FeedbackType.TAP)
            continueAfterSolution()
            return
        }

        val (status, userInput) = evaluateInput(state)

        when (state.gameMode) {
            GameMode.PROBLEMS, GameMode.TIMED -> submitStandard(status, userInput)
            GameMode.SURVIVAL -> submitSurvival(status, userInput)
            GameMode.TRAINING -> submitTraining(status, userInput)
        }
    }

    private fun submitStandard(status: ProblemStatus, userInput: String) {
        recordAnswer(status, userInput)
        if (shouldEndGame()) endGame() else nextProblem()
    }

    private fun submitSurvival(status: ProblemStatus, userInput: String) {
        recordAnswer(status, userInput)
        if (status != ProblemStatus.CORRECT) loseLife()

        if (shouldEndGame()) {
            endGame()
        } else {
            nextProblem()
            resetSurvivalTimer()
        }
    }

    private fun submitTraining(status: ProblemStatus, userInput: String) {
        recordAnswer(status, userInput)

        val state = _gameState.value
        val attempt = state.attemptsOnCurrentProblem + 1

        if (status == ProblemStatus.INCORRECT && hasRetryLeft(attempt, state.modeLimit)) {
            saveState(state.copy(attemptsOnCurrentProblem = attempt))
            viewModelScope.launch {
                showProblem(state.operand1, state.operand2, state.operator)
            }
            return
        }

        saveState(state.copy(attemptsOnCurrentProblem = 0, completedProblems = state.completedProblems + 1))

        when {
            shouldEndGame() -> endGame()
            status == ProblemStatus.CORRECT -> nextProblem()
            else -> showSolution()
        }
    }

    private fun onSurvivalTimeout() = submitSurvival(ProblemStatus.TIMEOUT, "")

    private fun showSolution() {
        pauseTimer()
        saveState(_gameState.value.copy(isShowingSolution = true))

        viewModelScope.launch {
            // a double tap must not skip the solution
            delay(250.milliseconds)
            _disableEnterButton.value = false
        }
    }

    private fun continueAfterSolution() {
        _disableEnterButton.value = true
        saveState(
            _gameState.value.copy(
                isShowingSolution = false,
                input = "",
                problemStatus = ProblemStatus.SKIPPED
            )
        )
        resumeTimer()
        nextProblem()
    }

    private fun evaluateInput(state: GameState): Pair<ProblemStatus, String> {
        val status = when (state.input.toIntOrNull()) {
            null -> ProblemStatus.SKIPPED
            calculateResult(state) -> ProblemStatus.CORRECT
            else -> ProblemStatus.INCORRECT
        }

        val formattedInput = if (state.input.isNotEmpty()) {
            state.input.trimStart('0').ifEmpty { "0" }
        } else {
            ""
        }

        return status to formattedInput
    }

    private fun calculateResult(state: GameState): Int {
        return when (state.operator) {
            Operation.ADDITION -> state.operand1 + state.operand2
            Operation.SUBTRACTION -> state.operand1 - state.operand2
            Operation.MULTIPLICATION -> state.operand1 * state.operand2
            Operation.DIVISION -> if (state.operand2 != 0) state.operand1 / state.operand2 else 0
        }
    }

    private fun recordAnswer(
        problemStatus: ProblemStatus,
        userInput: String
    ) {
        _disableEnterButton.value = true

        val state = _gameState.value
        val newState = when (problemStatus) {

            ProblemStatus.CORRECT -> {
                playFeedback(FeedbackType.CORRECT)
                state.copy(
                    correctAnswers = state.correctAnswers + 1,
                    totalAnswers = state.totalAnswers + 1,
                    problemStatus = problemStatus
                )
            }

            ProblemStatus.INCORRECT -> {
                playFeedback(FeedbackType.WRONG)
                state.copy(
                    wrongAnswers = state.wrongAnswers + 1,
                    totalAnswers = state.totalAnswers + 1,
                    problemStatus = problemStatus
                )
            }

            ProblemStatus.SKIPPED -> {
                playFeedback(FeedbackType.SKIPPED)
                state.copy(
                    skippedAnswers = state.skippedAnswers + 1,
                    totalAnswers = state.totalAnswers + 1,
                    problemStatus = problemStatus
                )
            }

            ProblemStatus.TIMEOUT -> {
                playFeedback(FeedbackType.TIMEOUT)
                state.copy(
                    timeoutAnswers = state.timeoutAnswers + 1,
                    totalAnswers = state.totalAnswers + 1,
                    problemStatus = problemStatus
                )
            }
        }

        val solvedProblem = SolvedProblem(
            operand1 = state.operand1,
            operand2 = state.operand2,
            operator = state.operator,
            userInput = userInput,
            status = problemStatus
        )

        saveState(
            newState.copy(
                solvedProblems = state.solvedProblems + solvedProblem
            )
        )
    }


    // Problems ---------------------------------------------------------------------------------------

    private fun nextProblem() {
        viewModelScope.launch {
            val (operation, operands) = rollProblem()
            showProblem(operands.first, operands.second, operation)
        }
    }

    private suspend fun rollProblem(): Pair<Operation, Pair<Int, Int>> {
        // lock all calls with the random-object to keep the order of problems deterministic
        return randomMutex.withLock {
            val enabledOperators = _gameState.value.enabledOperators
            val operationSetting = enabledOperators.entries.elementAt(random.nextInt(enabledOperators.size))
            val operation = operationSetting.key
            val difficulty = random.nextInt(operationSetting.value.first, operationSetting.value.last + 1)
            val lastOperands =
                max(_gameState.value.operand1, _gameState.value.operand2) to min(_gameState.value.operand1, _gameState.value.operand2)

            val mathProblem: MathProblem = when (operation) {
                Operation.ADDITION -> mathProblemRepository.getRandomAdditionProblemByDifficulty(difficulty, random, lastOperands)
                Operation.SUBTRACTION -> mathProblemRepository.getRandomSubtractionProblemByDifficulty(difficulty, random, lastOperands)
                Operation.MULTIPLICATION -> mathProblemRepository.getRandomMultiplicationProblemByDifficulty(difficulty, random, lastOperands)
                Operation.DIVISION -> mathProblemRepository.getRandomDivisionProblemByDifficulty(difficulty, random, lastOperands)
            }

            val operands = when (operation) {
                Operation.SUBTRACTION -> mathProblem.operand1 to mathProblem.operand2
                Operation.DIVISION -> mathProblem.operand1 to mathProblem.operand2
                Operation.ADDITION,
                Operation.MULTIPLICATION -> {
                    if (random.nextBoolean())
                        mathProblem.operand1 to mathProblem.operand2
                    else
                        mathProblem.operand2 to mathProblem.operand1
                }
            }
            savedStateHandle["random"] = random
            operation to operands
        }
    }

    private suspend fun showProblem(operand1: Int, operand2: Int, operator: Operation) {
        // delay to let the ui show if the answer was correct
        delay(80.milliseconds)
        saveState(
            _gameState.value.copy(
                operand1 = operand1,
                operand2 = operand2,
                operator = operator,
                input = "",
                problemStatus = ProblemStatus.SKIPPED
            )
        )

        delay(170.milliseconds)
        _disableEnterButton.value = false
    }


    // Survival ---------------------------------------------------------------------------------------

    private fun loseLife() {
        saveState(
            _gameState.value.copy(
                lives = (_gameState.value.lives - 1).coerceAtLeast(0)
            )
        )
    }

    private fun getSurvivalTimeLimit(state: GameState): Int {
        val startSeconds = state.modeLimit * 20
        val groups = state.totalAnswers / 5

        val reduction = startSeconds / 10
        val minimumTime = startSeconds / 5

        val percentageTime = startSeconds - groups * reduction

        return percentageTime.coerceAtLeast(minimumTime)
    }

    private fun resetSurvivalTimer() {
        val state = _gameState.value
        saveState(
            state.copy(
                survivalProblemStartActiveTime = timeProvider.now() - state.startTimeStamp - state.totalPauseDuration,
                survivalTimeLeft = getSurvivalTimeLimit(state) * 1000L
            )
        )
    }

    private fun updateSurvivalTimeLeft() {
        val state = _gameState.value
        val elapsedTime = state.activeTime - state.survivalProblemStartActiveTime
        val timeLimit = getSurvivalTimeLimit(state) * 1000L

        saveState(
            state.copy(
                survivalTimeLeft = (timeLimit - elapsedTime).coerceAtLeast(0L)
            )
        )
    }

    fun getSurvivalProgress(): Float {
        val state = _gameState.value
        val timeLimit = getSurvivalTimeLimit(state) * 1000L
        val timeLeft = state.survivalTimeLeft

        return (1f - timeLeft.toFloat() / timeLimit)
            .coerceIn(0f, 1f)
    }


    // Timer ---------------------------------------------------------------------------------------

    fun startTimerIfNeeded() {
        if (_gameState.value.isTimerRunning && (timerJob == null || timerJob?.isCompleted == true)) {
            startTimer()
        }
    }

    private fun setStartTimestamps() {
        saveState(_gameState.value.copy(
            startTimeStamp = timeProvider.now(),
            survivalProblemStartActiveTime = 0L
        ))
    }

    private fun startTimer() {
        if (!_gameState.value.isGameStarted) return
        saveState(_gameState.value.copy(isTimerRunning = true))

        timerJob = viewModelScope.launch {
            while (_gameState.value.isTimerRunning) {
                onTimerTick()
                delay(100.milliseconds)
            }
        }
    }

    private fun onTimerTick() {
        val state = _gameState.value
        val elapsedTime = timeProvider.now() - state.startTimeStamp

        saveState(
            state.copy(
                activeTime = elapsedTime - state.totalPauseDuration,
                totalTime = elapsedTime
            )
        )

        when (state.gameMode) {
            GameMode.TIMED -> if (shouldEndGame()) endGame()
            GameMode.SURVIVAL -> {
                updateSurvivalTimeLeft()
                if (_gameState.value.survivalTimeLeft <= 0L) onSurvivalTimeout()
            }
            GameMode.PROBLEMS, GameMode.TRAINING -> Unit
        }
    }

    private fun pauseTimer() {
        if (_gameState.value.isGameStarted && _gameState.value.isTimerRunning) {
            saveState(
                _gameState.value.copy(
                    pausedAt = timeProvider.now(),
                    isTimerRunning = false
                )
            )
            timerJob?.cancel()
        }
    }

    private fun resumeTimer() {
        if (!_gameState.value.isGameStarted ||
            _gameState.value.isTimerRunning ||
            _gameState.value.isShowingSolution
        ) return

        val state = _gameState.value
        val now = timeProvider.now()
        val pauseDuration = now - state.pausedAt

        saveState(
            state.copy(
                totalPauseDuration = state.totalPauseDuration + pauseDuration
            )
        )
        startTimer()
    }


    // Lifecycle ---------------------------------------------------------------------------------------

    override fun onPause(owner: LifecycleOwner) {
        super.onPause(owner)
        pauseTimer()
    }

    override fun onResume(owner: LifecycleOwner) {
        super.onResume(owner)
        resumeTimer()
    }

    override fun onDestroy(owner: LifecycleOwner) {
        super.onDestroy(owner)
        if ((owner as? Activity)?.isChangingConfigurations == true) return
        if (_gameState.value.isGameStarted) {
            cancelGame()
        }
    }


    // Persistence ---------------------------------------------------------------------------------------

    private fun saveStartedGameRecord() {
        val startedGame = createGameRecord(_gameState.value)
        val insert = applicationScope.async {
            gameRecordRepository.insertGameRecord(startedGame)
        }
        startedGameRecordId = insert

        viewModelScope.launch {
            // wait first, the state must be read after the insert, otherwise an outdated state is saved
            val gameRecordId = insert.await().toInt()
            saveState(_gameState.value.copy(gameRecordId = gameRecordId))
        }
    }

    // replaces the started game record, the insert uses OnConflictStrategy.REPLACE
    private suspend fun saveFinishedGameRecord(state: GameState) {
        applicationScope.launch {
            val id = startedGameRecordId?.await()?.toInt() ?: state.gameRecordId
            val gameRecord = createGameRecord(
                state = state,
                activeScore = calculateScore(state, state.activeTime),
                totalScore = calculateScore(state, state.totalTime)
            ).copy(id = id)

            val newId = gameRecordRepository.insertGameRecord(gameRecord)
            gameRecordRepository.setLastGameRecord(
                gameRecord.copy(id = newId.toInt())
            )
        }.join()
    }

    private fun calculateScore(state: GameState, time: Long): Float {
        val seconds = max(0.1f, time.toTenths())
        val correctAnswers = state.correctAnswers.toFloat()
        val totalAnswers = max(1, state.totalAnswers).toFloat()

        return when (state.gameMode) {
            GameMode.PROBLEMS, GameMode.TIMED -> {
                val minutes = seconds / 60f
                10f * correctAnswers.pow(2f) / (minutes * totalAnswers)
            }

            GameMode.SURVIVAL -> {
                val timeLimit = state.modeLimit * 10f
                val timeRatio = seconds / (totalAnswers * timeLimit)
                (correctAnswers * 10f - timeRatio * 10f).coerceAtLeast(0f)
            }

            GameMode.TRAINING -> correctAnswers / totalAnswers * 100f
        }
    }

    private fun createGameRecord(state: GameState, activeScore: Float = 0f, totalScore: Float = 0f): GameRecord {
        return state.toGameConfig().toGameRecord().copy(
            totalAnswers = state.totalAnswers,
            correctAnswers = state.correctAnswers,
            totalTime = state.totalTime,
            activeTime = state.activeTime,
            activeScore = activeScore,
            totalScore = totalScore,
            solvedProblems = state.solvedProblems
        )
    }


    // Helpers ---------------------------------------------------------------------------------------

    fun playFeedback(feedbackType: FeedbackType) {
        feedbackPlayer.play(feedbackType)
    }

    private fun saveState(newState: GameState) {
        _gameState.value = newState
        savedStateHandle["game_state"] = newState
    }

    private fun Long.toTenths(): Float {
        return (this / 100L) / 10f
    }
}