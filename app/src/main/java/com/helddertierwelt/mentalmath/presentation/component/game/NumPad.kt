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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.helddertierwelt.mentalmath.domain.settings.enums.InputDirectionMode
import com.helddertierwelt.mentalmath.presentation.theme.MentalMathTheme

@Composable
fun NumPad(
    upperNumberRow: IntRange,
    lowerNumberRow: IntRange,
    inputDirectionMode: InputDirectionMode,
    isInputLocked: Boolean,
    isInputEmpty: Boolean,
    isEnterEnabled: Boolean,
    onNumberPress: () -> Unit,
    onBackspacePress: () -> Unit,
    onNumberClick: (Int) -> Unit,
    onBackspaceClick: () -> Unit,
    onEnterClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = MentalMathTheme.dimens
    val keySpacing = if (dimens.isCompactHeight) 6.dp else 8.dp

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(keySpacing, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(keySpacing)
            ) {
                upperNumberRow.forEach { number ->
                    NumberButton(
                        number = number,
                        onPress = onNumberPress,
                        isInputLocked = isInputLocked,
                        onClick = { onNumberClick(number) },
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(keySpacing)
            ) {
                (4..6).forEach { number ->
                    NumberButton(
                        number = number,
                        onPress = onNumberPress,
                        isInputLocked = isInputLocked,
                        onClick = { onNumberClick(number) },
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(keySpacing)
            ) {
                lowerNumberRow.forEach { number ->
                    NumberButton(
                        number = number,
                        onPress = onNumberPress,
                        isInputLocked = isInputLocked,
                        onClick = { onNumberClick(number) },
                    )
                }
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(keySpacing)
        ) {
            BackspaceButton(
                onPress = onBackspacePress,
                isInputLocked = isInputLocked,
                onClick = onBackspaceClick,
                inputDirectionMode = inputDirectionMode,
            )
            NumberButton(
                number = 0,
                onPress = onNumberPress,
                isInputLocked = isInputLocked,
                onClick = { onNumberClick(0) },
            )
            EnterButton(
                onClick = onEnterClick,
                enabled = isEnterEnabled,
                isInputEmpty = isInputEmpty,
                isInputLocked = isInputLocked,
            )
        }
    }
}
