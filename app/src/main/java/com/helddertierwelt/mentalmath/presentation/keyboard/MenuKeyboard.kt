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

import android.os.Build
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import com.helddertierwelt.mentalmath.domain.settings.SettingsGroup
import com.helddertierwelt.mentalmath.presentation.viewmodel.SettingsViewModel

enum class MenuEntry {
    LOGO, DAILY_CHALLENGE, RANDOM_GAME, SHARE_GAME, HISTORY,
    GAME_SETTINGS, FORM, INPUT_DIRECTION, INPUT_MODE,
    APP_SETTINGS, THEME, SOUND, VIBRATION, NOTIFICATION, LANGUAGE,
    SUPPORT, FEEDBACK, TRANSLATE, RECOMMEND, DONATE,
    HOW_TO_PLAY, ABOUT, RESET
}

fun Modifier.menuEntry(keyboard: SettingsKeyboard, entry: MenuEntry, onConfirm: () -> Unit): Modifier = composed {
    SideEffect {
        keyboard.menuActions[entry] = onConfirm
    }
    Modifier.keyboardCursor(keyboard.menuEntry == entry)
}

fun onMenuKey(
    key: NavigationKey,
    keyboard: SettingsKeyboard,
    settingsViewModel: SettingsViewModel,
    onScoreUnavailable: () -> Unit,
) {
    val entry = keyboard.menuEntry
    val isOnTopBar = keyboard.position == SettingsPosition.MENU_BUTTON || keyboard.position == SettingsPosition.SCORE_BUTTON

    when (key) {
        NavigationKey.UP, NavigationKey.DOWN -> {
            val entriesTopToBottom = visibleMenuEntries(settingsViewModel.expandedGroup.value)
            val isUp = key == NavigationKey.UP
            if (isOnTopBar) {
                keyboard.position = null
                keyboard.menuEntry = if (isUp) entriesTopToBottom.last() else entriesTopToBottom.first()
            } else if (entry != null) {
                val isLeavingTop = isUp && entry == entriesTopToBottom.first()
                val isLeavingBottom = !isUp && entry == entriesTopToBottom.last()
                if (isLeavingTop || isLeavingBottom) {
                    keyboard.menuEntry = null
                    keyboard.position = SettingsPosition.MENU_BUTTON
                } else {
                    keyboard.menuEntry = entriesTopToBottom.moveCursor(entry, if (isUp) -1 else 1)
                }
            }
        }

        NavigationKey.CONFIRM -> {
            if (keyboard.position == SettingsPosition.MENU_BUTTON) {
                toggleMenu(keyboard, settingsViewModel)
            } else if (keyboard.position == SettingsPosition.SCORE_BUTTON) {
                toggleScore(keyboard, settingsViewModel, onScoreUnavailable)
            } else if (entry != null) {
                keyboard.menuActions[entry]?.invoke()
            }
        }

        NavigationKey.LEFT, NavigationKey.RIGHT -> {
            if (keyboard.position == SettingsPosition.MENU_BUTTON) {
                keyboard.position = SettingsPosition.SCORE_BUTTON
            } else if (keyboard.position == SettingsPosition.SCORE_BUTTON) {
                keyboard.position = SettingsPosition.MENU_BUTTON
            } else {
                toggleMenu(keyboard, settingsViewModel)
            }
        }

        NavigationKey.LEFT_TOP_BUTTON, NavigationKey.BACK -> toggleMenu(keyboard, settingsViewModel)

        NavigationKey.RIGHT_TOP_BUTTON -> toggleScore(keyboard, settingsViewModel, onScoreUnavailable)

        NavigationKey.ENTER,
        NavigationKey.ADDITION,
        NavigationKey.SUBTRACTION,
        NavigationKey.MULTIPLICATION,
        NavigationKey.DIVISION -> {}
    }
}

private fun visibleMenuEntries(expandedGroup: SettingsGroup?): List<MenuEntry> {
    val entries = mutableListOf(
        MenuEntry.LOGO,
        MenuEntry.DAILY_CHALLENGE,
        MenuEntry.RANDOM_GAME,
        MenuEntry.SHARE_GAME,
        MenuEntry.HISTORY,
        MenuEntry.GAME_SETTINGS
    )
    if (expandedGroup == SettingsGroup.GAME) {
        entries += listOf(MenuEntry.FORM, MenuEntry.INPUT_DIRECTION, MenuEntry.INPUT_MODE)
    }
    entries += MenuEntry.APP_SETTINGS
    if (expandedGroup == SettingsGroup.APP) {
        entries += listOf(MenuEntry.THEME, MenuEntry.SOUND, MenuEntry.VIBRATION, MenuEntry.NOTIFICATION)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            entries += MenuEntry.LANGUAGE
        }
    }
    entries += MenuEntry.SUPPORT
    if (expandedGroup == SettingsGroup.SUPPORT) {
        entries += listOf(MenuEntry.FEEDBACK, MenuEntry.TRANSLATE, MenuEntry.RECOMMEND, MenuEntry.DONATE)
    }
    entries += listOf(MenuEntry.HOW_TO_PLAY, MenuEntry.ABOUT, MenuEntry.RESET)
    return entries
}
