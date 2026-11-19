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

package com.helddertierwelt.mentalmath.presentation.component.history

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.helddertierwelt.mentalmath.R
import com.helddertierwelt.mentalmath.data.entity.GameRecord
import com.helddertierwelt.mentalmath.data.entity.rangeOf
import com.helddertierwelt.mentalmath.domain.game.GameLimits
import com.helddertierwelt.mentalmath.domain.game.Operation
import com.helddertierwelt.mentalmath.domain.game.memoryTimeText
import com.helddertierwelt.mentalmath.domain.game.retriesText
import com.helddertierwelt.mentalmath.domain.settings.enums.GameMode
import com.helddertierwelt.mentalmath.presentation.component.result.summary.formatPercentage
import com.helddertierwelt.mentalmath.presentation.component.result.summary.formatRange
import com.helddertierwelt.mentalmath.presentation.component.result.summary.formatScore
import com.helddertierwelt.mentalmath.presentation.theme.MentalMathTheme

@Composable
fun HistoryEntriesCard(
    gameRecords: List<GameRecord>,
    onClick: (Int) -> Unit,
    isEnabled: Boolean = true,
    currentSortMode: SortMode,
    modeFilter: GameMode?,
    operationFilter: Set<Operation>,
) {
    val dimens = MentalMathTheme.dimens
    fun sortGameRecords(records: List<GameRecord>, ascending: Boolean): List<GameRecord> {
        val descending = records.sortedWith(
            compareBy<GameRecord> { it.gameMode }
                .thenByDescending { it.modeLimit }
                .thenByDescending { it.additionRangeEnd }
                .thenByDescending { it.additionRangeStart }
                .thenByDescending { it.subtractionRangeEnd }
                .thenByDescending { it.subtractionRangeStart }
                .thenByDescending { it.multiplicationRangeEnd }
                .thenByDescending { it.multiplicationRangeStart }
                .thenByDescending { it.divisionRangeEnd }
                .thenByDescending { it.divisionRangeStart }
                .thenByDescending { it.activeScore }
        )
        return if (ascending) descending.asReversed() else descending
    }

    val filteredGameRecords = gameRecords.filter { game ->
        val activeOperations = Operation.entries.filter { game.rangeOf(it) != null }.toSet()
        val modeMatches = modeFilter == null || game.gameMode == modeFilter
        val operationsMatch = operationFilter.isEmpty() || activeOperations == operationFilter
        modeMatches && operationsMatch
    }

    val gameRecordsForHistory = when (currentSortMode) {
        SortMode.TIME_DESCENDING -> filteredGameRecords
        SortMode.TIME_ASCENDING -> filteredGameRecords.asReversed()
        SortMode.SETTINGS_DESCENDING -> sortGameRecords(filteredGameRecords, ascending = false)
        SortMode.SETTINGS_ASCENDING -> sortGameRecords(filteredGameRecords, ascending = true)
    }
    Card(
        shape = RoundedCornerShape(bottomStart = dimens.components.cardCornerRadius, bottomEnd = dimens.components.cardCornerRadius),
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (gameRecordsForHistory.isEmpty()) {
                val emptyTextId = if (gameRecords.isEmpty()) R.string.no_games else R.string.no_matching_games
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = stringResource(emptyTextId),
                        fontSize = dimens.fonts.historyEntry,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            } else {
                gameRecordsForHistory.forEachIndexed { index, game ->
                    val limit = when (game.gameMode) {
                        GameMode.PROBLEMS -> "${game.modeLimit * GameLimits.PROBLEMS_PER_LIMIT}"
                        GameMode.TIMED -> "${game.modeLimit * GameLimits.TIMED_MINUTES_PER_LIMIT}:00"
                        GameMode.SURVIVAL -> "${game.modeLimit * GameLimits.SURVIVAL_SECONDS_PER_LIMIT}${stringResource(R.string.second)}"
                        GameMode.MEMORY -> "${memoryTimeText(game.modeLimit)}${stringResource(R.string.second)}"
                        GameMode.TRAINING -> "${retriesText(game.modeLimit)}↻"
                    }
                    val rangeStrings = listOf(
                        formatRange(game.rangeOf(Operation.ADDITION)),
                        formatRange(game.rangeOf(Operation.SUBTRACTION)),
                        formatRange(game.rangeOf(Operation.MULTIPLICATION)),
                        formatRange(game.rangeOf(Operation.DIVISION))
                    )
                    val scoreString = if (game.gameMode == GameMode.TRAINING) {
                        formatPercentage(game.activeScore)
                    } else {
                        formatScore(game.activeScore)
                    }
                    val allStrings = listOf(limit) + rangeStrings + scoreString

                    if (index > 0) {
                        HorizontalDivider(
                            thickness = dimens.components.dividerThickness,
                            color = MaterialTheme.colorScheme.background
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .clip(RoundedCornerShape(dimens.components.cornerRadius))
                            .clickable(enabled = isEnabled) { onClick(game.id) }
                    ) {
                        allStrings.forEach { textContent ->
                            Text(
                                text = textContent,
                                modifier = Modifier.weight(1f),
                                fontSize = dimens.fonts.historyEntry,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}