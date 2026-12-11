package com.yigitokero.evtakip.domain

import java.time.LocalDate

data class DeviceFormData(
    val name: String,
    val category: String,
    val customCategory: String,
    val brand: String,
    val model: String,
    val serialNumber: String,
    val purchaseDate: LocalDate?,
    val warrantyStart: LocalDate?,
    val warrantyEnd: LocalDate?,
    val purchasePrice: String,
    val notes: String,
)

data class DeviceValidationResult(
    val nameError: String? = null,
    val priceError: String? = null,
    val warrantyError: String? = null,
    val purchaseError: String? = null,
) {
    val isValid: Boolean
        get() = nameError == null && priceError == null &&
            warrantyError == null && purchaseError == null
}

object DeviceValidator {
    fun validate(form: DeviceFormData): DeviceValidationResult {
        val nameError = when {
            form.name.isBlank() -> "Cihaz adı zorunludur."
            form.name.trim().length > 80 -> "Cihaz adı en fazla 80 karakter olabilir."
            else -> null
        }
        val priceError = when {
            form.purchasePrice.isBlank() -> null
            com.yigitokero.evtakip.util.Money.parse(form.purchasePrice) == null ->
                "Geçerli bir fiyat girin."
            else -> null
        }
        val warrantyError = when {
            form.warrantyStart != null && form.warrantyEnd != null &&
                form.warrantyEnd.isBefore(form.warrantyStart) ->
                "Garanti bitiş tarihi başlangıçtan önce olamaz."
            else -> null
        }
        val purchaseError = when {
            form.purchaseDate != null && form.warrantyStart != null &&
                form.warrantyStart.isBefore(form.purchaseDate) ->
                "Garanti başlangıcı satın alma tarihinden önce olamaz."
            else -> null
        }
        return DeviceValidationResult(nameError, priceError, warrantyError, purchaseError)
    }
}
