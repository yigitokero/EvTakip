package com.yigitokero.evtakip.domain

import com.yigitokero.evtakip.domain.model.ThemeMode
import java.time.LocalDate

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val notificationsEnabled: Boolean = true,
    val maintenanceDays: List<Int> = listOf(7, 3, 0),
    val warrantyDays: List<Int> = listOf(30, 7, 1),
)

data class NotificationSettings(
    val enabled: Boolean,
    val maintenanceDays: Set<Int>,
    val warrantyDays: Set<Int>,
) {
    companion object {
        fun from(settings: AppSettings) = NotificationSettings(
            enabled = settings.notificationsEnabled,
            maintenanceDays = settings.maintenanceDays.toSet(),
            warrantyDays = settings.warrantyDays.toSet(),
        )
    }
}

data class TemplateDefinition(
    val key: String,
    val deviceCategory: String,
    val title: String,
    val description: String,
    val recommendedMonths: List<Int>,
    val recurrenceMonths: Int,
    val requiresProfessional: Boolean,
    val sourceType: TemplateSourceType,
    val sourceNote: String,
)

enum class TemplateSourceType(val label: String) {
    MANUFACTURER("Üretici önerisi"),
    GENERAL("Genel bakım önerisi"),
    SAFETY("Güvenlik / zorunlu servis"),
}

data class NotificationInfo(
    val key: String,
    val title: String,
    val message: String,
    val channel: NotificationChannelType,
)

enum class NotificationChannelType(val channelId: String, val channelName: String) {
    MAINTENANCE("evtakip_maintenance", "Bakım hatırlatmaları"),
    WARRANTY("evtakip_warranty", "Garanti hatırlatmaları"),
    GENERAL("evtakip_general", "Hatırlatmalar"),
}

data class MaintenanceNotificationItem(
    val id: Long,
    val deviceName: String,
    val title: String,
    val dueDate: LocalDate,
)

data class WarrantyNotificationItem(
    val deviceId: Long,
    val deviceName: String,
    val endDate: LocalDate,
)

data class CustomReminderItem(
    val id: Long,
    val title: String,
    val message: String,
    val triggerDate: LocalDate,
)
