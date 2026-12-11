package com.yigitokero.evtakip.domain

import com.yigitokero.evtakip.domain.model.WarrantyStatus
import java.time.LocalDate
import java.time.temporal.ChronoUnit

object WarrantyCalculator {
    const val EXPIRING_THRESHOLD_DAYS = 30L

    fun daysRemaining(endDate: LocalDate?, today: LocalDate): Long? =
        endDate?.let { ChronoUnit.DAYS.between(today, it) }

    fun status(endDate: LocalDate?, today: LocalDate): WarrantyStatus {
        if (endDate == null) return WarrantyStatus.UNKNOWN
        val remaining = ChronoUnit.DAYS.between(today, endDate)
        return when {
            remaining < 0 -> WarrantyStatus.EXPIRED
            remaining <= EXPIRING_THRESHOLD_DAYS -> WarrantyStatus.EXPIRING_SOON
            else -> WarrantyStatus.ACTIVE
        }
    }

    fun durationLabel(startDate: LocalDate?, endDate: LocalDate?): String? {
        if (startDate == null || endDate == null || endDate.isBefore(startDate)) return null
        val months = ChronoUnit.MONTHS.between(startDate, endDate)
        if (months <= 0) return "1 aydan kısa"
        return when {
            months % 12 == 0L -> "${months / 12} yıl"
            months > 12 -> "${months / 12} yıl ${months % 12} ay"
            else -> "$months ay"
        }
    }

    fun isWithinNotification(endDate: LocalDate?, today: LocalDate, daysBefore: Int): Boolean {
        if (endDate == null) return false
        return endDate.minusDays(daysBefore.toLong()) == today && !endDate.isBefore(today)
    }
}
