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

import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import com.helddertierwelt.mentalmath.presentation.viewmodel.SettingsViewModel

fun Modifier.scoreEntry(keyboard: SettingsKeyboard, index: Int, onConfirm: () -> Unit): Modifier = composed {
    SideEffect {
        keyboard.scoreActions[index] = onConfirm
    }
    Modifier.keyboardCursor(keyboard.scoreIndex == index)
}

fun onScoreKey(key: NavigationKey, keyboard: SettingsKeyboard, settingsViewModel: SettingsViewModel) {
    val index = keyboard.scoreIndex
    val isOnTopBar = keyboard.position == SettingsPosition.MENU_BUTTON || keyboard.position == SettingsPosition.SCORE_BUTTON

    when (key) {
        NavigationKey.UP, NavigationKey.DOWN -> {
            val indicesTopToBottom = settingsViewModel.bestGameScores.value.indices.toList()
            val isUp = key == NavigationKey.UP
            if (isOnTopBar) {
                keyboard.position = null
                keyboard.scoreIndex = if (isUp) indicesTopToBottom.last() else indicesTopToBottom.first()
            } else if (index != null) {
                val isLeavingTop = isUp && index == indicesTopToBottom.first()
                val isLeavingBottom = !isUp && index == indicesTopToBottom.last()
                if (isLeavingTop || isLeavingBottom) {
                    keyboard.scoreIndex = null
                    keyboard.position = SettingsPosition.SCORE_BUTTON
                } else {
                    keyboard.scoreIndex = indicesTopToBottom.moveCursor(index, if (isUp) -1 else 1)
                }
            }
        }

        NavigationKey.CONFIRM -> {
            if (keyboard.position == SettingsPosition.SCORE_BUTTON) {
                toggleScore(keyboard, settingsViewModel)
            } else if (keyboard.position == SettingsPosition.MENU_BUTTON) {
                toggleMenu(keyboard, settingsViewModel)
            } else if (index != null) {
                keyboard.scoreActions[index]?.invoke()
            }
        }

        NavigationKey.LEFT, NavigationKey.RIGHT -> {
            if (keyboard.position == SettingsPosition.MENU_BUTTON) {
                keyboard.position = SettingsPosition.SCORE_BUTTON
            } else if (keyboard.position == SettingsPosition.SCORE_BUTTON) {
                keyboard.position = SettingsPosition.MENU_BUTTON
            } else {
                toggleScore(keyboard, settingsViewModel)
            }
        }

        NavigationKey.RIGHT_TOP_BUTTON, NavigationKey.BACK -> toggleScore(keyboard, settingsViewModel)

        NavigationKey.LEFT_TOP_BUTTON -> toggleMenu(keyboard, settingsViewModel)

        NavigationKey.ENTER,
        NavigationKey.ADDITION,
        NavigationKey.SUBTRACTION,
        NavigationKey.MULTIPLICATION,
        NavigationKey.DIVISION -> {}
    }
}
