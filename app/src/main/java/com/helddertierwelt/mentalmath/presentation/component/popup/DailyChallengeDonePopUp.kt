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

package com.helddertierwelt.mentalmath.presentation.component.popup

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.helddertierwelt.mentalmath.R
import com.helddertierwelt.mentalmath.presentation.theme.MentalMathTheme
import com.helddertierwelt.mentalmath.presentation.theme.green
import com.helddertierwelt.mentalmath.presentation.theme.orange

@Composable
fun DailyChallengeDonePopUp(
    streak: Int,
    description: String,
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    val dimens = MentalMathTheme.dimens
    PopUp(
        title = stringResource(R.string.daily_done_popup_title),
        description = description,
        confirmationText = stringResource(R.string.result_popup_confirmation_text),
        cancelText = stringResource(R.string.ok),
        icon = {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(R.drawable.local_fire_department_24dp),
                    contentDescription = "daily challenge done",
                    tint = orange,
                    modifier = Modifier.size(dimens.icons.popUp)
                )
                val streakFontSize = if (streak >= 100) dimens.fonts.popUpDescription * 1.1f else dimens.fonts.popUpDescription * 1.6f
                Text(
                    text = streak.toString(),
                    fontSize = streakFontSize,
                    lineHeight = streakFontSize,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    softWrap = false,
                    modifier = Modifier.offset(y = dimens.icons.popUp * 0.12f)
                )
            }
        },
        confirmColor = green,
        dismissColor = green,
        onDismissRequest = onDismissRequest,
        onCancel = onCancel,
        onConfirm = onConfirm
    )
}
