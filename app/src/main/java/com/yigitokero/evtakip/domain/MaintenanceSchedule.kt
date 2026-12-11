package com.yigitokero.evtakip.domain

import com.yigitokero.evtakip.domain.model.MaintenanceUrgency
import java.time.LocalDate
import java.time.temporal.ChronoUnit

object MaintenanceSchedule {
    const val DUE_SOON_DAYS = 14L

    fun daysUntil(dueDate: LocalDate, today: LocalDate): Long =
        ChronoUnit.DAYS.between(today, dueDate)

    fun urgency(dueDate: LocalDate, today: LocalDate, completed: Boolean): MaintenanceUrgency {
        if (completed) return MaintenanceUrgency.COMPLETED
        val days = daysUntil(dueDate, today)
        return when {
            days < 0 -> MaintenanceUrgency.OVERDUE
            days <= DUE_SOON_DAYS -> MaintenanceUrgency.DUE_SOON
            else -> MaintenanceUrgency.UPCOMING
        }
    }

    /**
     * Bir bakım tamamlandığında oluşacak sonraki tarih.
     * Kullanıcı tarihi sabitlediyse veya tekrarsız bakımda otomatik tarih üretilmez.
     */
    fun nextDueDate(completedOn: LocalDate, recurrenceMonths: Int, dateLocked: Boolean): LocalDate? {
        if (dateLocked || recurrenceMonths <= 0) return null
        return completedOn.plusMonths(recurrenceMonths.toLong())
    }

    /**
     * Mevsimsel şablon için ilk uygun tarih. Ay listesi boşsa null döner.
     * İçinde bulunulan ay öneriliyorsa kısa bir hazırlık süresi bırakılır.
     */
    fun nextSeasonalDate(today: LocalDate, months: List<Int>): LocalDate? {
        if (months.isEmpty()) return null
        val candidates = months.distinct().map { month ->
            when {
                month == today.monthValue -> today.plusDays(7)
                month > today.monthValue -> LocalDate.of(today.year, month, 1)
                else -> LocalDate.of(today.year + 1, month, 1)
            }
        }
        return candidates.minOrNull()
    }
}
