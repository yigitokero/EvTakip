package com.yigitokero.evtakip.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.yigitokero.evtakip.EvTakipApplication
import com.yigitokero.evtakip.data.local.entity.NotificationLogEntity
import com.yigitokero.evtakip.domain.CustomReminderItem
import com.yigitokero.evtakip.domain.MaintenanceNotificationItem
import com.yigitokero.evtakip.domain.NotificationPlanInput
import com.yigitokero.evtakip.domain.NotificationPlanner
import com.yigitokero.evtakip.domain.NotificationSettings
import com.yigitokero.evtakip.domain.WarrantyNotificationItem
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.ZoneId

class NotificationWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as EvTakipApplication
        val container = app.container
        return try {
            val settings = container.settingsRepository.settings.first()
            if (!settings.notificationsEnabled) return Result.success()

            val now = LocalDate.now(ZoneId.systemDefault())
            val maintenances = container.maintenanceRepository.observeAll()
                .first()
                .filter { !it.maintenance.isCompleted }
                .map {
                    MaintenanceNotificationItem(
                        id = it.maintenance.id,
                        deviceName = it.deviceName,
                        title = it.maintenance.title,
                        dueDate = it.maintenance.dueDate,
                    )
                }
            val warranties = container.deviceRepository.getAllDevicesWithWarranty()
                .mapNotNull { item ->
                    val end = item.warranty?.endDate ?: return@mapNotNull null
                    WarrantyNotificationItem(item.device.id, item.device.name, end)
                }
            val custom = container.reminderRepository.getForDate(now).map {
                CustomReminderItem(it.id, it.title, it.message, it.triggerDate)
            }
            val logDao = container.database.notificationLogDao()
            val sentKeys = logDao.getAllKeys().toSet()

            val planned = NotificationPlanner.plan(
                NotificationPlanInput(
                    today = now,
                    settings = NotificationSettings.from(settings),
                    maintenances = maintenances,
                    warranties = warranties,
                    customReminders = custom,
                    alreadySentKeys = sentKeys,
                )
            )

            planned.forEach { info ->
                NotificationHelper.post(applicationContext, info)
                logDao.insertLog(
                    NotificationLogEntity(
                        dedupeKey = info.key,
                        notificationId = NotificationPlanner.notificationId(info.key),
                    )
                )
            }

            custom.forEach { reminder ->
                val entity = container.reminderRepository.getById(reminder.id)
                if (entity != null && !entity.isDone) {
                    container.reminderRepository.save(entity.copy(isDone = true))
                }
            }

            logDao.deleteBefore(System.currentTimeMillis() - 365L * 24 * 60 * 60 * 1000)
            Result.success()
        } catch (error: Exception) {
            Result.retry()
        }
    }
}
