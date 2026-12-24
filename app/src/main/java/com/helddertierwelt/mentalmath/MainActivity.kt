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

package com.helddertierwelt.mentalmath

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.helddertierwelt.mentalmath.data.notification.EXTRA_DAILY_REMINDER
import com.helddertierwelt.mentalmath.data.notification.EXTRA_DAILY_REMINDER_DATE
import com.helddertierwelt.mentalmath.domain.feedback.FeedbackType
import com.helddertierwelt.mentalmath.domain.game.DailyChallenge
import com.helddertierwelt.mentalmath.domain.settings.SettingsLinkUtil.deserialize
import com.helddertierwelt.mentalmath.domain.settings.SettingsLinkUtil.isValidQueryParameter
import com.helddertierwelt.mentalmath.domain.settings.enums.GameMode
import com.helddertierwelt.mentalmath.domain.settings.enums.ThemeMode
import com.helddertierwelt.mentalmath.presentation.component.popup.AlreadyPlayedPopUp
import com.helddertierwelt.mentalmath.presentation.component.popup.DailyNotAvailablePopUp
import com.helddertierwelt.mentalmath.presentation.component.popup.DailyReminderPopUp
import com.helddertierwelt.mentalmath.presentation.component.popup.DeepLinkPopUp
import com.helddertierwelt.mentalmath.presentation.screen.Navigation
import com.helddertierwelt.mentalmath.presentation.theme.MentalMathTheme
import com.helddertierwelt.mentalmath.presentation.viewmodel.GameViewModel
import com.helddertierwelt.mentalmath.presentation.viewmodel.MainActivityViewModel
import com.helddertierwelt.mentalmath.presentation.viewmodel.ResultViewModel
import com.helddertierwelt.mentalmath.presentation.viewmodel.SettingsViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.time.LocalDate

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val gameViewModel: GameViewModel by viewModels()
    private val settingsViewModel: SettingsViewModel by viewModels()
    private val resultViewModel: ResultViewModel by viewModels()
    private val mainActivityViewModel: MainActivityViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // Splash Screen as long as settings are loading
        installSplashScreen().apply {
            setKeepOnScreenCondition {
                !settingsViewModel.isLoaded.value
            }
        }
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            lifecycleScope.launch {
                if (intent.getBooleanExtra(EXTRA_DAILY_REMINDER, false)) {
                    handleDailyReminderIntent(intent)
                } else if (intent.data != null) {
                    handleDeepLinkIntent(intent)
                }
            }
        }
        enableEdgeToEdge()
        setContent {
            lifecycle.addObserver(gameViewModel)
            val navController = rememberNavController()
            val settings by settingsViewModel.settingsState.collectAsState()
            MentalMathTheme(themeMode = settings.themeMode) {

                // set system bar colors
                val darkTheme =
                    when (settingsViewModel.settingsState.collectAsState().value.themeMode) {
                        ThemeMode.DARK -> true
                        ThemeMode.LIGHT -> false
                        ThemeMode.SYSTEM -> isSystemInDarkTheme()
                    }

                // deprecated API systemUiController
                val systemUiController = rememberSystemUiController()
                val navBarColor = MaterialTheme.colorScheme.background
                SideEffect {
                    systemUiController.setNavigationBarColor(
                        color = navBarColor,
                        darkIcons = !darkTheme
                    )
                    systemUiController.setStatusBarColor(
                        color = Color.Transparent,
                        darkIcons = !darkTheme
                    )
                }

                Navigation(
                    navController = navController
                )
                when (val popUp = mainActivityViewModel.popUp.collectAsState().value) {
                    // App link pop up
                    is MainActivityViewModel.PopUp.DeepLink -> {
                        val linkGame = popUp.linkGame
                        DeepLinkPopUp(
                            linkScore = linkGame.challengerScore,
                            isDailyChallenge = popUp.isDailyChallenge,
                            isTraining = linkGame.config.gameMode == GameMode.TRAINING,
                            onDismissRequest = { mainActivityViewModel.closePopUp() },
                            onConfirm = {
                                resultViewModel.closeAllPopUps()
                                resultViewModel.prepareGameFromLink(linkGame)
                                mainActivityViewModel.playFeedback(FeedbackType.START)
                                navController.navigate("game") {
                                    popUpTo(0) { inclusive = true }
                                    launchSingleTop = true
                                }
                                gameViewModel.startGame(
                                    linkGame.config,
                                    settingsViewModel.settingsState.value,
                                    isLinkGame = true
                                )
                                mainActivityViewModel.closePopUp()
                            },
                            onCancel = {
                                mainActivityViewModel.playFeedback(FeedbackType.TAP)
                                mainActivityViewModel.closePopUp()
                            }
                        )
                    }

                    // Already played pop up
                    MainActivityViewModel.PopUp.AlreadyPlayed -> {
                        AlreadyPlayedPopUp(
                            onDismissRequest = { mainActivityViewModel.closePopUp() },
                            onConfirm = {
                                mainActivityViewModel.playFeedback(FeedbackType.TAP)
                                mainActivityViewModel.closePopUp()
                            }
                        )
                    }

                    // Daily challenge not available yet pop up
                    MainActivityViewModel.PopUp.DailyNotAvailable -> {
                        DailyNotAvailablePopUp(
                            onDismissRequest = { mainActivityViewModel.closePopUp() },
                            onConfirm = {
                                mainActivityViewModel.playFeedback(FeedbackType.TAP)
                                mainActivityViewModel.closePopUp()
                            }
                        )
                    }

                    // Daily challenge reminder pop up
                    is MainActivityViewModel.PopUp.DailyReminder -> {
                        DailyReminderPopUp(
                            expiredDate = popUp.expiredDate,
                            onDismissRequest = { mainActivityViewModel.closePopUp() },
                            onConfirm = {
                                resultViewModel.closeAllPopUps()
                                mainActivityViewModel.playFeedback(FeedbackType.START)
                                navController.navigate("game") {
                                    popUpTo(0) { inclusive = true }
                                    launchSingleTop = true
                                }
                                gameViewModel.startGame(
                                    DailyChallenge.configFor(LocalDate.now()),
                                    settingsViewModel.settingsState.value
                                )
                                mainActivityViewModel.closePopUp()
                            },
                            onCancel = {
                                mainActivityViewModel.playFeedback(FeedbackType.TAP)
                                mainActivityViewModel.closePopUp()
                            }
                        )
                    }

                    null -> {}
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        Log.d("DeepLink", "onNewIntent called. Intent: $intent")
        super.onNewIntent(intent)
        lifecycleScope.launch {
            if (intent.getBooleanExtra(EXTRA_DAILY_REMINDER, false)) {
                handleDailyReminderIntent(intent)
            } else if (intent.data != null) {
                handleDeepLinkIntent(intent)
            }
        }
    }

    private suspend fun handleDailyReminderIntent(intent: Intent) {
        val dailyStatus = settingsViewModel.loadDailyStatus()
        if (dailyStatus.isPlayable) {
            val reminderDate = intent.getStringExtra(EXTRA_DAILY_REMINDER_DATE)?.let { LocalDate.parse(it) }
            val isExpired = reminderDate != null && reminderDate < dailyStatus.today && dailyStatus.streak == 0
            val expiredDate = if (isExpired) reminderDate else null
            mainActivityViewModel.showPopUp(MainActivityViewModel.PopUp.DailyReminder(expiredDate))
        }
    }


    private suspend fun handleDeepLinkIntent(intent: Intent?) {
        val data = intent?.data
        val encodedSettingsString = data?.getQueryParameter("s")
        if (encodedSettingsString != null && isValidQueryParameter(encodedSettingsString)) {
            val linkGame = deserialize(encodedSettingsString)
            val dailyDate = DailyChallenge.dailyDateOf(linkGame.config)
            val today = LocalDate.now()
            val isDailyFromFuture = dailyDate != null && dailyDate > today
            val isTodaysDaily = dailyDate == today
            val isTraining = linkGame.config.gameMode == GameMode.TRAINING
            val wasAlreadyPlayed = settingsViewModel.wasAlreadyPlayed(linkGame.config) ||
                    (isTodaysDaily && !settingsViewModel.loadDailyStatus().isPlayable)

            val popUp = when {
                isDailyFromFuture -> MainActivityViewModel.PopUp.DailyNotAvailable
                wasAlreadyPlayed && !isTraining -> MainActivityViewModel.PopUp.AlreadyPlayed
                else -> MainActivityViewModel.PopUp.DeepLink(linkGame, isDailyChallenge = isTodaysDaily)
            }
            mainActivityViewModel.showPopUp(popUp)

        } else {
            Log.d("DeepLink", "SettingsString is invalid or missing.")
        }
    }
}