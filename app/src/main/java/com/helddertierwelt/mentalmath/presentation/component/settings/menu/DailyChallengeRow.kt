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

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.helddertierwelt.mentalmath.R
import com.helddertierwelt.mentalmath.presentation.keyboard.MenuEntry
import com.helddertierwelt.mentalmath.presentation.keyboard.SettingsKeyboard
import com.helddertierwelt.mentalmath.presentation.keyboard.menuEntry
import com.helddertierwelt.mentalmath.presentation.theme.MentalMathTheme
import com.helddertierwelt.mentalmath.presentation.theme.orange

@Composable
fun DailyChallengeRow(
    isPlayable: Boolean,
    isLastCompleted: Boolean,
    streak: Int,
    keyboard: SettingsKeyboard,
    isEnabled: Boolean,
    onClick: () -> Unit
) {
    val dimens = MentalMathTheme.dimens
    val isCompletedToday = !isPlayable && isLastCompleted
    val contentColor = if (isPlayable) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.38f)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 7.dp)
            .menuEntry(keyboard, MenuEntry.DAILY_CHALLENGE) {
                if (isEnabled) {
                    onClick()
                }
            }
            .clip(RoundedCornerShape(dimens.components.cornerRadius))
            .clickable(
                interactionSource = null,
                indication = if (isPlayable) LocalIndication.current else null,
                enabled = isEnabled,
                onClick = onClick
            )
            .alpha(if (isEnabled) 1f else 0.38f)
            .padding(vertical = 1.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(modifier = Modifier.width(16.dp))

        Icon(
            painter = painterResource(
                if (isPlayable) {
                    R.drawable.today_24dp
                } else if (isLastCompleted) {
                    R.drawable.event_available_24dp
                } else {
                    R.drawable.event_busy_24dp
                }
            ),
            contentDescription = "Daily Challenge",
            modifier = Modifier.size(dimens.icons.menuItem),
            tint = contentColor
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = if (isPlayable) {
                stringResource(R.string.daily_challenge)
            } else if (isLastCompleted) {
                stringResource(R.string.daily_completed)
            } else {
                stringResource(R.string.daily_cancelled)
            },
            fontSize = dimens.fonts.sideSheetEntry,
            lineHeight = dimens.fonts.sideSheetEntry,
            color = contentColor,
            modifier = Modifier.weight(1f)
        )

        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(R.drawable.local_fire_department_24dp),
                contentDescription = "Streak",
                modifier = Modifier.size(dimens.icons.menuItem),
                tint = if (isCompletedToday) orange else MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.38f)
            )
            val streakFontSize = if (streak >= 100) dimens.fonts.caption * 0.6f else dimens.fonts.caption * 0.8f
            Text(
                text = streak.toString(),
                fontSize = streakFontSize,
                lineHeight = streakFontSize,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                softWrap = false,
                modifier = Modifier.offset(y = 3.dp)
            )
        }
    }
}
