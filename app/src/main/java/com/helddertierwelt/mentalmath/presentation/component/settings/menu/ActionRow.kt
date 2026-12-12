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

package com.helddertierwelt.mentalmath.presentation.component.settings.menu

import androidx.annotation.DrawableRes
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.helddertierwelt.mentalmath.presentation.keyboard.MenuEntry
import com.helddertierwelt.mentalmath.presentation.keyboard.SettingsKeyboard
import com.helddertierwelt.mentalmath.presentation.keyboard.menuEntry
import com.helddertierwelt.mentalmath.presentation.theme.MentalMathTheme

@Composable
fun ActionRow(
    @DrawableRes iconResId: Int,
    contentDescription: String,
    text: String,
    keyboard: SettingsKeyboard,
    entry: MenuEntry,
    color: Color = MaterialTheme.colorScheme.onPrimary,
    isEnabled: Boolean = true,
    onDisabledClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val dimens = MentalMathTheme.dimens
    val currentOnClick = if (isEnabled) onClick else onDisabledClick
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 7.dp)
            .menuEntry(keyboard, entry) {
                currentOnClick?.invoke()
            }
            .clip(RoundedCornerShape(dimens.components.cornerRadius))
            .clickable(
                interactionSource = null,
                indication = if (isEnabled) LocalIndication.current else null,
                enabled = currentOnClick != null,
                onClick = { currentOnClick?.invoke() }
            )
            .alpha(if (isEnabled) 1f else 0.38f)
            .padding(vertical = 1.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(modifier = Modifier.width(16.dp))

        Icon(
            painter = painterResource(iconResId),
            contentDescription = contentDescription,
            modifier = Modifier.size(dimens.icons.menuItem),
            tint = color
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = text,
            fontSize = dimens.fonts.sideSheetEntry,
            lineHeight = dimens.fonts.sideSheetEntry,
            color = color
        )
    }
}