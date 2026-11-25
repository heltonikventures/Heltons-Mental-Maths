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
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.RangeSliderState
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.helddertierwelt.mentalmath.presentation.theme.MentalMathTheme
import kotlin.math.roundToInt

@Composable
fun CustomRangeSlider(
    valueRange: IntRange,
    value: IntRange,
    onValueChange: (IntRange) -> Unit,
    onValueChangeFinished: () -> Unit,
    isEnabled: Boolean,
    activeTrackColor: Color,
) {
    val dimens = MentalMathTheme.dimens
    key(isEnabled) {

        val startInteractionSource = remember { MutableInteractionSource() }
        val endInteractionSource = remember { MutableInteractionSource() }
        val isDraggingStart by startInteractionSource.collectIsDraggedAsState()
        val isDraggingEnd by endInteractionSource.collectIsDraggedAsState()
        var sliderWidth by remember { mutableIntStateOf(0) }

        // the material slider only works with floats
        val floatValueRange = valueRange.first.toFloat()..valueRange.last.toFloat()
        val floatValue = value.first.toFloat()..value.last.toFloat()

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
                    .offset {
                        IntOffset(
                            x = thumbOffset(floatValue.start),
                            y = (-dimens.components.sliderHeight.roundToPx() / 1.25f).toInt()
                        )
                    }
                    .alpha(if (isDraggingStart) 1f else 0f)
                    .background(
                        activeTrackColor,
                        shape = RoundedCornerShape(dimens.components.cornerRadius)
                    )
                    .padding(horizontal = 6.dp),
                text = "${value.first}",
                color = MaterialTheme.colorScheme.surface,
                fontSize = dimens.fonts.caption
            )

            Text(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = thumbOffset(floatValue.endInclusive),
                            y = (-dimens.components.sliderHeight.roundToPx() / 1.25f).toInt()
                        )
                    }
                    .alpha(if (isDraggingEnd) 1f else 0f)
                    .background(
                        activeTrackColor,
                        shape = RoundedCornerShape(dimens.components.cornerRadius)
                    )
                    .padding(horizontal = 6.dp),
                text = "${value.last}",
                color = MaterialTheme.colorScheme.surface,
                fontSize = dimens.fonts.caption
            )

            val sliderColors: SliderColors
            if (isEnabled) {
                sliderColors = SliderDefaults.colors(
                    thumbColor = activeTrackColor,
                    activeTrackColor = activeTrackColor,
                    inactiveTrackColor = MaterialTheme.colorScheme.surface,
                    activeTickColor = MaterialTheme.colorScheme.background,
                    inactiveTickColor = activeTrackColor
                )
            } else {
                sliderColors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.onPrimary,
                    activeTrackColor = MaterialTheme.colorScheme.onPrimary,
                    inactiveTrackColor = MaterialTheme.colorScheme.surface,
                    activeTickColor = MaterialTheme.colorScheme.background,
                    inactiveTickColor = MaterialTheme.colorScheme.onPrimary
                )
            }

            val sliderState = remember(floatValueRange) {
                RangeSliderState(
                    startValue = floatValue.start,
                    endValue = floatValue.endInclusive,
                    steps = valueRange.last - valueRange.first - 1,
                    trackRange = floatValueRange
                )
            }
            if (floatValue.start > sliderState.endValue) {
                sliderState.endValue = floatValue.endInclusive
                sliderState.startValue = floatValue.start
            } else {
                sliderState.startValue = floatValue.start
                sliderState.endValue = floatValue.endInclusive
            }

            RangeSlider(
                state = sliderState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimens.components.sliderHeight),
                colors = sliderColors,
                enabled = isEnabled,
                startThumbInteractionSource = startInteractionSource,
                endThumbInteractionSource = endInteractionSource,
                onValueChange = { onValueChange(it.start.roundToInt()..it.endInclusive.roundToInt()) },
                onValueChangeFinished = onValueChangeFinished
            )
        }
    }
}