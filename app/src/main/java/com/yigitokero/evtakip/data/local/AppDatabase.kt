package com.yigitokero.evtakip.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.yigitokero.evtakip.data.local.dao.AttachmentDao
import com.yigitokero.evtakip.data.local.dao.DeviceDao
import com.yigitokero.evtakip.data.local.dao.MaintenanceDao
import com.yigitokero.evtakip.data.local.dao.NotificationLogDao
import com.yigitokero.evtakip.data.local.dao.ReminderDao
import com.yigitokero.evtakip.data.local.dao.ServiceRecordDao
import com.yigitokero.evtakip.data.local.dao.TemplateDao
import com.yigitokero.evtakip.data.local.dao.WarrantyDao
import com.yigitokero.evtakip.data.local.entity.AttachmentEntity
import com.yigitokero.evtakip.data.local.entity.DeviceEntity
import com.yigitokero.evtakip.data.local.entity.MaintenanceEntity
import com.yigitokero.evtakip.data.local.entity.MaintenanceTemplateEntity
import com.yigitokero.evtakip.data.local.entity.NotificationLogEntity
import com.yigitokero.evtakip.data.local.entity.ReminderEntity
import com.yigitokero.evtakip.data.local.entity.ServiceRecordEntity
import com.yigitokero.evtakip.data.local.entity.WarrantyEntity

@Database(
    entities = [
        DeviceEntity::class,
        WarrantyEntity::class,
        MaintenanceEntity::class,
        ServiceRecordEntity::class,
        AttachmentEntity::class,
        ReminderEntity::class,
        NotificationLogEntity::class,
        MaintenanceTemplateEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun deviceDao(): DeviceDao
    abstract fun warrantyDao(): WarrantyDao
    abstract fun maintenanceDao(): MaintenanceDao
    abstract fun serviceRecordDao(): ServiceRecordDao
    abstract fun attachmentDao(): AttachmentDao
    abstract fun reminderDao(): ReminderDao
    abstract fun notificationLogDao(): NotificationLogDao
    abstract fun templateDao(): TemplateDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "evtakip.db",
                )
                    // Şema değişikliklerinde migration yazılmalıdır; kullanıcı verisi silinmez.
                    .build()
                    .also { instance = it }
            }
    }
}
