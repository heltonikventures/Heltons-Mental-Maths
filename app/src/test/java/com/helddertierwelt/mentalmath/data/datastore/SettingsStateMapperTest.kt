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

package com.helddertierwelt.mentalmath.data.datastore

import com.helddertierwelt.mentalmath.SettingsStateProto
import com.helddertierwelt.mentalmath.domain.settings.SettingsState
import com.helddertierwelt.mentalmath.domain.settings.enums.GameMode
import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsStateMapperTest {

    @Test
    fun `settings survive saving and loading`() {
        val settings = SettingsState(
            gameMode = GameMode.SURVIVAL,
            limit = 5,
            additionRange = 1..9,
            subtractionRange = 3..3,
            multiplicationRange = 2..6,
            divisionRange = 4..8,
            isAdditionEnabled = true,
            isDivisionEnabled = true
        )

        assertEquals(settings, settings.toProto().toSettingsState())
    }

    @Test
    fun `training mode survives saving and loading`() {
        val settings = SettingsState(gameMode = GameMode.TRAINING)

        assertEquals(settings, settings.toProto().toSettingsState())
    }

    @Test
    fun `memory mode survives saving and loading`() {
        val settings = SettingsState(gameMode = GameMode.MEMORY)

        assertEquals(settings, settings.toProto().toSettingsState())
    }

    @Test
    fun `settings saved as floats by older app versions are read as ints`() {
        val savedByOlderVersion = SettingsState().toProto().toBuilder()
            .setLimit(3f)
            .setPlusMin(2f)
            .setPlusMax(7f)
            .build()

        val settings = SettingsStateProto.parseFrom(savedByOlderVersion.toByteArray()).toSettingsState()

        assertEquals(3, settings.limit)
        assertEquals(2..7, settings.additionRange)
    }
}
