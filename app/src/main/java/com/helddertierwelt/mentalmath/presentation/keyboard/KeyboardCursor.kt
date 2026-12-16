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

package com.helddertierwelt.mentalmath.presentation.keyboard

import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.helddertierwelt.mentalmath.presentation.theme.MentalMathTheme

fun Modifier.keyboardCursor(isVisible: Boolean): Modifier = composed {
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val color = MaterialTheme.colorScheme.onPrimary
    val cornerRadius = MentalMathTheme.dimens.components.cornerRadius

    LaunchedEffect(isVisible) {
        if (isVisible) {
            bringIntoViewRequester.bringIntoView()
        }
    }

    Modifier
        .bringIntoViewRequester(bringIntoViewRequester)
        .zIndex(if (isVisible) 1f else 0f)
        .drawWithContent {
            drawContent()
            if (isVisible) {
                val gap = 4.dp.toPx()
                drawRoundRect(
                    color = color,
                    topLeft = Offset(-gap, -gap),
                    size = Size(size.width + 2 * gap, size.height + 2 * gap),
                    cornerRadius = CornerRadius(cornerRadius.toPx()),
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }
}

fun <T> List<T>.moveCursor(current: T, step: Int): T {
    val index = indexOf(current)
    return this[(index + step + size) % size]
}
