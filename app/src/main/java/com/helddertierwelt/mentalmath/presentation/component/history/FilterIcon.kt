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

import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.helddertierwelt.mentalmath.presentation.keyboard.keyboardCursor
import com.helddertierwelt.mentalmath.presentation.theme.MentalMathTheme

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FilterIcon(
    iconId: Int,
    tint: Color,
    isMarked: Boolean,
    hasKeyboardCursor: Boolean,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    rangeText: String? = null,
) {
    val dimens = MentalMathTheme.dimens
    val labelHeight = with(LocalDensity.current) { dimens.fonts.caption.toDp() }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(modifier = Modifier.height(labelHeight))
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .keyboardCursor(hasKeyboardCursor)
                .clip(RoundedCornerShape(dimens.components.cornerRadius))
                .combinedClickable(onClick = onClick, onLongClick = onLongClick)
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Icon(
                painter = painterResource(iconId),
                contentDescription = "modeIcon",
                modifier = Modifier.size(dimens.icons.cardHeader),
                tint = tint
            )
            Box(
                modifier = Modifier.height(labelHeight),
                contentAlignment = Alignment.Center
            ) {
                if (rangeText != null) {
                    Text(
                        text = rangeText,
                        color = tint,
                        fontSize = dimens.fonts.caption,
                        lineHeight = dimens.fonts.caption
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(
                                color = if (isMarked) tint else Color.Transparent,
                                shape = CircleShape
                            )
                    )
                }
            }
        }
    }
}
