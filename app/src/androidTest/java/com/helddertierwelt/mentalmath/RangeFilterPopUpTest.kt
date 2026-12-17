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

package com.helddertierwelt.mentalmath

import androidx.activity.ComponentActivity
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.helddertierwelt.mentalmath.domain.game.Operation
import com.helddertierwelt.mentalmath.presentation.component.history.RangeFilterPopUp
import com.helddertierwelt.mentalmath.presentation.theme.MentalMathTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class RangeFilterPopUpTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private var confirmedRange: IntRange? = null
    private var cancelCount = 0

    private fun showPopUp(startRange: IntRange, isOpenedByKeyboard: Boolean = true) {
        composeRule.setContent {
            MentalMathTheme {
                RangeFilterPopUp(
                    operation = Operation.ADDITION,
                    startRange = startRange,
                    isOpenedByKeyboard = isOpenedByKeyboard,
                    onRangeChangeSound = {},
                    onConfirm = { confirmedRange = it },
                    onCancel = { cancelCount++ },
                    onDismissRequest = {},
                )
            }
        }
        composeRule.waitForIdle()
    }

    private fun press(keys: List<Key>) {
        composeRule.onNodeWithText("OK").performKeyInput {
            keys.forEach { pressKey(it) }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun okWithoutChangesConfirmsTheStartRange() {
        showPopUp(3..5)

        press(listOf(Key.Enter))

        assertEquals(3..5, confirmedRange)
    }

    @Test
    fun leftAndRightMoveTheHandlesOnTheSlider() {
        showPopUp(3..5)

        press(listOf(Key.A, Key.D, Key.D, Key.Enter))

        assertEquals(2..7, confirmedRange)
    }

    @Test
    fun confirmOnTheSliderConfirmsTheRange() {
        showPopUp(3..5)

        press(listOf(Key.D, Key.Spacebar))

        assertEquals(3..6, confirmedRange)
    }

    @Test
    fun cancelButtonIsReachedFromTheButtonRow() {
        showPopUp(3..5)

        press(listOf(Key.S, Key.D, Key.Spacebar))

        assertNull(confirmedRange)
        assertEquals(1, cancelCount)
    }

    @Test
    fun leftAndRightOnTheButtonRowDoNotChangeTheRange() {
        showPopUp(3..5)

        press(listOf(Key.S, Key.D, Key.A, Key.Spacebar))

        assertEquals(3..5, confirmedRange)
    }

    @Test
    fun upAndDownSwitchBackToTheSlider() {
        showPopUp(3..5)

        press(listOf(Key.S, Key.W, Key.D, Key.Enter))

        assertEquals(3..6, confirmedRange)
    }

    @Test
    fun escapeCancels() {
        showPopUp(3..5)

        press(listOf(Key.D, Key.Escape))

        assertNull(confirmedRange)
        assertEquals(1, cancelCount)
    }

    @Test
    fun firstKeyShowsTheCursorWhenOpenedByTouch() {
        showPopUp(3..5, isOpenedByKeyboard = false)

        press(listOf(Key.D, Key.D, Key.Enter))

        assertEquals(3..6, confirmedRange)
    }
}
