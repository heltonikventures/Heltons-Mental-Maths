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

package com.helddertierwelt.mentalmath.presentation.component.result.problems

import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.helddertierwelt.mentalmath.R
import com.helddertierwelt.mentalmath.presentation.keyboard.ResultKeyboard
import com.helddertierwelt.mentalmath.presentation.keyboard.donationEntry
import com.helddertierwelt.mentalmath.presentation.theme.MentalMathTheme
import com.helddertierwelt.mentalmath.presentation.theme.red

@Composable
fun DonationRow(
    keyboard: ResultKeyboard,
    onClickSound: () -> Unit,
) {
    val dimens = MentalMathTheme.dimens
    val context = LocalContext.current
    val noBrowser = stringResource(R.string.no_browser)
    val donationHint = stringResource(R.string.donation_hint)
    val support = stringResource(R.string.support)

    fun openDonationPage() {
        onClickSound()
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, "https://ko-fi.com/mental_math".toUri()))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, noBrowser, Toast.LENGTH_LONG).show()
        }
    }

    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .donationEntry(keyboard) { openDonationPage() }
            .clip(RoundedCornerShape(dimens.components.cornerRadius))
            .clickable { openDonationPage() }
    ) {
        Icon(
            painter = painterResource(R.drawable.heart_24dp),
            contentDescription = "Donation",
            tint = red,
            modifier = Modifier.size(dimens.icons.donationHint)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = buildAnnotatedString {
                append(donationHint)
                append(" ")
                withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) {
                    append(support)
                }
            },
            fontSize = dimens.fonts.caption,
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
        )
    }
}
