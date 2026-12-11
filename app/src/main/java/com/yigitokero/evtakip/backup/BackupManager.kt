package com.yigitokero.evtakip.backup

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.yigitokero.evtakip.data.local.AppDatabase
import com.yigitokero.evtakip.data.local.entity.DeviceEntity
import com.yigitokero.evtakip.data.local.entity.MaintenanceEntity
import com.yigitokero.evtakip.data.local.entity.ReminderEntity
import com.yigitokero.evtakip.data.local.entity.ServiceRecordEntity
import com.yigitokero.evtakip.data.local.entity.WarrantyEntity
import com.yigitokero.evtakip.storage.FileStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate

@Serializable
data class BackupData(
    val version: Int = 1,
    val exportedAt: String,
    val devices: List<DeviceDto>,
    val warranties: List<WarrantyDto>,
    val maintenances: List<MaintenanceDto>,
    val serviceRecords: List<ServiceRecordDto>,
    val reminders: List<ReminderDto>,
)

@Serializable
data class DeviceDto(
    val name: String,
    val category: String,
    val customCategory: String = "",
    val brand: String = "",
    val model: String = "",
    val serialNumber: String = "",
    val purchaseDate: String? = null,
    val purchasePrice: Double? = null,
    val notes: String = "",
    val createdAt: Long,
)

@Serializable
data class WarrantyDto(
    val deviceIndex: Int,
    val startDate: String? = null,
    val endDate: String? = null,
    val notes: String = "",
)

@Serializable
data class MaintenanceDto(
    val deviceIndex: Int,
    val title: String,
    val description: String = "",
    val dueDate: String,
    val recurrenceMonths: Int = 0,
    val isCompleted: Boolean = false,
    val completedDate: String? = null,
    val dateLocked: Boolean = false,
    val requiresProfessional: Boolean = false,
    val templateKey: String? = null,
    val createdAt: Long,
)

@Serializable
data class ServiceRecordDto(
    val deviceIndex: Int,
    val date: String,
    val type: String,
    val description: String,
    val serviceName: String = "",
    val servicePhone: String = "",
    val cost: Double? = null,
    val notes: String = "",
    val createdAt: Long,
)

@Serializable
data class ReminderDto(
    val deviceIndex: Int? = null,
    val title: String,
    val message: String = "",
    val triggerDate: String,
    val isDone: Boolean = false,
    val createdAt: Long,
)

class BackupManager(
    private val context: Context,
    private val database: AppDatabase,
    private val fileStorage: FileStorage,
) {
    private val json = Json {
        prettyPrint = true
        encodeDefaults = true
        ignoreUnknownKeys = true
    }

    suspend fun exportTo(uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val devices = database.deviceDao().getAll()
            val deviceIndex = devices.mapIndexed { index, device -> device.id to index }.toMap()
            val warranties = database.warrantyDao().getAll()
            val records = database.serviceRecordDao().getAll()
            val maintenances = database.maintenanceDao().getAll()
            val reminders = database.reminderDao().getAll()

            val data = BackupData(
                exportedAt = java.time.Instant.now().toString(),
                devices = devices.map { it.toDto() },
                warranties = warranties.mapNotNull { warranty ->
                    warranty.deviceId.let { deviceIndex[it] }?.let { index ->
                        WarrantyDto(index, warranty.startDate?.toString(), warranty.endDate?.toString(), warranty.notes)
                    }
                },
                maintenances = maintenances.mapNotNull { item ->
                    deviceIndex[item.deviceId]?.let { index ->
                        MaintenanceDto(
                            deviceIndex = index,
                            title = item.title,
                            description = item.description,
                            dueDate = item.dueDate.toString(),
                            recurrenceMonths = item.recurrenceMonths,
                            isCompleted = item.isCompleted,
                            completedDate = item.completedDate?.toString(),
                            dateLocked = item.dateLocked,
                            requiresProfessional = item.requiresProfessional,
                            templateKey = item.templateKey,
                            createdAt = item.createdAt,
                        )
                    }
                },
                serviceRecords = records.mapNotNull { record ->
                    deviceIndex[record.deviceId]?.let { index ->
                        ServiceRecordDto(
                            deviceIndex = index,
                            date = record.date.toString(),
                            type = record.type,
                            description = record.description,
                            serviceName = record.serviceName,
                            servicePhone = record.servicePhone,
                            cost = record.cost,
                            notes = record.notes,
                            createdAt = record.createdAt,
                        )
                    }
                },
                reminders = reminders.map { reminder ->
                    ReminderDto(
                        deviceIndex = reminder.deviceId?.let { deviceIndex[it] },
                        title = reminder.title,
                        message = reminder.message,
                        triggerDate = reminder.triggerDate.toString(),
                        isDone = reminder.isDone,
                        createdAt = reminder.createdAt,
                    )
                },
            )
            val output = context.contentResolver.openOutputStream(uri)
                ?: error("Dosya oluşturulamadı.")
            output.use { it.write(json.encodeToString(data).toByteArray(Charsets.UTF_8)) }
            data.devices.size
        }
    }

    suspend fun importFrom(uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val text = context.contentResolver.openInputStream(uri)?.use {
                it.readBytes().toString(Charsets.UTF_8)
            } ?: error("Dosya okunamadı.")
            val data = json.decodeFromString<BackupData>(text)
            require(data.version <= 1) { "Desteklenmeyen yedek sürümü." }
            require(data.devices.isNotEmpty() || data.maintenances.isEmpty()) {
                "Yedek dosyası geçersiz görünüyor."
            }

            // Eski belge dosyaları temizlenir; JSON yedeği belge dosyalarını içermez.
            database.attachmentDao().getAll().forEach { fileStorage.delete(it.filePath) }

            database.withTransaction {
                database.attachmentDao().deleteAll()
                database.reminderDao().deleteAll()
                database.maintenanceDao().deleteAll()
                database.serviceRecordDao().deleteAll()
                database.warrantyDao().deleteAll()
                database.deviceDao().deleteAll()
                database.notificationLogDao().deleteAll()

                val idMap = mutableMapOf<Int, Long>()
                data.devices.forEachIndexed { index, dto ->
                    val id = database.deviceDao().insert(
                        DeviceEntity(
                            name = dto.name,
                            category = dto.category,
                            customCategory = dto.customCategory,
                            brand = dto.brand,
                            model = dto.model,
                            serialNumber = dto.serialNumber,
                            purchaseDate = dto.purchaseDate?.let(LocalDate::parse),
                            purchasePrice = dto.purchasePrice,
                            photoPath = null,
                            notes = dto.notes,
                            createdAt = dto.createdAt,
                        )
                    )
                    idMap[index] = id
                }
                data.warranties.forEach { dto ->
                    val deviceId = idMap[dto.deviceIndex] ?: return@forEach
                    database.warrantyDao().upsert(
                        WarrantyEntity(
                            deviceId = deviceId,
                            startDate = dto.startDate?.let(LocalDate::parse),
                            endDate = dto.endDate?.let(LocalDate::parse),
                            notes = dto.notes,
                        )
                    )
                }
                database.maintenanceDao().insertAll(
                    data.maintenances.mapNotNull { dto ->
                        val deviceId = idMap[dto.deviceIndex] ?: return@mapNotNull null
                        MaintenanceEntity(
                            deviceId = deviceId,
                            title = dto.title,
                            description = dto.description,
                            dueDate = LocalDate.parse(dto.dueDate),
                            recurrenceMonths = dto.recurrenceMonths,
                            isCompleted = dto.isCompleted,
                            completedDate = dto.completedDate?.let(LocalDate::parse),
                            dateLocked = dto.dateLocked,
                            requiresProfessional = dto.requiresProfessional,
                            templateKey = dto.templateKey,
                            createdAt = dto.createdAt,
                        )
                    }
                )
                database.serviceRecordDao().insertAll(
                    data.serviceRecords.mapNotNull { dto ->
                        val deviceId = idMap[dto.deviceIndex] ?: return@mapNotNull null
                        ServiceRecordEntity(
                            deviceId = deviceId,
                            date = LocalDate.parse(dto.date),
                            type = dto.type,
                            description = dto.description,
                            serviceName = dto.serviceName,
                            servicePhone = dto.servicePhone,
                            cost = dto.cost,
                            notes = dto.notes,
                            createdAt = dto.createdAt,
                        )
                    }
                )
                database.reminderDao().insertAll(
                    data.reminders.map { dto ->
                        ReminderEntity(
                            deviceId = dto.deviceIndex?.let { idMap[it] },
                            title = dto.title,
                            message = dto.message,
                            triggerDate = LocalDate.parse(dto.triggerDate),
                            isDone = dto.isDone,
                            createdAt = dto.createdAt,
                        )
                    }
                )
            }
            data.devices.size
        }
    }

    private fun DeviceEntity.toDto() = DeviceDto(
        name = name,
        category = category,
        customCategory = customCategory,
        brand = brand,
        model = model,
        serialNumber = serialNumber,
        purchaseDate = purchaseDate?.toString(),
        purchasePrice = purchasePrice,
        notes = notes,
        createdAt = createdAt,
    )
}
