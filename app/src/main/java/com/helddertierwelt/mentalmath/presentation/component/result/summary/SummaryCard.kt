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

package com.helddertierwelt.mentalmath.presentation.component.result.summary

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModelStoreOwner
import com.helddertierwelt.mentalmath.R
import com.helddertierwelt.mentalmath.data.entity.rangeOf
import com.helddertierwelt.mentalmath.domain.game.Operation
import com.helddertierwelt.mentalmath.domain.game.countProblems
import com.helddertierwelt.mentalmath.domain.settings.AppLocale
import com.helddertierwelt.mentalmath.domain.settings.enums.GameMode
import com.helddertierwelt.mentalmath.domain.settings.enums.ThemeMode
import com.helddertierwelt.mentalmath.presentation.theme.MentalMathTheme
import com.helddertierwelt.mentalmath.presentation.theme.blue
import com.helddertierwelt.mentalmath.presentation.theme.green
import com.helddertierwelt.mentalmath.presentation.theme.red
import com.helddertierwelt.mentalmath.presentation.theme.yellow
import com.helddertierwelt.mentalmath.presentation.viewmodel.ResultViewModel
import com.helddertierwelt.mentalmath.presentation.viewmodel.SettingsViewModel
import kotlin.math.roundToInt

@Composable
fun SummaryCard(
    modifier: Modifier
) {
    val dimens = MentalMathTheme.dimens
    val activity = LocalActivity.current as ViewModelStoreOwner
    val resultViewModel: ResultViewModel = hiltViewModel(activity)
    val settingsViewModel: SettingsViewModel = hiltViewModel(activity)
    val lineHeight = dimens.fonts.resultText / 1.6f
    val themeMode = settingsViewModel.settingsState.collectAsState().value.themeMode

    val statisticsGameRecord =
        if (resultViewModel.showLoadedGameRecord.collectAsState().value) {
            resultViewModel.loadedGameRecord.collectAsState().value
        } else {
            resultViewModel.lastGameRecord.collectAsState().value
        }
    val correctAnswers = statisticsGameRecord.correctAnswers
    val isTraining = statisticsGameRecord.gameMode == GameMode.TRAINING
    val accuracy = formatAccuracy(correctAnswers, statisticsGameRecord.totalAnswers)

    LaunchedEffect(Unit) {
        resultViewModel.loadBestGameScores()
    }

    Card(
        shape = RoundedCornerShape(dimens.components.cardCornerRadius),
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
    ) {
        Column(
            modifier = Modifier.fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp, 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = AppLocale.format(stringResource(R.string.seed), statisticsGameRecord.seed),
                    fontSize = lineHeight,
                    color = MaterialTheme.colorScheme.onPrimary,
                    lineHeight = lineHeight
                )
            }
            HorizontalDivider(
                thickness = dimens.components.dividerThickness,
                color = MaterialTheme.colorScheme.background
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp, 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                ModeColumn(
                    gameMode = statisticsGameRecord.gameMode,
                    limit = statisticsGameRecord.modeLimit
                )

                val additionRangeString = formatRange(statisticsGameRecord.rangeOf(Operation.ADDITION))
                IconTextColumn(
                    statsText = additionRangeString,
                    iconId = R.drawable.addition_24dp,
                    iconColor = green,
                    tooltipText = stringResource(R.string.difficulty_addition)
                )

                val subtractionRangeString = formatRange(statisticsGameRecord.rangeOf(Operation.SUBTRACTION))
                IconTextColumn(
                    statsText = subtractionRangeString,
                    iconId = R.drawable.subtraction_24dp,
                    iconColor = red,
                    tooltipText = stringResource(R.string.difficulty_subtraction)
                )

                val multiplicationRangeString = formatRange(statisticsGameRecord.rangeOf(Operation.MULTIPLICATION))
                IconTextColumn(
                    statsText = multiplicationRangeString,
                    iconId = R.drawable.multiplication_24dp,
                    iconColor = yellow,
                    tooltipText = stringResource(R.string.difficulty_multiplication)
                )

                val divisionRangeString = formatRange(statisticsGameRecord.rangeOf(Operation.DIVISION))
                IconTextColumn(
                    statsText = divisionRangeString,
                    iconId = R.drawable.division_24dp,
                    iconColor = blue,
                    tooltipText = stringResource(R.string.difficulty_division)
                )
            }
            HorizontalDivider(
                thickness = dimens.components.dividerThickness,
                color = MaterialTheme.colorScheme.background
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp, 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                ProgressColumn(
                    gameMode = statisticsGameRecord.gameMode,
                    totalAnswers = statisticsGameRecord.totalAnswers,
                    activeTime = statisticsGameRecord.activeTime
                )
                val trainingProblems = countProblems(statisticsGameRecord.solvedProblems, statisticsGameRecord.modeLimit)
                if (isTraining) {
                    IconTextColumn(
                        statsText = trainingProblems.toString(),
                        iconId = R.drawable.tag_24dp,
                        iconColor = MaterialTheme.colorScheme.onPrimary,
                        tooltipText = stringResource(R.string.problems_completed)
                    )
                }
                IconTextColumn(
                    statsText = correctAnswers.toString(),
                    iconId = R.drawable.check_24dp,
                    iconColor = green,
                    tooltipText = stringResource(R.string.correct_answers)
                )
                IconTextColumn(
                    statsText = (statisticsGameRecord.totalAnswers - correctAnswers).toString(),
                    iconId = R.drawable.close_24dp,
                    iconColor = red,
                    tooltipText = stringResource(R.string.incorrect_answers)
                )

                if (!isTraining) {
                    IconTextColumn(
                        statsText = accuracy,
                        iconId = R.drawable.percent_24dp,
                        iconColor = green,
                        tooltipText = stringResource(R.string.accuracy)
                    )
                }

                val timeDivisor = if (isTraining) trainingProblems else correctAnswers
                val timePerAnswer = if (timeDivisor == 0) "-" else formatTimeWithDecimalSeconds(statisticsGameRecord.activeTime / timeDivisor, stringResource(R.string.second))
                val darkTheme = when (themeMode) {
                    ThemeMode.DARK -> true
                    ThemeMode.LIGHT -> false
                    ThemeMode.SYSTEM -> isSystemInDarkTheme()
                }
                IconTextColumn(
                    statsText = timePerAnswer,
                    iconId = when {
                        isTraining -> R.drawable.timer_per_problem_24dp
                        darkTheme -> R.drawable.timer_dark_24dp
                        else -> R.drawable.timer_light_24dp
                    },
                    iconColor = if (isTraining) MaterialTheme.colorScheme.onPrimary else null,
                    tooltipText = stringResource(if (isTraining) R.string.avg_time_per_problem else R.string.avg_time_per_correct_answer)
                )
            }
            HorizontalDivider(
                thickness = dimens.components.dividerThickness,
                color = MaterialTheme.colorScheme.background
            )
            Spacer(modifier = Modifier.height(8.dp))

            val top10 = resultViewModel.bestGameScores.collectAsState().value
            val rank = top10.indexOfFirst { it.id == statisticsGameRecord.id }
            val top10Rank = if (rank >= 0 && !isTraining) rank + 1 else null
            val scoreText = if (isTraining) {
                formatPercentage(statisticsGameRecord.score)
            } else {
                formatScore(statisticsGameRecord.score)
            }
            ScoreRow(
                score = scoreText,
                rank = top10Rank,
                iconColor = yellow,
                tooltipText = stringResource(R.string.score)
            )
        }
    }
}

fun formatTimeWithDecimalSeconds(
    ms: Long,
    secondUnit: String
): String {
    val seconds = ms / 1000
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val remainingSeconds = seconds % 60

    return buildString {
        if (hours > 0) {
            append("$hours:")
            append(minutes.toString().padStart(2, '0'))
            append(":")
            append(remainingSeconds.toString().padStart(2, '0'))
        } else if (minutes > 0) {
            append("$minutes:")
            append(remainingSeconds.toString().padStart(2, '0'))
        } else {
            val secondsWithDecimal = ms / 1000.0
            if (secondsWithDecimal % 1.0 == 0.0) {
                append("${secondsWithDecimal.toInt()}$secondUnit")
            } else {
                append(AppLocale.format("%.1f$secondUnit", secondsWithDecimal))
            }
        }
    }
}

// "-" if the operation is disabled
fun formatRange(range: IntRange?): String {
    return when {
        range == null -> "-"
        range.first == range.last -> range.first.toString()
        else -> "${range.first}-${range.last}"
    }
}

// "-" if there are no answers
fun formatAccuracy(correctAnswers: Int, totalAnswers: Int): String {
    if (totalAnswers <= 0) return "-"
    return formatPercentage(correctAnswers.toFloat() / totalAnswers * 100f)
}

fun formatPercentage(percentage: Float): String {
    val rounded = percentage.roundToInt()
    return if (kotlin.math.abs(percentage - rounded) < 0.0001f) {
        "$rounded%"
    } else {
        AppLocale.format("%.2f", percentage) + "%"
    }
}

fun formatScore(score: Float, showDecimals: Boolean = false): String {
    return if (showDecimals) {
        AppLocale.format("%,.2f", score * 100)
    } else {
        AppLocale.format("%,d", (score * 100).roundToInt())
    }
}

