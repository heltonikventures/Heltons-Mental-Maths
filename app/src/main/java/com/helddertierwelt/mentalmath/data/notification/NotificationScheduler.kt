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

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.helddertierwelt.mentalmath.domain.settings.enums.NotificationMode
import java.util.Calendar
import java.util.concurrent.TimeUnit

private const val MENTAL_MATH_REMINDER_TAG = "mental_math_reminder_tag"
private const val REMINDER_HOUR = 17

object NotificationScheduler {

    fun scheduleNotificationWork(context: Context, notificationMode: NotificationMode, anchorTime: Long) {

        if (notificationMode == NotificationMode.OFF) {
            WorkManager.getInstance(context).cancelAllWorkByTag(MENTAL_MATH_REMINDER_TAG)
            return
        }

        val repeatInterval: Int = notificationMode.intervalDays
        val now = System.currentTimeMillis()
        val triggerAt = nextTriggerTime(anchorTime, repeatInterval, now)
        val delay = triggerAt - now

        val workRequest =
            OneTimeWorkRequestBuilder<NotificationWorker>()
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .setInputData(
                    workDataOf(
                        "anchor_time" to triggerAt,
                        "repeat_interval_days" to repeatInterval
                    )
                )
                .addTag(MENTAL_MATH_REMINDER_TAG)
                .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "mental_math_reminder",
            ExistingWorkPolicy.REPLACE,
            workRequest
        )
    }

    fun cancelNotificationWork(context: Context) {
        WorkManager.getInstance(context).cancelAllWorkByTag(MENTAL_MATH_REMINDER_TAG)
    }

    internal fun nextTriggerTime(anchorTimeMillis: Long, intervalDays: Int, now: Long): Long {
        val trigger = Calendar.getInstance().apply {
            timeInMillis = anchorTimeMillis
            set(Calendar.HOUR_OF_DAY, REMINDER_HOUR)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        while (trigger.timeInMillis <= now) {
            trigger.add(Calendar.DAY_OF_YEAR, intervalDays)
        }

        return trigger.timeInMillis
    }

    fun calculateAnchorTime(notificationMode: NotificationMode): Long {
        val anchor = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, REMINDER_HOUR)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, notificationMode.intervalDays)
        }

        return anchor.timeInMillis
    }
}