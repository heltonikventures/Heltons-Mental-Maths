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

package com.helddertierwelt.mentalmath.presentation.component.game

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.helddertierwelt.mentalmath.R
import com.helddertierwelt.mentalmath.domain.game.GameLimits
import com.helddertierwelt.mentalmath.domain.game.GameState
import com.helddertierwelt.mentalmath.domain.settings.enums.GameMode
import com.helddertierwelt.mentalmath.presentation.theme.MentalMathTheme
import com.helddertierwelt.mentalmath.presentation.theme.red

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameTopBar(
    gameState: GameState,
    isProblemHidden: Boolean,
    onClose: () -> Unit,
) {
    val dimens = MentalMathTheme.dimens

    TopAppBar(
        expandedHeight = dimens.components.topBarHeight,
        title = {},
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        navigationIcon = {
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .padding(start = 16.dp)
                    .size(if (gameState.gameMode == GameMode.TRAINING) dimens.icons.finishTraining else dimens.icons.quitGame)
            ) {
                if (gameState.gameMode == GameMode.TRAINING) {
                    Icon(
                        painter = painterResource(R.drawable.sports_score_24dp),
                        contentDescription = "finish",
                        modifier = Modifier.fillMaxSize(),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.close_24dp),
                        contentDescription = "close",
                        modifier = Modifier.fillMaxSize(),
                        tint = red
                    )
                }
            }
        },
        actions = {
            when (gameState.gameMode) {

                GameMode.PROBLEMS -> {
                    val totalTasks = gameState.modeLimit * GameLimits.PROBLEMS_PER_LIMIT
                    val answeredTasks = gameState.totalAnswers

                    Text(
                        text = "$answeredTasks/$totalTasks",
                        fontSize = dimens.fonts.gameProgress,
                        modifier = Modifier.padding(end = 24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }

                GameMode.TIMED -> {
                    CountdownDisplay(
                        time = gameState.modeLimit * GameLimits.TIMED_MINUTES_PER_LIMIT * 60_000L,
                        activeTime = gameState.activeTime,
                    )
                }

                GameMode.SURVIVAL -> {
                    SurvivalDisplay(
                        timeLeft = gameState.survivalTimeLeft,
                        totalAnswers = gameState.totalAnswers,
                        lives = gameState.lives,
                    )
                }

                GameMode.MEMORY -> {
                    MemoryDisplay(
                        isProblemHidden = isProblemHidden,
                        lives = gameState.lives,
                    )
                }

                GameMode.TRAINING -> {
                    TrainingDisplay(
                        activeTime = gameState.activeTime,
                        correctAnswers = gameState.correctAnswers,
                        incorrectAnswers = gameState.totalAnswers - gameState.correctAnswers,
                    )
                }
            }
        },
    )
}