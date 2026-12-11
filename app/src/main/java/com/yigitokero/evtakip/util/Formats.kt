package com.yigitokero.evtakip.util

import com.yigitokero.evtakip.domain.model.WarrantyStatus
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Currency
import java.util.Locale

object DateFormats {
    val turkish: Locale = Locale.forLanguageTag("tr-TR")

    private val longDate = DateTimeFormatter.ofPattern("d MMMM yyyy", turkish)
    private val longDateWithDay = DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", turkish)
    private val shortDate = DateTimeFormatter.ofPattern("d MMM yyyy", turkish)

    fun long(date: LocalDate?): String = date?.format(longDate) ?: "—"
    fun longWithDay(date: LocalDate): String = date.format(longDateWithDay)
    fun short(date: LocalDate?): String = date?.format(shortDate) ?: "—"

    fun remainingDays(days: Long): String = when {
        days < 0 -> "${-days} gün gecikti"
        days == 0L -> "Bugün"
        days == 1L -> "Yarın"
        else -> "$days gün kaldı"
    }

    fun warrantyRemaining(end: LocalDate?, today: LocalDate): String {
        if (end == null) return "Tarih belirtilmedi"
        val days = ChronoUnit.DAYS.between(today, end)
        return when {
            days < 0 -> "${-days} gün önce doldu"
            days == 0L -> "Bugün sona eriyor"
            else -> "$days gün kaldı"
        }
    }

    fun warrantyStatusLabel(status: WarrantyStatus): String = status.label
}

object Money {
    private val formatter: NumberFormat = NumberFormat.getCurrencyInstance(DateFormats.turkish).apply {
        currency = Currency.getInstance("TRY")
        maximumFractionDigits = 2
        minimumFractionDigits = 0
    }

    fun format(value: Double?): String = value?.let { formatter.format(it) } ?: "—"

    fun parse(text: String): Double? {
        val cleaned = text.trim().replace("₺", "").replace("TL", "").replace(" ", "")
        if (cleaned.isBlank()) return null
        val normalized = when {
            cleaned.contains(',') && cleaned.contains('.') ->
                cleaned.replace(".", "").replace(',', '.')
            cleaned.contains(',') -> cleaned.replace(',', '.')
            else -> cleaned
        }
        return normalized.toDoubleOrNull()?.takeIf { it >= 0.0 }
    }
}
