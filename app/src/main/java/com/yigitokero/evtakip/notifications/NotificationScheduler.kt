package com.yigitokero.evtakip.notifications

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

object NotificationScheduler {
    const val DAILY_WORK_NAME = "evtakip_daily_notifications"
    const val IMMEDIATE_WORK_NAME = "evtakip_immediate_check"
    private const val CUSTOM_PREFIX = "evtakip_custom_reminder_"

    fun ensureDaily(context: Context) {
        val delay = delayUntilNext(LocalTime.of(9, 0))
        val request = PeriodicWorkRequestBuilder<NotificationWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(delay.toMillis(), TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            DAILY_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }

    fun cancelDaily(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(DAILY_WORK_NAME)
        WorkManager.getInstance(context).cancelUniqueWork(IMMEDIATE_WORK_NAME)
    }

    fun runImmediateCheck(context: Context) {
        val request = OneTimeWorkRequestBuilder<NotificationWorker>().build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            IMMEDIATE_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request,
        )
    }

    fun scheduleCustomReminder(context: Context, id: Long, triggerDate: LocalDate) {
        val target = triggerDate.atTime(9, 0).atZone(ZonedDateTime.now().zone)
        val now = ZonedDateTime.now()
        val effective = if (target.isAfter(now)) target else now.plusMinutes(1)
        val delay = Duration.between(now, effective).toMillis().coerceAtLeast(0)
        val request = OneTimeWorkRequestBuilder<NotificationWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            "$CUSTOM_PREFIX$id",
            ExistingWorkPolicy.REPLACE,
            request,
        )
    }

    fun cancelCustomReminder(context: Context, id: Long) {
        WorkManager.getInstance(context).cancelUniqueWork("$CUSTOM_PREFIX$id")
    }

    private fun delayUntilNext(time: LocalTime): Duration {
        val now = ZonedDateTime.now()
        var target = now.toLocalDate().atTime(time).atZone(now.zone)
        if (!target.isAfter(now)) target = target.plusDays(1)
        return Duration.between(now, target)
    }
}
