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

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.helddertierwelt.mentalmath.R
import com.helddertierwelt.mentalmath.domain.game.GameLimits
import com.helddertierwelt.mentalmath.domain.game.memoryTimeText
import com.helddertierwelt.mentalmath.domain.game.retriesText
import com.helddertierwelt.mentalmath.domain.settings.AppLocale
import com.helddertierwelt.mentalmath.domain.settings.enums.GameMode
import com.helddertierwelt.mentalmath.presentation.theme.MentalMathTheme
import kotlin.math.roundToInt

@Composable
fun CustomSlider(
    valueRange: IntRange,
    value: Int,
    onValueChange: (Int) -> Unit,
    onValueChangeFinished: () -> Unit,
    gameMode: GameMode,
    activeTrackColor: Color,
) {
    val dimens = MentalMathTheme.dimens
    val interactionSource = remember { MutableInteractionSource() }
    val isDragging by interactionSource.collectIsDraggedAsState()
    var sliderWidth by remember { mutableIntStateOf(0) }
    var labelWidth by remember { mutableIntStateOf(0) }

    // the material slider only works with floats
    val floatValueRange = valueRange.first.toFloat()..valueRange.last.toFloat()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned {
                sliderWidth = it.size.width
            },
        contentAlignment = Alignment.Center
    ) {

        fun thumbOffset(thumbValue: Float): Int {
            val positionFraction =
                (thumbValue - floatValueRange.start) / (floatValueRange.endInclusive - floatValueRange.start)
            val shorterSliderWidth = sliderWidth / 1.05
            return (shorterSliderWidth * positionFraction - shorterSliderWidth / 2).toInt()
        }

        Text(
            modifier = Modifier
                .onGloballyPositioned {
                    labelWidth = it.size.width
                }
                .offset {
                    val maxOffset = ((sliderWidth - labelWidth) / 2).coerceAtLeast(0)
                    IntOffset(
                        x = thumbOffset(value.toFloat()).coerceIn(-maxOffset, maxOffset),
                        y = (-dimens.components.sliderHeight.roundToPx() / 1.25f).toInt()
                    )
                }
                .alpha(if (isDragging) 1f else 0f)
                .background(
                    activeTrackColor, shape = RoundedCornerShape(dimens.components.cornerRadius)
                )
                .padding(horizontal = 6.dp),
            text = when (gameMode) {
                GameMode.TIMED -> "${value * GameLimits.TIMED_MINUTES_PER_LIMIT}${stringResource(R.string.minute)}"
                GameMode.PROBLEMS -> "${value * GameLimits.PROBLEMS_PER_LIMIT} ${stringResource(R.string.problems)}"
                GameMode.SURVIVAL -> "${value * GameLimits.SURVIVAL_SECONDS_PER_LIMIT}${stringResource(R.string.second)} / ${stringResource(R.string.problem)}"
                GameMode.MEMORY -> AppLocale.format(
                    stringResource(R.string.memory_time_per_digit),
                    "${memoryTimeText(value)}${stringResource(R.string.second)}"
                )
                GameMode.TRAINING -> if (value == 2) {
                    "${stringResource(R.string.retry_one)} / ${stringResource(R.string.problem)}"
                } else {
                    "${AppLocale.format(stringResource(R.string.retry_other), retriesText(value))} / ${stringResource(R.string.problem)}"
                }
            },
            color = MaterialTheme.colorScheme.surface,
            fontSize = dimens.fonts.caption
        )

        val sliderColors = SliderDefaults.colors(
            thumbColor = activeTrackColor,
            activeTrackColor = activeTrackColor,
            inactiveTrackColor = MaterialTheme.colorScheme.surface,
            activeTickColor = MaterialTheme.colorScheme.background,
            inactiveTickColor = activeTrackColor
        )

        val sliderState = remember(floatValueRange) {
            SliderState(
                value = value.toFloat(),
                steps = valueRange.last - valueRange.first - 1,
                trackRange = floatValueRange
            )
        }
        sliderState.value = value.toFloat()

        Slider(
            state = sliderState,
            onValueChange = { onValueChange(it.roundToInt()) },
            modifier = Modifier
                .fillMaxWidth()
                .height(dimens.components.sliderHeight),
            colors = sliderColors,
            interactionSource = interactionSource,
            onValueChangeFinished = onValueChangeFinished,
        )
    }
}
