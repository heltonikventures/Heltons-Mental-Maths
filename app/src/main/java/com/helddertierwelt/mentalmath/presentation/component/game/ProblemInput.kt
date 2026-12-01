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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.helddertierwelt.mentalmath.domain.game.ProblemStatus
import com.helddertierwelt.mentalmath.domain.settings.enums.InputDirectionMode
import com.helddertierwelt.mentalmath.presentation.theme.MentalMathTheme
import com.helddertierwelt.mentalmath.presentation.theme.green
import com.helddertierwelt.mentalmath.presentation.theme.red

@Composable
fun ProblemInput(
    input: String,
    solution: Int?,
    problemStatus: ProblemStatus,
    inputDirectionMode: InputDirectionMode,
    onClick: () -> Unit
) {
    val dimens = MentalMathTheme.dimens
    val density = LocalDensity.current
    val inputBoxHeight = with(density) { (dimens.fonts.problem * 1.6f).toDp() }
    val equalsSignWidth = with(density) { (dimens.fonts.problem * 1.2f).toDp() }
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    val textMeasurer = rememberTextMeasurer()
    val fullSizeStyle = LocalTextStyle.current.copy(fontSize = dimens.fonts.problem)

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
        BoxWithConstraints(
            contentAlignment = Alignment.CenterStart,
            modifier = Modifier
                .align(Alignment.Center)
                .width(dimens.components.answerLineWidth)
                .height(inputBoxHeight)
                .clip(RoundedCornerShape(dimens.components.cornerRadius))
                .clickable { onClick() }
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
            val availableWidth = constraints.maxWidth.toFloat()
            val answerWidth = textMeasurer.measure(answer, fullSizeStyle).size.width
            val scale = minOf(1f, availableWidth / answerWidth)

            Text(
                text = answer,
                style = fullSizeStyle.copy(fontSize = dimens.fonts.problem * scale),
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.align(Alignment.Center),
                color = color
            )
        }
    }
}
