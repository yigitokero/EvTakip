package com.yigitokero.evtakip.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import java.time.LocalDate

@Entity(
    tableName = "devices",
    indices = [Index("category")],
)
data class DeviceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val customCategory: String = "",
    val brand: String = "",
    val model: String = "",
    val serialNumber: String = "",
    val purchaseDate: LocalDate? = null,
    val purchasePrice: Double? = null,
    val photoPath: String? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "warranties",
    foreignKeys = [
        ForeignKey(
            entity = DeviceEntity::class,
            parentColumns = ["id"],
            childColumns = ["deviceId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("deviceId")],
)
data class WarrantyEntity(
    @PrimaryKey val deviceId: Long,
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
    val notes: String = "",
    val documentPath: String? = null,
)

data class DeviceWithWarranty(
    @Embedded val device: DeviceEntity,
    @Relation(parentColumn = "id", entityColumn = "deviceId")
    val warranty: WarrantyEntity?,
)

@Entity(
    tableName = "maintenances",
    foreignKeys = [
        ForeignKey(
            entity = DeviceEntity::class,
            parentColumns = ["id"],
            childColumns = ["deviceId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("deviceId"), Index("dueDate")],
)
data class MaintenanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val deviceId: Long,
    val title: String,
    val description: String = "",
    val dueDate: LocalDate,
    val recurrenceMonths: Int = 0,
    val isCompleted: Boolean = false,
    val completedDate: LocalDate? = null,
    val dateLocked: Boolean = false,
    val requiresProfessional: Boolean = false,
    val templateKey: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

data class MaintenanceWithDevice(
    @Embedded val maintenance: MaintenanceEntity,
    @ColumnInfo(name = "deviceName") val deviceName: String,
    @ColumnInfo(name = "deviceCategory") val deviceCategory: String,
)

@Entity(
    tableName = "service_records",
    foreignKeys = [
        ForeignKey(
            entity = DeviceEntity::class,
            parentColumns = ["id"],
            childColumns = ["deviceId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("deviceId"), Index("date")],
)
data class ServiceRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val deviceId: Long,
    val date: LocalDate,
    val type: String,
    val description: String,
    val serviceName: String = "",
    val servicePhone: String = "",
    val cost: Double? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

data class ServiceRecordWithDevice(
    @Embedded val record: ServiceRecordEntity,
    @ColumnInfo(name = "deviceName") val deviceName: String,
)

@Entity(
    tableName = "attachments",
    foreignKeys = [
        ForeignKey(
            entity = DeviceEntity::class,
            parentColumns = ["id"],
            childColumns = ["deviceId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = ServiceRecordEntity::class,
            parentColumns = ["id"],
            childColumns = ["serviceRecordId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("deviceId"), Index("serviceRecordId")],
)
data class AttachmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val deviceId: Long,
    val serviceRecordId: Long? = null,
    val type: String,
    val displayName: String,
    val filePath: String,
    val mimeType: String = "",
    val sizeBytes: Long = 0,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "reminders",
    foreignKeys = [
        ForeignKey(
            entity = DeviceEntity::class,
            parentColumns = ["id"],
            childColumns = ["deviceId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("deviceId"), Index("triggerDate")],
)
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val deviceId: Long? = null,
    val title: String,
    val message: String = "",
    val triggerDate: LocalDate,
    val isDone: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "notification_log")
data class NotificationLogEntity(
    @PrimaryKey val dedupeKey: String,
    val notificationId: Int,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "maintenance_templates")
data class MaintenanceTemplateEntity(
    @PrimaryKey val key: String,
    val deviceCategory: String,
    val title: String,
    val description: String,
    val recommendedMonths: String,
    val recurrenceMonths: Int,
    val requiresProfessional: Boolean,
    val sourceType: String,
    val sourceNote: String,
)
