package com.yigitokero.evtakip

import android.content.Context
import com.yigitokero.evtakip.backup.BackupManager
import com.yigitokero.evtakip.data.local.AppDatabase
import com.yigitokero.evtakip.data.preferences.SettingsRepository
import com.yigitokero.evtakip.data.repository.DeviceRepository
import com.yigitokero.evtakip.data.repository.MaintenanceRepository
import com.yigitokero.evtakip.data.repository.RecordRepository
import com.yigitokero.evtakip.data.repository.ReminderRepository
import com.yigitokero.evtakip.data.repository.TemplateRepository
import com.yigitokero.evtakip.storage.FileStorage

class AppContainer(context: Context) {
    val appContext: Context = context.applicationContext
    val database: AppDatabase = AppDatabase.get(context)
    val fileStorage = FileStorage(context)
    val settingsRepository = SettingsRepository(context)

    val deviceRepository = DeviceRepository(
        deviceDao = database.deviceDao(),
        warrantyDao = database.warrantyDao(),
        attachmentDao = database.attachmentDao(),
        fileStorage = fileStorage,
    )
    val maintenanceRepository = MaintenanceRepository(database.maintenanceDao())
    val recordRepository = RecordRepository(database.serviceRecordDao())
    val reminderRepository = ReminderRepository(database.reminderDao())
    val templateRepository = TemplateRepository(database.templateDao())
    val backupManager = BackupManager(context, database, fileStorage)
}
