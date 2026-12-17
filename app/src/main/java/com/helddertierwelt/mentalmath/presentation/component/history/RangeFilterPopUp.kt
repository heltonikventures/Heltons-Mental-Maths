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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.helddertierwelt.mentalmath.R
import com.helddertierwelt.mentalmath.domain.game.Operation
import com.helddertierwelt.mentalmath.presentation.component.settings.CustomRangeSlider
import com.helddertierwelt.mentalmath.presentation.keyboard.RangeFilterPosition
import com.helddertierwelt.mentalmath.presentation.keyboard.keyboardCursor
import com.helddertierwelt.mentalmath.presentation.keyboard.rangeFilterKeyboardInput
import com.helddertierwelt.mentalmath.presentation.keyboard.rememberRangeFilterKeyboard
import com.helddertierwelt.mentalmath.presentation.theme.MentalMathTheme
import com.helddertierwelt.mentalmath.presentation.theme.blue
import com.helddertierwelt.mentalmath.presentation.theme.green
import com.helddertierwelt.mentalmath.presentation.theme.red
import com.helddertierwelt.mentalmath.presentation.theme.yellow

@Composable
fun RangeFilterPopUp(
    operation: Operation,
    startRange: IntRange,
    isOpenedByKeyboard: Boolean,
    onRangeChangeSound: () -> Unit,
    onConfirm: (IntRange) -> Unit,
    onCancel: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    val dimens = MentalMathTheme.dimens
    val startPosition = if (isOpenedByKeyboard) RangeFilterPosition.SLIDER else null
    val keyboard = rememberRangeFilterKeyboard(startPosition)
    var range by remember { mutableStateOf(startRange) }

    val iconId: Int
    val color: Color
    when (operation) {
        Operation.ADDITION -> {
            iconId = R.drawable.addition_24dp
            color = green
        }
        Operation.SUBTRACTION -> {
            iconId = R.drawable.subtraction_24dp
            color = red
        }
        Operation.MULTIPLICATION -> {
            iconId = R.drawable.multiplication_24dp
            color = yellow
        }
        Operation.DIVISION -> {
            iconId = R.drawable.division_24dp
            color = blue
        }
    }

    AlertDialog(
        modifier = Modifier.rangeFilterKeyboardInput(
            keyboard = keyboard,
            range = range,
            onRangeChange = {
                onRangeChangeSound()
                range = it
            },
            onConfirm = { onConfirm(range) },
            onCancel = onCancel,
        ),
        onDismissRequest = onDismissRequest,
        icon = {
            Icon(
                painter = painterResource(iconId),
                contentDescription = "operationIcon",
                modifier = Modifier.size(dimens.icons.cardHeader),
                tint = color
            )
        },
        text = {
            Box(modifier = Modifier.keyboardCursor(keyboard.position == RangeFilterPosition.SLIDER)) {
                CustomRangeSlider(
                    valueRange = 1..9,
                    value = range,
                    onValueChange = {
                        onRangeChangeSound()
                        range = it
                    },
                    onValueChangeFinished = {},
                    isEnabled = true,
                    activeTrackColor = color,
                )
            }
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(
                    containerColor = green,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                ),
                modifier = Modifier.keyboardCursor(keyboard.position == RangeFilterPosition.CONFIRM),
                onClick = { onConfirm(range) }
            ) {
                Text(
                    text = stringResource(R.string.ok),
                    fontSize = dimens.fonts.popUpDescription
                )
            }
        },
        dismissButton = {
            Button(
                colors = ButtonDefaults.buttonColors(
                    containerColor = red,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                ),
                modifier = Modifier.keyboardCursor(keyboard.position == RangeFilterPosition.CANCEL),
                onClick = onCancel
            ) {
                Text(
                    text = stringResource(R.string.cancel),
                    fontSize = dimens.fonts.popUpDescription
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.primary,
        textContentColor = MaterialTheme.colorScheme.onPrimary,
    )
}
