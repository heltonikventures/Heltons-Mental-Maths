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

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModelStoreOwner
import androidx.navigation.NavController
import com.helddertierwelt.mentalmath.R
import com.helddertierwelt.mentalmath.data.notification.NotificationScheduler
import com.helddertierwelt.mentalmath.domain.feedback.FeedbackType
import com.helddertierwelt.mentalmath.domain.game.newSeed
import com.helddertierwelt.mentalmath.domain.settings.enums.GameMode
import com.helddertierwelt.mentalmath.presentation.component.game.QuickToastHost
import com.helddertierwelt.mentalmath.presentation.component.game.ToastEvent
import com.helddertierwelt.mentalmath.presentation.component.popup.DonationPopUp
import com.helddertierwelt.mentalmath.presentation.component.popup.NotificationPermissionPopUp
import com.helddertierwelt.mentalmath.presentation.component.popup.ResetAppPopUp
import com.helddertierwelt.mentalmath.presentation.component.settings.ModeRow
import com.helddertierwelt.mentalmath.presentation.component.settings.OperatorRow
import com.helddertierwelt.mentalmath.presentation.component.settings.SettingsTopBar
import com.helddertierwelt.mentalmath.presentation.component.settings.StartButton
import com.helddertierwelt.mentalmath.presentation.component.settings.menu.MenuSideSheet
import com.helddertierwelt.mentalmath.presentation.component.settings.score.ScoreSideSheet
import com.helddertierwelt.mentalmath.presentation.keyboard.SettingsPosition
import com.helddertierwelt.mentalmath.presentation.keyboard.keyboardCursor
import com.helddertierwelt.mentalmath.presentation.keyboard.rememberSettingsKeyboard
import com.helddertierwelt.mentalmath.presentation.keyboard.settingsKeyboardInput
import com.helddertierwelt.mentalmath.presentation.theme.MentalMathTheme
import com.helddertierwelt.mentalmath.presentation.theme.blue
import com.helddertierwelt.mentalmath.presentation.theme.green
import com.helddertierwelt.mentalmath.presentation.theme.red
import com.helddertierwelt.mentalmath.presentation.theme.yellow
import com.helddertierwelt.mentalmath.presentation.viewmodel.GameViewModel
import com.helddertierwelt.mentalmath.presentation.viewmodel.HistoryViewModel
import com.helddertierwelt.mentalmath.presentation.viewmodel.MainActivityViewModel
import com.helddertierwelt.mentalmath.presentation.viewmodel.ResultViewModel
import com.helddertierwelt.mentalmath.presentation.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    navController: NavController,
) {
    val context = LocalContext.current
    val dimens = MentalMathTheme.dimens

    // viewModels
    val viewModelStoreOwner = LocalActivity.current as ViewModelStoreOwner
    val gameViewModel: GameViewModel = hiltViewModel(viewModelStoreOwner)
    val settingsViewModel: SettingsViewModel = hiltViewModel(viewModelStoreOwner)
    val resultViewModel: ResultViewModel = hiltViewModel(viewModelStoreOwner)
    val historyViewModel: HistoryViewModel = hiltViewModel(viewModelStoreOwner)
    val mainActivityViewModel: MainActivityViewModel = hiltViewModel(viewModelStoreOwner)

    // variables
    val settingsState = settingsViewModel.settingsState.collectAsState().value
    val isLoaded = settingsViewModel.isLoaded.collectAsState().value
    val hasGamesWithScore = settingsViewModel.hasGamesWithScore.collectAsState().value
    val isTraining = settingsState.gameMode == GameMode.TRAINING
    val isSliderActive = settingsViewModel.isSliderActive.collectAsState().value
    val isStartButtonClicked = settingsViewModel.isStartButtonClicked.collectAsState().value
    var toastEvent by remember { mutableStateOf<ToastEvent?>(null) }
    val scoreTrainingToastText = stringResource(R.string.score_training_toast)
    val scoreEmptyToastText = stringResource(R.string.score_empty_toast)
    val noOperationToastText = stringResource(R.string.no_operation_toast)

    fun openNotificationSettings(context: Context) {
        val intent =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                }
            } else {
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                }
            }

        context.startActivity(intent)
    }

    fun startGame() {
        settingsViewModel.playFeedback(FeedbackType.START)
        settingsViewModel.setIsStartButtonClicked(true)
        resultViewModel.closeAllPopUps()
        val settings = settingsViewModel.settingsState.value
        val config = settings.toGameConfig(seed = newSeed())
        if (config != null) {
            navController.navigate("game") {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
            gameViewModel.startGame(config, settings)
        }
    }

    fun showScoreUnavailable() {
        settingsViewModel.playFeedback(FeedbackType.TAP)
        val message = if (isTraining) {
            scoreTrainingToastText
        } else if (!settingsViewModel.isAnyOperationEnabled()) {
            noOperationToastText
        } else {
            scoreEmptyToastText
        }
        toastEvent = ToastEvent(message, durationMs = 2000)
    }

    fun finishSliderChange() {
        settingsViewModel.setIsSliderActive(false)
        settingsViewModel.checkForGamesWithScore()
    }

    val keyboard = rememberSettingsKeyboard()

    val additionRow = @Composable { rowModifier: Modifier ->
        OperatorRow(
            icon = R.drawable.addition_24dp,
            color = green,
            isSelected = settingsState.isAdditionEnabled,
            range = settingsState.additionRange,
            hasKeyboardCursor = keyboard.position == SettingsPosition.ADDITION,
            onToggle = {
                settingsViewModel.toggleAddition()
                settingsViewModel.checkForGamesWithScore()
            },
            onRangeChange = {
                settingsViewModel.setIsSliderActive(true)
                settingsViewModel.updatePlusRange(it)
            },
            onRangeChangeFinished = { finishSliderChange() },
            modifier = rowModifier,
        )
    }

    val subtractionRow = @Composable { rowModifier: Modifier ->
        OperatorRow(
            icon = R.drawable.subtraction_24dp,
            color = red,
            isSelected = settingsState.isSubtractionEnabled,
            range = settingsState.subtractionRange,
            hasKeyboardCursor = keyboard.position == SettingsPosition.SUBTRACTION,
            onToggle = {
                settingsViewModel.toggleSubtraction()
                settingsViewModel.checkForGamesWithScore()
            },
            onRangeChange = {
                settingsViewModel.setIsSliderActive(true)
                settingsViewModel.updateMinusRange(it)
            },
            onRangeChangeFinished = { finishSliderChange() },
            modifier = rowModifier,
        )
    }

    val multiplicationRow = @Composable { rowModifier: Modifier ->
        OperatorRow(
            icon = R.drawable.multiplication_24dp,
            color = yellow,
            isSelected = settingsState.isMultiplicationEnabled,
            range = settingsState.multiplicationRange,
            hasKeyboardCursor = keyboard.position == SettingsPosition.MULTIPLICATION,
            onToggle = {
                settingsViewModel.toggleMultiplication()
                settingsViewModel.checkForGamesWithScore()
            },
            onRangeChange = {
                settingsViewModel.setIsSliderActive(true)
                settingsViewModel.updateMultiplyRange(it)
            },
            onRangeChangeFinished = { finishSliderChange() },
            modifier = rowModifier,
        )
    }

    val divisionRow = @Composable { rowModifier: Modifier ->
        OperatorRow(
            icon = R.drawable.division_24dp,
            color = blue,
            isSelected = settingsState.isDivisionEnabled,
            range = settingsState.divisionRange,
            hasKeyboardCursor = keyboard.position == SettingsPosition.DIVISION,
            onToggle = {
                settingsViewModel.toggleDivide()
                settingsViewModel.checkForGamesWithScore()
            },
            onRangeChange = {
                settingsViewModel.setIsSliderActive(true)
                settingsViewModel.updateDivideRange(it)
            },
            onRangeChangeFinished = { finishSliderChange() },
            modifier = rowModifier,
        )
    }

    LaunchedEffect(isLoaded) {
        if (isLoaded) {
            settingsViewModel.checkForGamesWithScore()
            settingsViewModel.setIsStartButtonClicked(false)
        }
    }

    Scaffold(
        modifier = Modifier.settingsKeyboardInput(
            keyboard = keyboard,
            settingsViewModel = settingsViewModel,
            onStartGame = { startGame() },
            onScoreUnavailable = { showScoreUnavailable() },
        ),
        topBar = {
            SettingsTopBar(
                onMenuClick = {
                    settingsViewModel.playFeedback(FeedbackType.TAP)
                    settingsViewModel.toggleMenuOpen()
                },
                onScoreClick = {
                    if (isTraining || !hasGamesWithScore) {
                        showScoreUnavailable()
                    } else {
                        settingsViewModel.playFeedback(FeedbackType.TAP)
                        settingsViewModel.loadBestGameScores()
                        settingsViewModel.toggleScoreOpen()
                    }
                },
                scoreEnabled = !isSliderActive,
                isGreyedOut = isTraining || !hasGamesWithScore,
                isScoreUnavailable = isTraining,
                keyboard = keyboard,
            )
        },
        contentWindowInsets = if (dimens.isCompactHeight) {
            ScaffoldDefaults.contentWindowInsets.only(WindowInsetsSides.Top)
        } else {
            ScaffoldDefaults.contentWindowInsets
        },
        content = { padding ->
            Surface(
                modifier = Modifier.fillMaxSize().padding(padding),
                color = MaterialTheme.colorScheme.background
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (dimens.isCompactHeight) {
                                Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                            } else {
                                Modifier
                            }
                        )
                        .padding(start = 24.dp, end = 24.dp, bottom = if (dimens.isCompactHeight) 16.dp else 24.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.SpaceEvenly,
                        horizontalAlignment = Alignment.Start
                    ) {
                        if (!dimens.isCompactHeight) {
                            Text(
                                text = stringResource(R.string.mode_instruction),
                                fontSize = dimens.fonts.settingsLabel,
                                color = MaterialTheme.colorScheme.onPrimary,
                                lineHeight = dimens.fonts.settingsLabel
                            )
                        }

                        ModeRow(
                            gameMode = settingsState.gameMode,
                            limit = settingsState.limit,
                            hasKeyboardCursor = keyboard.position == SettingsPosition.MODE,
                            onModeChange = { nextGameMode ->
                                settingsViewModel.setGameMode(nextGameMode)
                                settingsViewModel.checkForGamesWithScore()
                            },
                            onLimitChange = {
                                settingsViewModel.setIsSliderActive(true)
                                settingsViewModel.updateLimit(it)
                            },
                            onLimitChangeFinished = { finishSliderChange() },
                            modifier = Modifier.fillMaxWidth(),
                        )

                        if (!dimens.isCompactHeight) {
                            Text(
                                text = stringResource(R.string.operator_instruction),
                                fontSize = dimens.fonts.settingsLabel,
                                color = MaterialTheme.colorScheme.onPrimary,
                                lineHeight = dimens.fonts.settingsLabel
                            )
                        }

                        if (dimens.isExpandedWidth || dimens.isCompactHeight) {
                            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                                additionRow(Modifier.weight(1f))
                                subtractionRow(Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                                multiplicationRow(Modifier.weight(1f))
                                divisionRow(Modifier.weight(1f))
                            }
                        } else {
                            additionRow(Modifier.fillMaxWidth())
                            subtractionRow(Modifier.fillMaxWidth())
                            multiplicationRow(Modifier.fillMaxWidth())
                            divisionRow(Modifier.fillMaxWidth())
                        }
                    }

                    StartButton(
                        onClick = { startGame() },
                        isEnabled = settingsState.isAdditionEnabled ||
                                settingsState.isSubtractionEnabled ||
                                settingsState.isMultiplicationEnabled ||
                                settingsState.isDivisionEnabled,
                        isClicked = isStartButtonClicked,
                        modifier = Modifier.keyboardCursor(keyboard.position == SettingsPosition.START),
                    )
                }
                ScoreSideSheet(
                    navController = navController,
                    keyboard = keyboard,
                )
                MenuSideSheet(
                    navController = navController,
                    keyboard = keyboard,
                    onShowToast = { toastEvent = it },
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 24.dp, end = 24.dp, bottom = if (dimens.isCompactHeight) 16.dp else 24.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        modifier = Modifier.heightIn(min = dimens.components.button),
                        contentAlignment = Alignment.Center
                    ) {
                        QuickToastHost(event = toastEvent)
                    }
                }
            }
        }
    )

    when (settingsViewModel.popUp.collectAsState().value) {

        SettingsViewModel.PopUp.NotificationPermission -> {
            NotificationPermissionPopUp(
                onDismissRequest = { settingsViewModel.closePopUp() },
                onConfirm = {
                    settingsViewModel.playFeedback(FeedbackType.TAP)
                    openNotificationSettings(context)
                    settingsViewModel.closePopUp()
                },
                onCancel = {
                    settingsViewModel.playFeedback(FeedbackType.TAP)
                    settingsViewModel.closePopUp()
                }
            )
        }

        SettingsViewModel.PopUp.ResetApp -> {
            ResetAppPopUp(
                onDismissRequest = { settingsViewModel.closePopUp() },
                onConfirm = {
                    settingsViewModel.playFeedback(FeedbackType.STOP)
                    gameViewModel.resetGameData()
                    settingsViewModel.resetSettings()
                    NotificationScheduler.cancelNotificationWork(context)
                    resultViewModel.resetStatistics()
                    historyViewModel.resetHistory()
                    mainActivityViewModel.resetMainActivity()
                },
                onCancel = {
                    settingsViewModel.playFeedback(FeedbackType.TAP)
                    settingsViewModel.closePopUp()
                }
            )
        }

        SettingsViewModel.PopUp.Donation -> {
            val noBrowser = stringResource(R.string.no_browser)
            DonationPopUp(
                onDismissRequest = { settingsViewModel.closePopUp() },
                onConfirm = {
                    settingsViewModel.playFeedback(FeedbackType.TAP)
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, "https://ko-fi.com/mental_math".toUri()))
                    } catch (_: ActivityNotFoundException) {
                        Toast.makeText(context, noBrowser, Toast.LENGTH_LONG).show()
                    }
                    settingsViewModel.closePopUp()
                },
                onCancel = {
                    settingsViewModel.playFeedback(FeedbackType.TAP)
                    settingsViewModel.closePopUp()
                }
            )
        }

        null -> {}
    }

    BackHandler {
        (context as? android.app.Activity)?.moveTaskToBack(true)
    }
}
