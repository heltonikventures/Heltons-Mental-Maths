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

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import com.helddertierwelt.mentalmath.R
import com.helddertierwelt.mentalmath.domain.settings.enums.FormMode
import com.helddertierwelt.mentalmath.presentation.theme.MentalMathTheme

@Composable
fun ProblemDisplay(
    operand1: Int,
    operand2: Int,
    operator: String,
    hideOperand1: Boolean,
    hideOperand2: Boolean,
    formMode: FormMode,
    onClick: () -> Unit
) {
    // layout
    val dimens = MentalMathTheme.dimens
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    val problemBoxHeight = with(LocalDensity.current) { (dimens.fonts.problem * 2.5f).toDp() }

    // texts
    val operand1Text = operand1.toString()
    val operand2Text = operand2.toString()
    val operatorText = " $operator "
    val hiddenOperand1Text = "?".repeat(operand1Text.length)
    val hiddenOperand2Text = "?".repeat(operand2Text.length)
    val maxLength = maxOf(operand1Text.length, operand2Text.length)
    val verticalText = buildString {
        appendLine((if (hideOperand1) hiddenOperand1Text else operand1Text).padStart(maxLength + 1))
        append(operator)
        append((if (hideOperand2) hiddenOperand2Text else operand2Text).padStart(maxLength))
    }

    // styles at full size
    val robotoMono = FontFamily(Font(R.font.roboto_mono_regular_mental_math, FontWeight.Normal))
    val fullSizeHorizontalStyle = LocalTextStyle.current.copy(
        fontSize = dimens.fonts.problem,
        lineHeight = dimens.fonts.problem
    )
    val fullSizeVerticalStyle = LocalTextStyle.current.copy(
        fontFamily = robotoMono,
        fontSize = dimens.fonts.problem,
        lineHeight = dimens.fonts.problem,
        textAlign = TextAlign.Center
    )

    // widths at full size
    val textMeasurer = rememberTextMeasurer()
    val operand1Width = maxOf(
        textMeasurer.measure(operand1Text, fullSizeHorizontalStyle).size.width,
        textMeasurer.measure(hiddenOperand1Text, fullSizeHorizontalStyle).size.width
    )
    val operatorWidth = textMeasurer.measure(operatorText, fullSizeHorizontalStyle).size.width
    val operand2Width = maxOf(
        textMeasurer.measure(operand2Text, fullSizeHorizontalStyle).size.width,
        textMeasurer.measure(hiddenOperand2Text, fullSizeHorizontalStyle).size.width
    )
    val horizontalWidth = operand1Width + operatorWidth + operand2Width
    val verticalWidth = textMeasurer.measure(verticalText, fullSizeVerticalStyle, softWrap = false).size.width

    BoxWithConstraints(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .height(problemBoxHeight)
            .clip(RoundedCornerShape(dimens.components.cornerRadius))
            .clickable { onClick() }
    ) {
        // shrink only if the problem is too wide
        val availableWidth = constraints.maxWidth.toFloat()
        val horizontalScale = minOf(1f, availableWidth / horizontalWidth)
        val verticalScale = minOf(1f, availableWidth / verticalWidth)
        val horizontalStyle = fullSizeHorizontalStyle.copy(
            fontSize = dimens.fonts.problem * horizontalScale,
            lineHeight = dimens.fonts.problem * horizontalScale
        )
        val verticalStyle = fullSizeVerticalStyle.copy(
            fontSize = dimens.fonts.problem * verticalScale,
            lineHeight = dimens.fonts.problem * verticalScale
        )

        // the font is not monospaced here, a hidden operand stays invisible in the layout and keeps
        // its width, the "?" are centered above it and do not change the size
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.alpha(if (formMode == FormMode.VERTICAL) 0f else 1f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = operand1Text,
                    style = horizontalStyle,
                    maxLines = 1,
                    softWrap = false,
                    color = onPrimary,
                    modifier = Modifier.alpha(if (hideOperand1) 0f else 1f)
                )
                if (hideOperand1) {
                    Text(
                        text = hiddenOperand1Text,
                        style = horizontalStyle,
                        maxLines = 1,
                        softWrap = false,
                        color = onPrimary,
                        modifier = Modifier
                            .matchParentSize()
                            .wrapContentSize(unbounded = true)
                    )
                }
            }
            Text(
                text = operatorText,
                style = horizontalStyle,
                maxLines = 1,
                softWrap = false,
                color = onPrimary
            )
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = operand2Text,
                    style = horizontalStyle,
                    maxLines = 1,
                    softWrap = false,
                    color = onPrimary,
                    modifier = Modifier.alpha(if (hideOperand2) 0f else 1f)
                )
                if (hideOperand2) {
                    Text(
                        text = hiddenOperand2Text,
                        style = horizontalStyle,
                        maxLines = 1,
                        softWrap = false,
                        color = onPrimary,
                        modifier = Modifier
                            .matchParentSize()
                            .wrapContentSize(unbounded = true)
                    )
                }
            }
        }

        Text(
            text = verticalText,
            style = verticalStyle,
            softWrap = false,
            color = onPrimary,
            modifier = Modifier.alpha(if (formMode == FormMode.VERTICAL) 1f else 0f)
        )
    }
}
