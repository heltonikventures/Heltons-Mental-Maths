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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.helddertierwelt.mentalmath.R
import com.helddertierwelt.mentalmath.presentation.theme.MentalMathTheme
import com.helddertierwelt.mentalmath.presentation.theme.green
import com.helddertierwelt.mentalmath.presentation.theme.red

@Composable
fun TrainingDisplay(
    activeTime: Long,
    correctAnswers: Int,
    incorrectAnswers: Int,
) {
    val dimens = MentalMathTheme.dimens

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.padding(end = 24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(R.drawable.check_24dp),
                contentDescription = "correct",
                modifier = Modifier.size(dimens.icons.trainingCorrect),
                tint = green
            )
            Text(
                text = correctAnswers.toString(),
                fontSize = dimens.fonts.gameProgress,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(R.drawable.close_24dp),
                contentDescription = "incorrect",
                modifier = Modifier.size(dimens.icons.trainingIncorrect),
                tint = red
            )
            Text(
                text = incorrectAnswers.toString(),
                fontSize = dimens.fonts.gameProgress,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(R.drawable.timer_24dp),
                contentDescription = "time",
                modifier = Modifier.size(dimens.icons.trainingTimer),
                tint = MaterialTheme.colorScheme.onPrimary
            )
            Text(
                text = formatTime(activeTime),
                fontSize = dimens.fonts.gameProgress,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}
