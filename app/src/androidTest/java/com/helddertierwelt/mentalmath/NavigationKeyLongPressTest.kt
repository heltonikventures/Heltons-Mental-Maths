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

import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.helddertierwelt.mentalmath.presentation.keyboard.NavigationKey
import com.helddertierwelt.mentalmath.presentation.keyboard.onNavigationKey
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationKeyLongPressTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val shortKeys = mutableListOf<NavigationKey>()
    private val longKeys = mutableListOf<NavigationKey>()

    @Before
    fun setUp() {
        composeRule.setContent {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .onNavigationKey(
                        onTouch = {},
                        hasLongPress = { it == NavigationKey.CONFIRM || it == NavigationKey.ADDITION },
                        onLongKey = { longKeys.add(it) },
                        onKey = { shortKeys.add(it) },
                    )
            )
        }
        composeRule.waitForIdle()
    }

    private fun send(action: Int, keyCode: Int, repeatCount: Int = 0, metaState: Int = 0) {
        val event = KeyEvent(0L, 0L, action, keyCode, repeatCount, metaState)
        composeRule.runOnUiThread {
            composeRule.activity.dispatchKeyEvent(event)
        }
        composeRule.waitForIdle()
    }

    @Test
    fun shortPressActsOnRelease() {
        send(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_SPACE)

        assertEquals(emptyList<NavigationKey>(), shortKeys)

        send(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_SPACE)

        assertEquals(listOf(NavigationKey.CONFIRM), shortKeys)
        assertEquals(emptyList<NavigationKey>(), longKeys)
    }

    @Test
    fun holdingActsOnceAsLongPress() {
        send(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_SPACE)
        send(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_SPACE, repeatCount = 1)
        send(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_SPACE, repeatCount = 2)
        send(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_SPACE, repeatCount = 3)
        send(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_SPACE)

        assertEquals(listOf(NavigationKey.CONFIRM), longKeys)
        assertEquals(emptyList<NavigationKey>(), shortKeys)
    }

    @Test
    fun keyWithoutLongPressActsOnPress() {
        send(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER)

        assertEquals(listOf(NavigationKey.ENTER), shortKeys)

        send(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER)

        assertEquals(listOf(NavigationKey.ENTER), shortKeys)
    }

    @Test
    fun releaseWithoutPressIsIgnored() {
        send(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_SPACE)

        assertEquals(emptyList<NavigationKey>(), shortKeys)
        assertEquals(emptyList<NavigationKey>(), longKeys)
    }

    @Test
    fun plusTypedWithShiftWorksWhenShiftIsReleasedFirst() {
        val shift = KeyEvent.META_SHIFT_ON or KeyEvent.META_SHIFT_LEFT_ON
        send(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_SHIFT_LEFT, metaState = shift)
        send(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_EQUALS, metaState = shift)
        send(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_SHIFT_LEFT)
        send(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_EQUALS)

        assertEquals(listOf(NavigationKey.ADDITION), shortKeys)
    }

    @Test
    fun numpadPlusCanBeHeld() {
        send(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_NUMPAD_ADD)
        send(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_NUMPAD_ADD, repeatCount = 1)
        send(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_NUMPAD_ADD)

        assertEquals(listOf(NavigationKey.ADDITION), longKeys)
        assertEquals(emptyList<NavigationKey>(), shortKeys)
    }
}
