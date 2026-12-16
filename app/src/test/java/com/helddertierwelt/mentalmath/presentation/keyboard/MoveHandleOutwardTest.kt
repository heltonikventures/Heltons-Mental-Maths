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

import org.junit.Assert.assertEquals
import org.junit.Test

class MoveHandleOutwardTest {

    @Test
    fun `left handle moves one step to the left`() {
        assertEquals(2..6, moveHandleOutward(3..6, isLeftHandle = true))
    }

    @Test
    fun `right handle moves one step to the right`() {
        assertEquals(3..7, moveHandleOutward(3..6, isLeftHandle = false))
    }

    @Test
    fun `left handle at the lowest level jumps onto the right handle`() {
        assertEquals(6..6, moveHandleOutward(1..6, isLeftHandle = true))
    }

    @Test
    fun `right handle at the highest level jumps onto the left handle`() {
        assertEquals(3..3, moveHandleOutward(3..9, isLeftHandle = false))
    }

    @Test
    fun `single level grows in both directions`() {
        assertEquals(4..5, moveHandleOutward(5..5, isLeftHandle = true))
        assertEquals(5..6, moveHandleOutward(5..5, isLeftHandle = false))
    }
}
