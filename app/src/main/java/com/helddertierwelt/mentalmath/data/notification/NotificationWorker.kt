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

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.helddertierwelt.mentalmath.MainActivity
import com.helddertierwelt.mentalmath.R
import com.helddertierwelt.mentalmath.data.repository.GameRecordRepository
import com.helddertierwelt.mentalmath.domain.game.DailyChallenge
import com.helddertierwelt.mentalmath.domain.settings.AppLocale
import com.helddertierwelt.mentalmath.domain.settings.enums.NotificationMode
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import java.time.LocalDate

private const val CHANNEL_ID = "mental_math"
const val EXTRA_DAILY_REMINDER = "daily_reminder"
const val EXTRA_DAILY_REMINDER_DATE = "daily_reminder_date"

@EntryPoint
@InstallIn(SingletonComponent::class)
interface NotificationWorkerEntryPoint {
    fun gameRecordRepository(): GameRecordRepository
}

class NotificationWorker(context: Context, workerParams: WorkerParameters) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val notificationMode = repeatIntervalToMode(inputData.getInt("repeat_interval_days", 0))
        val today = LocalDate.now()
        val dailyStreak = if (notificationMode == NotificationMode.DAILY) loadStreakIfDailyOpen(today) else 0
        val dailyTitle = "${applicationContext.getString(R.string.daily_challenge)} ${AppLocale.formatDayAndMonth(today)}"

        when (dailyStreak) {
            0 -> {
                showNotification(
                    title = applicationContext.getString(R.string.notification_title),
                    text = applicationContext.getString(R.string.notification_text),
                    dailyDate = null
                )
            }
            1 -> {
                showNotification(
                    title = dailyTitle,
                    text = applicationContext.getString(R.string.daily_notification_text_one),
                    dailyDate = today
                )
            }
            else -> {
                showNotification(
                    title = dailyTitle,
                    text = AppLocale.format(applicationContext.getString(R.string.daily_notification_text_other), dailyStreak),
                    dailyDate = today
                )
            }
        }

        NotificationScheduler.scheduleNotificationWork(
            applicationContext,
            notificationMode,
            inputData.getLong("anchor_time", 0L)
        )

        return Result.success()
    }

    private suspend fun loadStreakIfDailyOpen(today: LocalDate): Int {
        val gameRecordRepository = EntryPointAccessors
            .fromApplication(applicationContext, NotificationWorkerEntryPoint::class.java)
            .gameRecordRepository()
        val dailyStatus = DailyChallenge.status(gameRecordRepository.findPlayedDailies(), today)
        return if (dailyStatus.isPlayable) dailyStatus.streak else 0
    }

    private fun showNotification(title: String, text: String, dailyDate: LocalDate?) {
        createNotificationChannel()
        val notificationManager =
            applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
            putExtra(EXTRA_DAILY_REMINDER, dailyDate != null)
            putExtra(EXTRA_DAILY_REMINDER_DATE, dailyDate?.toString())
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(R.drawable.icon_notification_monochrome)
            .setColor(Color(0xFF3C3F41).toArgb())
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setDefaults(Notification.DEFAULT_SOUND or Notification.DEFAULT_VIBRATE)
            .setLights(0, 0, 0)
            .build()

        notificationManager.notify(0, notification)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                applicationContext.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = applicationContext.getString(R.string.notification_channel_description)
            }

            val notificationManager =
                applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun repeatIntervalToMode(repeatInterval: Int): NotificationMode {
        return when (repeatInterval) {
            1 -> NotificationMode.DAILY
            3 -> NotificationMode.THREEDAILY
            7 -> NotificationMode.WEEKLY
            else -> NotificationMode.OFF
        }
    }
}
