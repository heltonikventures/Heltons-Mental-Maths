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

package com.helddertierwelt.mentalmath.presentation.screen

import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModelStoreOwner
import androidx.navigation.NavController
import com.helddertierwelt.mentalmath.R
import com.helddertierwelt.mentalmath.domain.feedback.FeedbackType
import com.helddertierwelt.mentalmath.domain.game.GameLimits
import com.helddertierwelt.mentalmath.domain.game.MemoryPhase
import com.helddertierwelt.mentalmath.domain.settings.enums.FormMode
import com.helddertierwelt.mentalmath.domain.settings.enums.GameMode
import com.helddertierwelt.mentalmath.domain.settings.enums.InputDirectionMode
import com.helddertierwelt.mentalmath.presentation.component.game.BackspaceButton
import com.helddertierwelt.mentalmath.presentation.component.game.EnterButton
import com.helddertierwelt.mentalmath.presentation.component.game.GameTopBar
import com.helddertierwelt.mentalmath.presentation.component.game.NumberButton
import com.helddertierwelt.mentalmath.presentation.component.game.ProblemInput
import com.helddertierwelt.mentalmath.presentation.component.game.QuickToastHost
import com.helddertierwelt.mentalmath.presentation.component.game.ToastEvent
import com.helddertierwelt.mentalmath.presentation.component.popup.QuitGamePopUp
import com.helddertierwelt.mentalmath.presentation.theme.MentalMathTheme
import com.helddertierwelt.mentalmath.presentation.theme.blue
import com.helddertierwelt.mentalmath.presentation.viewmodel.GameViewModel
import com.helddertierwelt.mentalmath.presentation.viewmodel.ResultViewModel
import com.helddertierwelt.mentalmath.presentation.viewmodel.SettingsViewModel

@Composable
fun GameScreen(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val dimens = MentalMathTheme.dimens

    // viewModels
    val viewModelStoreOwner = LocalActivity.current as ViewModelStoreOwner
    val gameViewModel: GameViewModel = hiltViewModel(viewModelStoreOwner)
    val settingsViewModel: SettingsViewModel = hiltViewModel(viewModelStoreOwner)
    val resultViewModel: ResultViewModel = hiltViewModel(viewModelStoreOwner)

    // variables
    val settingsState = settingsViewModel.settingsState.collectAsState().value
    val upperNumberRow = settingsState.inputMode.upperNumberRow
    val lowerNumberRow = settingsState.inputMode.lowerNumberRow
    val gameState = gameViewModel.gameState.collectAsState().value
    val inputDirectionMode = gameState.inputDirectionMode
    val formMode = gameState.formMode
    val disableEnterButton by gameViewModel.disableEnterButton.collectAsState()
    val isInputLocked = gameState.isShowingSolution || gameState.memoryPhase == MemoryPhase.FIRST_OPERAND
    val hideOperand1 = gameState.gameMode == GameMode.MEMORY && (gameState.memoryPhase != MemoryPhase.FIRST_OPERAND || (gameState.isGameStarted && !gameState.isTimerRunning))
    val hideOperand2 = gameState.gameMode == GameMode.MEMORY && (gameState.memoryPhase != MemoryPhase.SECOND_OPERAND || (gameState.isGameStarted && !gameState.isTimerRunning))
    var toastEvent by remember { mutableStateOf<ToastEvent?>(null) }
    val rtlMessage = stringResource(R.string.rtl_toast)
    val ltrMessage = stringResource(R.string.ltr_toast)
    val horizontalLayoutMessage = stringResource(R.string.horizontal_toast)
    val verticalLayoutMessage = stringResource(R.string.vertical_toast)

    LaunchedEffect(Unit) {
        gameViewModel.startTimerIfNeeded()
    }

    LaunchedEffect(Unit) {
        gameViewModel.gameEvents.collect { event ->
            when (event) {
                GameViewModel.GameEvent.GameFinished -> {
                    settingsViewModel.countCompletedGame()

                    val currentGameState = gameViewModel.gameState.value

                    resultViewModel.setShowLoadedGameRecord(false)
                    resultViewModel.showPopUps(
                        listOfNotNull(
                            ResultViewModel.PopUp.SurvivalCompleted.takeIf {
                                currentGameState.gameMode == GameMode.SURVIVAL && currentGameState.totalAnswers >= GameLimits.SURVIVAL_MAX_PROBLEMS && currentGameState.lives > 0
                            },
                            ResultViewModel.PopUp.MemoryCompleted.takeIf {
                                currentGameState.gameMode == GameMode.MEMORY && currentGameState.totalAnswers >= GameLimits.MEMORY_MAX_PROBLEMS && currentGameState.lives > 0
                            },
                            ResultViewModel.PopUp.TrainingCompleted.takeIf {
                                currentGameState.gameMode == GameMode.TRAINING && currentGameState.completedProblems >= GameLimits.TRAINING_MAX_PROBLEMS
                            },
                            ResultViewModel.PopUp.LinkGameResult.takeIf { currentGameState.isLinkGame }
                        )
                    )

                    navController.navigate("result") {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
        }
    }

    Scaffold(
        topBar = {
            Column {
                GameTopBar(
                    gameState = gameState,
                    isProblemHidden = hideOperand1 && hideOperand2,
                    onClose = {
                        if (gameState.gameMode == GameMode.TRAINING && gameState.totalAnswers > 0) {
                            gameViewModel.playFeedback(FeedbackType.TAP)
                            gameViewModel.endGame()
                        } else {
                            gameViewModel.cancelGame()
                            navController.navigate("settings") {
                                popUpTo(0) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    },
                )
                LinearProgressIndicator(
                    // the collected state is passed, otherwise compose could keep the lambda and not redraw the bar
                    progress = { gameViewModel.getProgress(gameState) },
                    modifier = Modifier.fillMaxWidth().height(4.dp),
                    color = blue,
                    trackColor = MaterialTheme.colorScheme.background,
                    drawStopIndicator = {},
                    strokeCap = StrokeCap.Butt
                )
            }
        },
        content = { padding ->
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                color = MaterialTheme.colorScheme.background
            ) {
                Column(
                    modifier = modifier
                        .fillMaxSize()
                        .padding(dimens.components.gameScreenPadding, dimens.components.gameScreenPadding),
                    verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.Bottom),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CompositionLocalProvider(
                        LocalLayoutDirection provides LayoutDirection.Ltr
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            Box(
                                modifier = Modifier.matchParentSize(),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                    QuickToastHost(
                                        event = toastEvent,
                                        durationMs = 1000
                                    )
                            }
                            Box(
                                modifier = Modifier.matchParentSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                ProblemInput(
                                    operand1 = gameState.operand1,
                                    operand2 = gameState.operand2,
                                    operator = gameState.operator.symbol,
                                    hideOperand1 = hideOperand1,
                                    hideOperand2 = hideOperand2,
                                    input = gameState.input,
                                    solution = if (gameState.isShowingSolution) gameState.solvedProblems.lastOrNull()?.correctResult else null,
                                    problemStatus = gameState.problemStatus,
                                    inputDirectionMode = inputDirectionMode,
                                    formMode = formMode,
                                    onInputClick = {
                                        val inputDirectionModeUpdated = gameViewModel.toggleInputDirection()
                                        val message = when (inputDirectionModeUpdated) {
                                            InputDirectionMode.RIGHT_TO_LEFT -> rtlMessage
                                            InputDirectionMode.LEFT_TO_RIGHT -> ltrMessage
                                        }
                                        toastEvent = ToastEvent(message)
                                    },
                                    onProblemClick = {
                                        val formModeUpdated = gameViewModel.toggleFormMode()
                                        val message = when (formModeUpdated) {
                                            FormMode.VERTICAL -> verticalLayoutMessage
                                            FormMode.HORIZONTAL -> horizontalLayoutMessage
                                        }
                                        toastEvent = ToastEvent(message)
                                    }
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            upperNumberRow.forEach { number ->
                                NumberButton(
                                    number = number,
                                    onPress = { gameViewModel.playFeedback(FeedbackType.NUMPAD) },
                                    isInputLocked = isInputLocked,
                                    onClick = {
                                        when (inputDirectionMode) {
                                            InputDirectionMode.LEFT_TO_RIGHT -> { gameViewModel.addLastDigit(number) }
                                            InputDirectionMode.RIGHT_TO_LEFT -> { gameViewModel.addFirstDigit(number) }
                                        }
                                    },
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            (4..6).forEach { number ->
                                NumberButton(
                                    number = number,
                                    onPress = { gameViewModel.playFeedback(FeedbackType.NUMPAD) },
                                    isInputLocked = isInputLocked,
                                    onClick = {
                                        when (inputDirectionMode) {
                                            InputDirectionMode.LEFT_TO_RIGHT -> { gameViewModel.addLastDigit(number) }
                                            InputDirectionMode.RIGHT_TO_LEFT -> { gameViewModel.addFirstDigit(number) }
                                        }
                                    },
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            (lowerNumberRow).forEach { number ->
                                NumberButton(
                                    number = number,
                                    onPress = { gameViewModel.playFeedback(FeedbackType.NUMPAD) },
                                    isInputLocked = isInputLocked,
                                    onClick = {
                                        when (inputDirectionMode) {
                                            InputDirectionMode.LEFT_TO_RIGHT -> { gameViewModel.addLastDigit(number) }
                                            InputDirectionMode.RIGHT_TO_LEFT -> { gameViewModel.addFirstDigit(number) }
                                        }
                                    },
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BackspaceButton(
                            onPress = { gameViewModel.playFeedback(FeedbackType.BACKSPACE) },
                            isInputLocked = isInputLocked,
                            onClick = {
                                when (inputDirectionMode) {
                                    InputDirectionMode.LEFT_TO_RIGHT -> { gameViewModel.removeLastDigit() }
                                    InputDirectionMode.RIGHT_TO_LEFT -> { gameViewModel.removeFirstDigit() }
                                }
                            },
                            inputDirectionMode = inputDirectionMode,
                        )
                        NumberButton(
                            number = 0,
                            onPress = { gameViewModel.playFeedback(FeedbackType.NUMPAD) },
                            isInputLocked = isInputLocked,
                            onClick = {
                                when (inputDirectionMode) {
                                    InputDirectionMode.LEFT_TO_RIGHT -> { gameViewModel.addLastDigit(0) }
                                    InputDirectionMode.RIGHT_TO_LEFT -> { gameViewModel.addFirstDigit(0) }
                                }
                            },
                        )
                        EnterButton(
                            onClick = { gameViewModel.onEnter() },
                            enabled = !disableEnterButton,
                            isInputEmpty = gameState.input.isEmpty(),
                            isInputLocked = isInputLocked,
                        )
                    }
                }
            }
        }
    )

    val backPressedDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
    var showDialog by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                showDialog = true
            }
        }
        backPressedDispatcher?.addCallback(callback)

        onDispose {
            callback.remove()
        }
    }

    if (showDialog) {
        QuitGamePopUp(
            onDismissRequest = { showDialog = false },
            onConfirm = {
                showDialog = false
                gameViewModel.cancelGame()
                navController.navigate("settings") {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            },
            onCancel = {
                gameViewModel.playFeedback(FeedbackType.TAP)
                showDialog = false
            }
        )
    }
}
