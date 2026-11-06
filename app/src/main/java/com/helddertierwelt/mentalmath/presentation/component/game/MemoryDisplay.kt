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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.helddertierwelt.mentalmath.R
import com.helddertierwelt.mentalmath.domain.game.GameLimits
import com.helddertierwelt.mentalmath.presentation.theme.MentalMathTheme

@Composable
fun MemoryDisplay(
    isProblemHidden: Boolean,
    lives: Int,
) {
    val dimens = MentalMathTheme.dimens

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.padding(end = 24.dp)
    ) {

        Icon(
            painter = painterResource(if (isProblemHidden) R.drawable.visibility_off_24dp else R.drawable.visibility_24dp),
            contentDescription = if (isProblemHidden) "Hidden" else "Visible",
            modifier = Modifier.size(dimens.icons.survivalHeart),
            tint = MaterialTheme.colorScheme.onPrimary
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            repeat(GameLimits.LIVES) { index ->
                Icon(
                    painter = painterResource(if (index >= GameLimits.LIVES - lives) R.drawable.heart_24dp else R.drawable.heart_outlined_24dp),
                    contentDescription = "Lives",
                    modifier = Modifier.size(dimens.icons.survivalHeart),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}
