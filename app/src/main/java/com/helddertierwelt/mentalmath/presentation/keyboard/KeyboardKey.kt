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

package com.helddertierwelt.mentalmath.presentation.keyboard

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.key

enum class NavigationKey {
    UP, DOWN, LEFT, RIGHT, CONFIRM, ENTER, BACK,
    LEFT_TOP_BUTTON, RIGHT_TOP_BUTTON,
    ADDITION, SUBTRACTION, MULTIPLICATION, DIVISION
}

sealed interface GameKey {
    data class Digit(val value: Int) : GameKey
    data object Delete : GameKey
    data object Submit : GameKey
    data object ToggleDirection : GameKey
    data object ToggleLayout : GameKey
    data object ToggleNumPadSide : GameKey
    data object Quit : GameKey
}

fun KeyEvent.toNavigationKey(): NavigationKey? {
    val character = nativeKeyEvent.unicodeChar.toChar()
    return when {
        character == '+' || key == Key.NumPadAdd -> NavigationKey.ADDITION
        character == '-' || key == Key.NumPadSubtract -> NavigationKey.SUBTRACTION
        character == '*' || key == Key.NumPadMultiply -> NavigationKey.MULTIPLICATION
        character == '/' || key == Key.NumPadDivide -> NavigationKey.DIVISION
        key == Key.NumPad8 || key == Key.Eight || key == Key.W -> NavigationKey.UP
        key == Key.NumPad2 || key == Key.Two || key == Key.S -> NavigationKey.DOWN
        key == Key.NumPad4 || key == Key.Four || key == Key.A -> NavigationKey.LEFT
        key == Key.NumPad6 || key == Key.Six || key == Key.D -> NavigationKey.RIGHT
        key == Key.NumPad5 || key == Key.Five || key == Key.Spacebar -> NavigationKey.CONFIRM
        key == Key.NumPad7 || key == Key.Seven || key == Key.Q -> NavigationKey.LEFT_TOP_BUTTON
        key == Key.NumPad9 || key == Key.Nine || key == Key.E -> NavigationKey.RIGHT_TOP_BUTTON
        key == Key.Enter || key == Key.NumPadEnter -> NavigationKey.ENTER
        key == Key.Escape -> NavigationKey.BACK
        else -> null
    }
}

fun KeyEvent.toGameKey(): GameKey? {
    val character = nativeKeyEvent.unicodeChar.toChar()
    return when {
        character == '/' || key == Key.NumPadDivide || key == Key.Spacebar -> GameKey.ToggleDirection
        character == '*' || key == Key.NumPadMultiply || key == Key.Tab -> GameKey.ToggleLayout
        character == '+' || key == Key.NumPadAdd || key == Key.CtrlLeft || key == Key.CtrlRight -> GameKey.ToggleNumPadSide
        character == '-' || key == Key.NumPadSubtract || key == Key.Backspace || key == Key.Delete -> GameKey.Delete
        key == Key.Zero || key == Key.NumPad0 -> GameKey.Digit(0)
        key == Key.One || key == Key.NumPad1 -> GameKey.Digit(1)
        key == Key.Two || key == Key.NumPad2 -> GameKey.Digit(2)
        key == Key.Three || key == Key.NumPad3 -> GameKey.Digit(3)
        key == Key.Four || key == Key.NumPad4 -> GameKey.Digit(4)
        key == Key.Five || key == Key.NumPad5 -> GameKey.Digit(5)
        key == Key.Six || key == Key.NumPad6 -> GameKey.Digit(6)
        key == Key.Seven || key == Key.NumPad7 -> GameKey.Digit(7)
        key == Key.Eight || key == Key.NumPad8 -> GameKey.Digit(8)
        key == Key.Nine || key == Key.NumPad9 -> GameKey.Digit(9)
        key == Key.Enter || key == Key.NumPadEnter -> GameKey.Submit
        key == Key.Escape -> GameKey.Quit
        else -> null
    }
}
