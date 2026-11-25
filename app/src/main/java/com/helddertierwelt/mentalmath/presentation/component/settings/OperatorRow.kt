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

package com.helddertierwelt.mentalmath.presentation.component.settings

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.helddertierwelt.mentalmath.presentation.keyboard.keyboardCursor

@Composable
fun OperatorRow(
    icon: Int,
    color: Color,
    isSelected: Boolean,
    range: IntRange,
    hasKeyboardCursor: Boolean,
    onToggle: () -> Unit,
    onRangeChange: (IntRange) -> Unit,
    onRangeChangeFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.keyboardCursor(hasKeyboardCursor),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OperatorButton(
            icon = icon,
            textColor = color,
            isSelected = isSelected,
            onClick = onToggle,
        )
        Spacer(Modifier.padding(8.dp))
        CustomRangeSlider(
            valueRange = 1..9,
            value = range,
            onValueChange = onRangeChange,
            onValueChangeFinished = onRangeChangeFinished,
            isEnabled = isSelected,
            activeTrackColor = color,
        )
    }
}
