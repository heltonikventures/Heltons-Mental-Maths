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

package com.helddertierwelt.mentalmath.domain.settings

import com.helddertierwelt.mentalmath.domain.game.GameConfig
import com.helddertierwelt.mentalmath.domain.game.Operation
import com.helddertierwelt.mentalmath.domain.settings.enums.FormMode
import com.helddertierwelt.mentalmath.domain.settings.enums.GameMode
import com.helddertierwelt.mentalmath.domain.settings.enums.InputDirectionMode
import com.helddertierwelt.mentalmath.domain.settings.enums.InputMode
import com.helddertierwelt.mentalmath.domain.settings.enums.NotificationMode
import com.helddertierwelt.mentalmath.domain.settings.enums.NumPadSide
import com.helddertierwelt.mentalmath.domain.settings.enums.SoundMode
import com.helddertierwelt.mentalmath.domain.settings.enums.ThemeMode
import com.helddertierwelt.mentalmath.domain.settings.enums.VibrationMode

data class SettingsState(
    val gameMode: GameMode = GameMode.PROBLEMS,
    val limit: Int = 2,

    val additionRange: IntRange = 2..4,
    val subtractionRange: IntRange = 2..4,
    val multiplicationRange: IntRange = 2..4,
    val divisionRange: IntRange = 2..4,

    val isAdditionEnabled: Boolean = false,
    val isSubtractionEnabled: Boolean = false,
    val isMultiplicationEnabled: Boolean = false,
    val isDivisionEnabled: Boolean = false,

    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val notificationMode: NotificationMode = NotificationMode.OFF,
    val soundMode: SoundMode = SoundMode.SOUND_ON,
    val vibrationMode: VibrationMode = VibrationMode.VIBRATION_OFF,
    val inputMode: InputMode = InputMode.PHONE_KEYPAD,
    val inputDirectionMode: InputDirectionMode = InputDirectionMode.LEFT_TO_RIGHT,
    val formMode: FormMode = FormMode.HORIZONTAL,
    val numPadSide: NumPadSide = NumPadSide.RIGHT
) {
    // null if no operation is enabled
    fun toGameConfig(seed: Long): GameConfig? {
        val operatorRanges = buildMap {
            if (isAdditionEnabled) {
                put(Operation.ADDITION, additionRange)
            }
            if (isSubtractionEnabled) {
                put(Operation.SUBTRACTION, subtractionRange)
            }
            if (isMultiplicationEnabled) {
                put(Operation.MULTIPLICATION, multiplicationRange)
            }
            if (isDivisionEnabled) {
                put(Operation.DIVISION, divisionRange)
            }
        }
        if (operatorRanges.isEmpty()) return null

        return GameConfig(
            gameMode = gameMode,
            modeLimit = limit,
            operatorRanges = operatorRanges,
            seed = seed
        )
    }
}