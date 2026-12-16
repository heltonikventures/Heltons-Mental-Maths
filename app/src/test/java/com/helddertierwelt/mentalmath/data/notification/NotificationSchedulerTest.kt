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

package com.helddertierwelt.mentalmath.data.notification

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.TimeZone

class NotificationSchedulerTest {

    private val berlin = ZoneId.of("Europe/Berlin")
    private lateinit var originalTimeZone: TimeZone

    @Before
    fun setUp() {
        originalTimeZone = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone(berlin))
    }

    @After
    fun tearDown() {
        TimeZone.setDefault(originalTimeZone)
    }

    private fun millis(dateTime: String): Long =
        LocalDateTime.parse(dateTime).atZone(berlin).toInstant().toEpochMilli()

    @Test
    fun `old anchor at 18 o'clock moves to 17 o'clock on the same day`() {
        val next = NotificationScheduler.nextTriggerTime(
            anchorTimeMillis = millis("2026-12-10T18:00"),
            intervalDays = 1,
            now = millis("2026-12-10T12:00")
        )

        assertEquals(millis("2026-12-10T17:00"), next)
    }

    @Test
    fun `future anchor is kept`() {
        val next = NotificationScheduler.nextTriggerTime(
            anchorTimeMillis = millis("2026-12-12T17:00"),
            intervalDays = 7,
            now = millis("2026-12-10T12:00")
        )

        assertEquals(millis("2026-12-12T17:00"), next)
    }

    @Test
    fun `anchor equal to now moves to the next interval`() {
        val next = NotificationScheduler.nextTriggerTime(
            anchorTimeMillis = millis("2026-12-10T17:00"),
            intervalDays = 1,
            now = millis("2026-12-10T17:00")
        )

        assertEquals(millis("2026-12-11T17:00"), next)
    }

    @Test
    fun `weekly reminder keeps its weekday after a late run`() {
        val next = NotificationScheduler.nextTriggerTime(
            anchorTimeMillis = millis("2026-12-07T17:00"),
            intervalDays = 7,
            now = millis("2026-12-09T08:00")
        )

        assertEquals(millis("2026-12-14T17:00"), next)
    }

    @Test
    fun `anchor weeks in the past lands on the next slot of the rhythm`() {
        val next = NotificationScheduler.nextTriggerTime(
            anchorTimeMillis = millis("2026-11-01T17:00"),
            intervalDays = 3,
            now = millis("2026-12-10T18:00")
        )

        assertEquals(millis("2026-12-13T17:00"), next)
    }

    @Test
    fun `reminder stays at 17 o'clock when summer time starts`() {
        val next = NotificationScheduler.nextTriggerTime(
            anchorTimeMillis = millis("2026-03-28T17:00"),
            intervalDays = 1,
            now = millis("2026-03-28T17:00:05")
        )

        assertEquals(millis("2026-03-29T17:00"), next)
    }

    @Test
    fun `reminder stays at 17 o'clock when summer time ends`() {
        val next = NotificationScheduler.nextTriggerTime(
            anchorTimeMillis = millis("2026-10-24T17:00"),
            intervalDays = 1,
            now = millis("2026-10-24T17:00:05")
        )

        assertEquals(millis("2026-10-25T17:00"), next)
    }
}
