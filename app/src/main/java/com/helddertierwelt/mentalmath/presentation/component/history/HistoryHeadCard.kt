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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.helddertierwelt.mentalmath.R
import com.helddertierwelt.mentalmath.domain.game.Operation
import com.helddertierwelt.mentalmath.domain.settings.enums.GameMode
import com.helddertierwelt.mentalmath.presentation.component.result.summary.formatRange
import com.helddertierwelt.mentalmath.presentation.keyboard.HistoryFilter
import com.helddertierwelt.mentalmath.presentation.keyboard.HistoryKeyboard
import com.helddertierwelt.mentalmath.presentation.keyboard.HistoryPosition
import com.helddertierwelt.mentalmath.presentation.theme.MentalMathTheme
import com.helddertierwelt.mentalmath.presentation.theme.blue
import com.helddertierwelt.mentalmath.presentation.theme.green
import com.helddertierwelt.mentalmath.presentation.theme.red
import com.helddertierwelt.mentalmath.presentation.theme.yellow

@Composable
fun HistoryHeadCard(
    modeFilter: GameMode?,
    operationFilter: Map<Operation, IntRange?>,
    onModeClick: () -> Unit,
    onOperationClick: (Operation) -> Unit,
    onOperationLongClick: (Operation) -> Unit,
    keyboard: HistoryKeyboard,
) {
    val dimens = MentalMathTheme.dimens
    val isOperationFilterActive = operationFilter.isNotEmpty()
    val greyedOut = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.38f)

    fun rangeTextOf(operation: Operation): String? {
        val range = operationFilter[operation]
        return if (range == null) null else formatRange(range)
    }

    Card(
        shape = RoundedCornerShape(topStart = dimens.components.cardCornerRadius, topEnd = dimens.components.cardCornerRadius),
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilterIcon(
                iconId = modeFilter?.icon ?: R.drawable.tune_24dp,
                tint = MaterialTheme.colorScheme.onPrimary,
                isMarked = modeFilter != null,
                hasKeyboardCursor = keyboard.position == HistoryPosition.Filter(HistoryFilter.MODE),
                onClick = onModeClick
            )
            FilterIcon(
                iconId = R.drawable.addition_24dp,
                tint = if (!isOperationFilterActive || Operation.ADDITION in operationFilter) green else greyedOut,
                isMarked = Operation.ADDITION in operationFilter,
                hasKeyboardCursor = keyboard.position == HistoryPosition.Filter(HistoryFilter.ADDITION),
                onClick = { onOperationClick(Operation.ADDITION) },
                onLongClick = { onOperationLongClick(Operation.ADDITION) },
                rangeText = rangeTextOf(Operation.ADDITION)
            )
            FilterIcon(
                iconId = R.drawable.subtraction_24dp,
                tint = if (!isOperationFilterActive || Operation.SUBTRACTION in operationFilter) red else greyedOut,
                isMarked = Operation.SUBTRACTION in operationFilter,
                hasKeyboardCursor = keyboard.position == HistoryPosition.Filter(HistoryFilter.SUBTRACTION),
                onClick = { onOperationClick(Operation.SUBTRACTION) },
                onLongClick = { onOperationLongClick(Operation.SUBTRACTION) },
                rangeText = rangeTextOf(Operation.SUBTRACTION)
            )
            FilterIcon(
                iconId = R.drawable.multiplication_24dp,
                tint = if (!isOperationFilterActive || Operation.MULTIPLICATION in operationFilter) yellow else greyedOut,
                isMarked = Operation.MULTIPLICATION in operationFilter,
                hasKeyboardCursor = keyboard.position == HistoryPosition.Filter(HistoryFilter.MULTIPLICATION),
                onClick = { onOperationClick(Operation.MULTIPLICATION) },
                onLongClick = { onOperationLongClick(Operation.MULTIPLICATION) },
                rangeText = rangeTextOf(Operation.MULTIPLICATION)
            )
            FilterIcon(
                iconId = R.drawable.division_24dp,
                tint = if (!isOperationFilterActive || Operation.DIVISION in operationFilter) blue else greyedOut,
                isMarked = Operation.DIVISION in operationFilter,
                hasKeyboardCursor = keyboard.position == HistoryPosition.Filter(HistoryFilter.DIVISION),
                onClick = { onOperationClick(Operation.DIVISION) },
                onLongClick = { onOperationLongClick(Operation.DIVISION) },
                rangeText = rangeTextOf(Operation.DIVISION)
            )
            Icon(
                painter = painterResource(R.drawable.star_24dp),
                contentDescription = "modeIcon",
                modifier = Modifier
                    .padding(6.dp)
                    .size(dimens.icons.cardHeader),
                tint = yellow
            )
        }
    }
}