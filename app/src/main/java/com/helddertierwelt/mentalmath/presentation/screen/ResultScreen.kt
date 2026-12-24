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

import android.content.Intent
import android.graphics.Bitmap
import android.util.Log
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModelStoreOwner
import androidx.navigation.NavController
import com.helddertierwelt.mentalmath.R
import com.helddertierwelt.mentalmath.data.entity.toGameConfig
import com.helddertierwelt.mentalmath.domain.feedback.FeedbackType
import com.helddertierwelt.mentalmath.domain.game.DailyChallenge
import com.helddertierwelt.mentalmath.domain.result.GameResultInfoGenerator.getGamePopUpInfo
import com.helddertierwelt.mentalmath.domain.result.GameResultInfoGenerator.getGameResultType
import com.helddertierwelt.mentalmath.domain.result.GameResultType
import com.helddertierwelt.mentalmath.domain.settings.AppLocale
import com.helddertierwelt.mentalmath.domain.settings.LinkGame
import com.helddertierwelt.mentalmath.domain.settings.SettingsLinkUtil
import com.helddertierwelt.mentalmath.domain.settings.enums.GameMode
import com.helddertierwelt.mentalmath.domain.settings.enums.NotificationMode
import com.helddertierwelt.mentalmath.presentation.component.popup.DailyChallengeDonePopUp
import com.helddertierwelt.mentalmath.presentation.component.popup.LinkGameResultPopUp
import com.helddertierwelt.mentalmath.presentation.component.popup.MemoryCompletedPopUp
import com.helddertierwelt.mentalmath.presentation.component.popup.SurvivalCompletedPopUp
import com.helddertierwelt.mentalmath.presentation.component.popup.TrainingCompletedPopUp
import com.helddertierwelt.mentalmath.presentation.component.result.DoneButton
import com.helddertierwelt.mentalmath.presentation.component.result.ResultTopBar
import com.helddertierwelt.mentalmath.presentation.component.result.problems.ProblemsCard
import com.helddertierwelt.mentalmath.presentation.component.result.summary.SummaryCard
import com.helddertierwelt.mentalmath.presentation.component.result.summary.formatScore
import com.helddertierwelt.mentalmath.presentation.keyboard.ResultPosition
import com.helddertierwelt.mentalmath.presentation.keyboard.keyboardCursor
import com.helddertierwelt.mentalmath.presentation.keyboard.rememberResultKeyboard
import com.helddertierwelt.mentalmath.presentation.keyboard.resultKeyboardInput
import com.helddertierwelt.mentalmath.presentation.theme.MentalMathTheme
import com.helddertierwelt.mentalmath.presentation.viewmodel.ResultViewModel
import com.helddertierwelt.mentalmath.presentation.viewmodel.SettingsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun ResultScreen(
    navController: NavController,
) {
    val context = LocalContext.current
    val dimens = MentalMathTheme.dimens
    val coroutineScope = rememberCoroutineScope()

    // viewModels
    val viewModelStoreOwner = LocalActivity.current as ViewModelStoreOwner
    val resultViewModel: ResultViewModel = hiltViewModel(viewModelStoreOwner)
    val settingsViewModel: SettingsViewModel = hiltViewModel(viewModelStoreOwner)

    // variables
    val keyboard = rememberResultKeyboard()
    val shareChallengeText = stringResource(R.string.share_challenge)
    val shareDailyChallengeText = stringResource(R.string.share_daily_challenge)
    val shareCompletedTrainingText = stringResource(R.string.share_completed_training)
    val summaryCardLayer = rememberGraphicsLayer()
    val scrollState = rememberScrollState()
    val navigatedFromHistory = resultViewModel.navigatedFromHistory.collectAsState().value
    val showLoadedGameRecord = resultViewModel.showLoadedGameRecord.collectAsState().value
    val resultGameRecord =
        if (showLoadedGameRecord) {
            resultViewModel.loadedGameRecord.collectAsState().value
        } else {
            resultViewModel.lastGameRecord.collectAsState().value
        }

    val isTraining = resultGameRecord.gameMode == GameMode.TRAINING
    val isDailyGame = DailyChallenge.isDailyGame(resultGameRecord.toGameConfig(), resultGameRecord.startedAt)
    val dailyDate = DailyChallenge.dateOf(resultGameRecord.seed)
    val dailyDateText = if (dailyDate != null) {
        dailyDate.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(AppLocale.westernDigits))
    } else {
        ""
    }

    // variables for PopUps
    val popUp = resultViewModel.popUps.collectAsState().value.firstOrNull()
    val seed by resultViewModel.seedFromLink.collectAsState()
    val linkScore = resultViewModel.scoreFromLink.collectAsState().value
    val currentScore = resultViewModel.lastGameRecord.collectAsState().value.score

    suspend fun shareSummaryCard(shareText: String) {
        try {
            val imageBitmap = summaryCardLayer.toImageBitmap()
            val imageUri = withContext(Dispatchers.IO) {
                val bitmap = imageBitmap.asAndroidBitmap().copy(Bitmap.Config.ARGB_8888, false)
                val cachePath = File(context.cacheDir, "images")
                cachePath.mkdirs()
                val file = File(cachePath, "shared_image.png")
                FileOutputStream(file).use { stream ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
                }
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            }
            Log.d("ResultScreen", "Sharing result: $shareText")
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, imageUri)
                putExtra(Intent.EXTRA_TEXT, shareText)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share Score"))
        } catch (e: Exception) {
            Log.e("ResultScreen", "Error when sharing result", e)
        }
    }

    fun createChallengeLink(): String {
        val challengerScore = if (isTraining) null else resultGameRecord.score
        return SettingsLinkUtil.createLink(LinkGame(resultGameRecord.toGameConfig(), challengerScore))
    }

    fun shareChallenge() {
        resultViewModel.playFeedback(FeedbackType.TAP)
        val shareText = if (isTraining) {
            AppLocale.format(shareCompletedTrainingText, resultGameRecord.seed, createChallengeLink())
        } else if (isDailyGame) {
            AppLocale.format(
                shareDailyChallengeText,
                dailyDateText,
                formatScore(resultGameRecord.score),
                resultGameRecord.seed,
                createChallengeLink()
            )
        } else {
            AppLocale.format(
                shareChallengeText,
                formatScore(resultGameRecord.score),
                resultGameRecord.seed,
                createChallengeLink()
            )
        }
        coroutineScope.launch {
            shareSummaryCard(shareText)
        }
    }

    fun navigateBack() {
        if (navigatedFromHistory) {
            resultViewModel.setNavigatedFromHistory(false)
            navController.navigate("history") {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        } else {
            navController.navigate("settings") {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    fun finishResult() {
        resultViewModel.playFeedback(FeedbackType.TAP)
        navigateBack()
    }

    val summaryCard = @Composable { cardModifier: Modifier ->
        SummaryCard(
            modifier = cardModifier.drawWithContent {
                summaryCardLayer.record { this@drawWithContent.drawContent() }
                drawLayer(summaryCardLayer)
            }
        )
    }

    val problemsCard = @Composable {
        ProblemsCard(
            solvedProblems = resultGameRecord.solvedProblems,
            gameMode = resultGameRecord.gameMode,
            modeLimit = resultGameRecord.modeLimit,
            keyboard = keyboard,
            onDonationClickSound = { resultViewModel.playFeedback(FeedbackType.TAP) },
        )
    }

    val doneButton = @Composable {
        DoneButton(
            buttonTextId = R.string.done,
            modifier = Modifier.keyboardCursor(keyboard.position == ResultPosition.DONE),
            onClick = { finishResult() }
        )
    }

    Scaffold(
        modifier = Modifier.resultKeyboardInput(
            keyboard = keyboard,
            scrollState = scrollState,
            onDone = { finishResult() },
            onShare = { shareChallenge() },
        ),
        topBar = {
            ResultTopBar(
                R.string.result,
                onShareClick = { shareChallenge() },
                keyboard = keyboard,
            )
        },
        contentWindowInsets = if (dimens.isCompactHeight) {
            ScaffoldDefaults.contentWindowInsets.only(WindowInsetsSides.Horizontal)
        } else {
            ScaffoldDefaults.contentWindowInsets
        },
        content = { padding ->
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                color = MaterialTheme.colorScheme.background
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = if (dimens.isCompactHeight) 16.dp else 24.dp),
                ) {
                    if (dimens.isExpandedWidth || dimens.isCompactHeight) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(24.dp)
                        ) {
                            BoxWithConstraints(modifier = Modifier.weight(1f)) {
                                val cardMinHeight = if (dimens.isCompactHeight) maxHeight else 0.dp
                                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                    summaryCard(Modifier.heightIn(min = cardMinHeight))
                                }
                            }
                            if (dimens.isCompactHeight) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .verticalScroll(scrollState)
                                    ) {
                                        problemsCard()
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                    doneButton()
                                }
                            } else {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .verticalScroll(scrollState)
                                ) {
                                    problemsCard()
                                }
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .verticalScroll(scrollState)
                                .fillMaxWidth()
                                .weight(1f),
                            verticalArrangement = Arrangement.Top,
                            horizontalAlignment = Alignment.Start
                        ) {
                            summaryCard(Modifier)
                            Spacer(modifier = Modifier.height(24.dp))
                            problemsCard()
                        }
                    }
                    if (!dimens.isCompactHeight) {
                        Spacer(modifier = Modifier.height(24.dp))
                        doneButton()
                    }
                }
            }
        }
    )

    var screenOpenFeedbackChecked by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!screenOpenFeedbackChecked) {
            screenOpenFeedbackChecked = true
            if (!showLoadedGameRecord && popUp == null) {
                resultViewModel.playResultFeedback()
            }
        }
    }

    var currentPopUpFeedbackPlayed by rememberSaveable(popUp) { mutableStateOf(false) }
    fun playPopUpFeedback(feedbackType: FeedbackType) {
        if (!currentPopUpFeedbackPlayed) {
            currentPopUpFeedbackPlayed = true
            resultViewModel.playDelayedFeedback(feedbackType)
        }
    }

    when (popUp) {
        ResultViewModel.PopUp.SurvivalCompleted -> {
            LaunchedEffect(popUp) { playPopUpFeedback(FeedbackType.RESULT_PERFECT) }
            SurvivalCompletedPopUp(
                onDismissRequest = { resultViewModel.closePopUp(popUp) },
                onConfirm = {
                    resultViewModel.playFeedback(FeedbackType.TAP)
                    resultViewModel.closePopUp(popUp)
                }
            )
        }

        ResultViewModel.PopUp.MemoryCompleted -> {
            LaunchedEffect(popUp) { playPopUpFeedback(FeedbackType.RESULT_PERFECT) }
            MemoryCompletedPopUp(
                onDismissRequest = { resultViewModel.closePopUp(popUp) },
                onConfirm = {
                    resultViewModel.playFeedback(FeedbackType.TAP)
                    resultViewModel.closePopUp(popUp)
                }
            )
        }

        ResultViewModel.PopUp.TrainingCompleted -> {
            LaunchedEffect(popUp) { playPopUpFeedback(FeedbackType.RESULT_PERFECT) }
            TrainingCompletedPopUp(
                onDismissRequest = { resultViewModel.closePopUp(popUp) },
                onConfirm = {
                    resultViewModel.playFeedback(FeedbackType.TAP)
                    resultViewModel.closePopUp(popUp)
                }
            )
        }

        ResultViewModel.PopUp.DailyChallengeDone -> {
            val dailyStreak = resultViewModel.dailyStreak.collectAsState().value
            val streakText = if (dailyStreak == 1) {
                stringResource(R.string.daily_streak_one)
            } else {
                AppLocale.format(stringResource(R.string.daily_streak_other), dailyStreak)
            }

            LaunchedEffect(popUp) {
                if (!currentPopUpFeedbackPlayed) {
                    currentPopUpFeedbackPlayed = true
                    resultViewModel.playResultFeedback()
                }
            }
            val notificationMode = settingsViewModel.settingsState.collectAsState().value.notificationMode
            val doneDescription = AppLocale.format(
                stringResource(R.string.daily_done_popup_description),
                dailyDateText,
                formatScore(currentScore),
                streakText
            )
            val reminderTip = stringResource(R.string.daily_done_popup_reminder_tip)

            DailyChallengeDonePopUp(
                streak = dailyStreak,
                description = if (notificationMode == NotificationMode.DAILY) {
                    doneDescription
                } else {
                    "$doneDescription\n\n$reminderTip"
                },
                onDismissRequest = { resultViewModel.closePopUp(popUp) },
                onCancel = {
                    resultViewModel.playFeedback(FeedbackType.TAP)
                    resultViewModel.closePopUp(popUp)
                },
                onConfirm = { shareChallenge() }
            )
        }

        ResultViewModel.PopUp.LinkGameResult -> {
            val showScoreDecimals = linkScore != null &&
                formatScore(currentScore) == formatScore(linkScore) &&
                getGameResultType(currentScore, linkScore) != GameResultType.DRAW
            val gamePopUpInfo = getGamePopUpInfo(currentScore, linkScore, seed, showScoreDecimals)
            val shareMessage = if (linkScore == null) {
                AppLocale.format(stringResource(R.string.result_share_message_waiting), formatScore(currentScore), seed)
            } else {
                AppLocale.format(
                    stringResource(R.string.result_share_message),
                    formatScore(currentScore, showScoreDecimals),
                    formatScore(linkScore, showScoreDecimals),
                    seed
                )
            }
            LaunchedEffect(popUp) { playPopUpFeedback(gamePopUpInfo.feedbackType) }
            LinkGameResultPopUp(
                gameResultInfo = gamePopUpInfo,
                onDismissRequest = { resultViewModel.closePopUp(popUp) },
                onCancel = {
                    resultViewModel.playFeedback(FeedbackType.TAP)
                    resultViewModel.closePopUp(popUp)
                },
                onConfirm = {
                    resultViewModel.playFeedback(FeedbackType.TAP)
                    coroutineScope.launch {
                        shareSummaryCard(shareMessage)
                    }
                }
            )
        }
        null -> {}
    }

    val backPressedDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
    DisposableEffect(Unit) {
        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                navigateBack()
            }
        }
        backPressedDispatcher?.addCallback(callback)
        onDispose { callback.remove() }
    }
}
