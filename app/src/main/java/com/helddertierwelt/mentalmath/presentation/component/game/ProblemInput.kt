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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.helddertierwelt.mentalmath.R
import com.helddertierwelt.mentalmath.domain.game.ProblemStatus
import com.helddertierwelt.mentalmath.domain.settings.enums.FormMode
import com.helddertierwelt.mentalmath.domain.settings.enums.InputDirectionMode
import com.helddertierwelt.mentalmath.presentation.theme.MentalMathTheme
import com.helddertierwelt.mentalmath.presentation.theme.green
import com.helddertierwelt.mentalmath.presentation.theme.red

@Composable
fun ProblemInput(
    operand1: Int,
    operand2: Int,
    operator: String,
    hideOperand1: Boolean,
    hideOperand2: Boolean,
    input: String,
    solution: Int?,
    problemStatus: ProblemStatus,
    inputDirectionMode: InputDirectionMode,
    formMode: FormMode,
    onInputClick: () -> Unit,
    onProblemClick: () -> Unit
) {
    val dimens = MentalMathTheme.dimens
    val density = LocalDensity.current
    val problemBoxHeight = with(density) { (dimens.fonts.problem * 2.5f).toDp() }
    val inputBoxHeight = with(density) { (dimens.fonts.problem * 1.6f).toDp() }
    val equalsSignWidth = with(density) { (dimens.fonts.problem * 1.2f).toDp() }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        val onPrimary = MaterialTheme.colorScheme.onPrimary
        val operand1Text = operand1.toString()
        val operand2Text = operand2.toString()
        val hiddenOperand1Text = "?".repeat(operand1Text.length)
        val hiddenOperand2Text = "?".repeat(operand2Text.length)
        val maxLength = maxOf(operand1Text.length, operand2Text.length)

        val verticalText = buildString {
            appendLine((if (hideOperand1) hiddenOperand1Text else operand1Text).padStart(maxLength + 1))
            append(operator)
            append((if (hideOperand2) hiddenOperand2Text else operand2Text).padStart(maxLength))
        }
        val robotoMono = FontFamily(Font(R.font.roboto_mono_regular_mental_math, FontWeight.Normal))

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .height(problemBoxHeight)
                .clip(RoundedCornerShape(dimens.components.cornerRadius))
                .clickable { onProblemClick() }
        ) {
            // the font is not monospaced here, a hidden operand stays invisible in the layout and keeps
            // its width, the "?" are centered above it and do not change the size
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.alpha(if (formMode == FormMode.VERTICAL) 0f else 1f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = operand1Text,
                        fontSize = dimens.fonts.problem,
                        lineHeight = dimens.fonts.problem,
                        maxLines = 1,
                        color = onPrimary,
                        modifier = Modifier.alpha(if (hideOperand1) 0f else 1f)
                    )
                    if (hideOperand1) {
                        Text(
                            text = hiddenOperand1Text,
                            fontSize = dimens.fonts.problem,
                            lineHeight = dimens.fonts.problem,
                            maxLines = 1,
                            softWrap = false,
                            color = onPrimary,
                            modifier = Modifier
                                .matchParentSize()
                                .wrapContentSize(unbounded = true)
                        )
                    }
                }
                // normal spaces at the end of a text are not measured
                Text(
                    text = " $operator ",
                    fontSize = dimens.fonts.problem,
                    lineHeight = dimens.fonts.problem,
                    maxLines = 1,
                    color = onPrimary
                )
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = operand2Text,
                        fontSize = dimens.fonts.problem,
                        lineHeight = dimens.fonts.problem,
                        maxLines = 1,
                        color = onPrimary,
                        modifier = Modifier.alpha(if (hideOperand2) 0f else 1f)
                    )
                    if (hideOperand2) {
                        Text(
                            text = hiddenOperand2Text,
                            fontSize = dimens.fonts.problem,
                            lineHeight = dimens.fonts.problem,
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
                fontFamily = robotoMono,
                fontSize = dimens.fonts.problem,
                lineHeight = dimens.fonts.problem,
                textAlign = TextAlign.Center,
                color = onPrimary,
                modifier = Modifier.alpha(if (formMode == FormMode.VERTICAL) 1f else 0f)
            )
        }
        Box(
            modifier = Modifier.width(dimens.components.answerLineWidth + equalsSignWidth),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = "=",
                fontSize = dimens.fonts.problem,
                color = onPrimary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                contentAlignment = Alignment.CenterStart,
                modifier = Modifier
                    .align(Alignment.Center)
                    .width(dimens.components.answerLineWidth)
                    .height(inputBoxHeight)
                    .clip(RoundedCornerShape(dimens.components.cornerRadius))
                    .clickable { onInputClick() }
                    .drawBehind {
                        val arrowSize = 12.dp.toPx()
                        val y = size.height - 0.75f * arrowSize
                        val start = arrowSize / 2
                        val end = size.width - arrowSize / 2

                        drawLine(
                            color = onPrimary,
                            start = Offset(start + arrowSize / 2, y),
                            end = Offset(end - arrowSize / 2, y),
                            strokeWidth = 3.dp.toPx(),
                            cap = StrokeCap.Round
                        )

                        val arrowPath = Path().apply {
                            if (inputDirectionMode == InputDirectionMode.RIGHT_TO_LEFT) {
                                moveTo(start, y)
                                lineTo(start + arrowSize, y - arrowSize / 2)
                                lineTo(start + arrowSize, y + arrowSize / 2)
                                close()
                            } else {
                                moveTo(end, y)
                                lineTo(end - arrowSize, y - arrowSize / 2)
                                lineTo(end - arrowSize, y + arrowSize / 2)
                                close()
                            }
                        }
                        drawPath(path = arrowPath, color = onPrimary)
                    }
            ) {
                val color = when(problemStatus){
                    ProblemStatus.CORRECT -> green
                    ProblemStatus.INCORRECT -> red
                    ProblemStatus.SKIPPED -> onPrimary
                    ProblemStatus.TIMEOUT -> onPrimary
                }
                val answer = if (solution == null) {
                    AnnotatedString(input)
                } else {
                    buildAnnotatedString {
                        if (problemStatus == ProblemStatus.INCORRECT) {
                            withStyle(SpanStyle(color = red, textDecoration = TextDecoration.LineThrough)) {
                                append(input)
                            }
                            append(" ")
                        }
                        withStyle(SpanStyle(color = green)) {
                            append(solution.toString())
                        }
                    }
                }
                // the answer line has room for 9 digits, an input with its solution can be longer
                val fontScale = (9f / answer.length).coerceAtMost(1f)
                Text(
                    text = answer,
                    fontSize = dimens.fonts.problem * fontScale,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.align(Alignment.Center),
                    color = color
                )
            }
        }
    }
}