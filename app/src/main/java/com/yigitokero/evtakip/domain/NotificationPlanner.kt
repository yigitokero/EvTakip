package com.yigitokero.evtakip.domain

import com.yigitokero.evtakip.domain.NotificationChannelType
import java.time.LocalDate

data class NotificationPlanInput(
    val today: LocalDate,
    val settings: NotificationSettings,
    val maintenances: List<MaintenanceNotificationItem>,
    val warranties: List<WarrantyNotificationItem>,
    val customReminders: List<CustomReminderItem>,
    val alreadySentKeys: Set<String>,
)

object NotificationPlanner {

    fun notificationId(key: String): Int {
        val hash = key.hashCode() and 0x7fffffff
        return if (hash == 0) 1 else hash
    }

    fun plan(input: NotificationPlanInput): List<NotificationInfo> {
        if (!input.settings.enabled) return emptyList()

        val result = LinkedHashMap<String, NotificationInfo>()
        val sent = input.alreadySentKeys

        input.maintenances.forEach { item ->
            input.settings.maintenanceDays.forEach { daysBefore ->
                val target = item.dueDate.minusDays(daysBefore.toLong())
                if (target == input.today) {
                    val key = "maintenance:${item.id}:$daysBefore"
                    if (key !in sent) {
                        val message = if (daysBefore == 0) {
                            "\"${item.title}\" bugün yapılmalı. Cihaz: ${item.deviceName}."
                        } else {
                            "\"${item.title}\" için $daysBefore gün kaldı. Cihaz: ${item.deviceName}."
                        }
                        result[key] = NotificationInfo(
                            key = key,
                            title = "Bakım hatırlatması",
                            message = message,
                            channel = NotificationChannelType.MAINTENANCE,
                        )
                    }
                }
            }

            if (item.dueDate.isBefore(input.today)) {
                val daysLate = java.time.temporal.ChronoUnit.DAYS.between(item.dueDate, input.today)
                // Geciken bakım için haftada en fazla bir bildirim üretilir.
                val week = input.today.toEpochDay() / 7
                val key = "maintenance-overdue:${item.id}:$week"
                if (key !in sent) {
                    result[key] = NotificationInfo(
                        key = key,
                        title = "Geciken bakım",
                        message = "\"${item.title}\" $daysLate gün gecikti. Cihaz: ${item.deviceName}.",
                        channel = NotificationChannelType.MAINTENANCE,
                    )
                }
            }
        }

        input.warranties.forEach { item ->
            input.settings.warrantyDays.forEach { daysBefore ->
                val target = item.endDate.minusDays(daysBefore.toLong())
                if (target == input.today && !item.endDate.isBefore(input.today)) {
                    val key = "warranty:${item.deviceId}:$daysBefore"
                    if (key !in sent) {
                        val message = if (daysBefore == 0) {
                            "${item.deviceName} cihazının garantisi bugün sona eriyor."
                        } else {
                            "${item.deviceName} cihazının garantisi $daysBefore gün sonra sona eriyor."
                        }
                        result[key] = NotificationInfo(
                            key = key,
                            title = "Garanti hatırlatması",
                            message = message,
                            channel = NotificationChannelType.WARRANTY,
                        )
                    }
                }
            }
        }

        input.customReminders.forEach { reminder ->
            if (reminder.triggerDate == input.today) {
                val key = "custom:${reminder.id}"
                if (key !in sent) {
                    result[key] = NotificationInfo(
                        key = key,
                        title = "Hatırlatma: ${reminder.title}",
                        message = reminder.message.ifBlank { "${reminder.title} için hatırlatma." },
                        channel = NotificationChannelType.GENERAL,
                    )
                }
            }
        }

        return result.values.toList()
    }
}
