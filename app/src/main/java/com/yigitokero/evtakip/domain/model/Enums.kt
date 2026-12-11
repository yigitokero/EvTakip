package com.yigitokero.evtakip.domain.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.DevicesOther
import androidx.compose.material.icons.outlined.Kitchen
import androidx.compose.material.icons.outlined.LocalLaundryService
import androidx.compose.material.icons.outlined.Microwave
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.Water
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.Whatshot
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.ui.graphics.vector.ImageVector

enum class DeviceCategory(
    val label: String,
    val groupLabel: String,
) {
    KOMBI("Kombi", "Isıtma"),
    PETEK("Petek", "Isıtma"),
    SOFBEN("Şofben", "Isıtma"),
    ELEKTRIKLI_ISITICI("Elektrikli ısıtıcı", "Isıtma"),
    KLIMA("Klima", "Soğutma"),
    VANTILATOR("Vantilatör", "Soğutma"),
    BUZDOLABI("Buzdolabı", "Mutfak"),
    BULASIK_MAKINESI("Bulaşık makinesi", "Mutfak"),
    FIRIN("Fırın", "Mutfak"),
    OCAK("Ocak", "Mutfak"),
    MIKRODALGA("Mikrodalga", "Mutfak"),
    CAMASIR_MAKINESI("Çamaşır makinesi", "Çamaşır"),
    KURUTMA_MAKINESI("Kurutma makinesi", "Çamaşır"),
    ELEKTRIKLI_SUPURGE("Elektrikli süpürge", "Temizlik"),
    ROBOT_SUPURGE("Robot süpürge", "Temizlik"),
    SU_ARITMA("Su arıtma cihazı", "Diğer"),
    DIGER("Diğer", "Diğer");

    val icon: ImageVector
        get() = when (this) {
            KOMBI -> Icons.Outlined.Whatshot
            PETEK -> Icons.Outlined.WbSunny
            SOFBEN -> Icons.Outlined.WaterDrop
            ELEKTRIKLI_ISITICI -> Icons.Outlined.Thermostat
            KLIMA -> Icons.Outlined.AcUnit
            VANTILATOR -> Icons.Outlined.Air
            BUZDOLABI -> Icons.Outlined.Kitchen
            BULASIK_MAKINESI -> Icons.Outlined.Water
            FIRIN -> Icons.Outlined.Whatshot
            OCAK -> Icons.Outlined.Whatshot
            MIKRODALGA -> Icons.Outlined.Microwave
            CAMASIR_MAKINESI, KURUTMA_MAKINESI -> Icons.Outlined.LocalLaundryService
            ELEKTRIKLI_SUPURGE, ROBOT_SUPURGE -> Icons.Outlined.CleaningServices
            SU_ARITMA -> Icons.Outlined.WaterDrop
            DIGER -> Icons.Outlined.DevicesOther
        }

    companion object {
        fun fromKey(key: String?): DeviceCategory =
            entries.firstOrNull { it.name == key } ?: DIGER
    }
}

enum class ServiceType(val label: String) {
    ROUTINE_MAINTENANCE("Rutin bakım"),
    PROFESSIONAL_SERVICE("Profesyonel servis"),
    FAULT("Arıza"),
    PART_REPLACEMENT("Parça değişimi"),
    CLEANING("Temizlik"),
    WARRANTY_WORK("Garanti işlemi"),
    OTHER("Diğer");

    companion object {
        fun fromKey(key: String?): ServiceType =
            entries.firstOrNull { it.name == key } ?: OTHER
    }
}

enum class AttachmentType(val label: String) {
    DEVICE_PHOTO("Cihaz fotoğrafı"),
    INVOICE("Fatura"),
    WARRANTY_DOCUMENT("Garanti belgesi"),
    SERVICE_RECEIPT("Servis fişi"),
    OTHER("Diğer belge");

    companion object {
        fun fromKey(key: String?): AttachmentType =
            entries.firstOrNull { it.name == key } ?: OTHER
    }
}

enum class WarrantyStatus(val label: String) {
    ACTIVE("Garantili"),
    EXPIRING_SOON("Garanti bitişi yaklaşıyor"),
    EXPIRED("Garanti süresi dolmuş"),
    UNKNOWN("Garanti tarihi belirtilmemiş"),
}

enum class MaintenanceUrgency(val label: String) {
    OVERDUE("Gecikti"),
    DUE_SOON("Yaklaşıyor"),
    UPCOMING("Planlandı"),
    COMPLETED("Tamamlandı"),
}

enum class ThemeMode(val label: String) {
    SYSTEM("Sistem temasını takip et"),
    LIGHT("Açık tema"),
    DARK("Koyu tema");

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.firstOrNull { it.name == key } ?: SYSTEM
    }
}
