package com.yigitokero.evtakip.data.repository

import com.yigitokero.evtakip.data.local.dao.ReminderDao
import com.yigitokero.evtakip.data.local.entity.ReminderEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class ReminderRepository(private val reminderDao: ReminderDao) {
    fun observeAll(): Flow<List<ReminderEntity>> = reminderDao.observeAll()

    suspend fun getById(id: Long): ReminderEntity? = reminderDao.getById(id)

    suspend fun getForDate(date: LocalDate): List<ReminderEntity> = reminderDao.getForDate(date)

    suspend fun getPending(): List<ReminderEntity> = reminderDao.getPending()

    suspend fun save(reminder: ReminderEntity): Long =
        if (reminder.id == 0L) reminderDao.insert(reminder) else {
            reminderDao.update(reminder)
            reminder.id
        }

    suspend fun delete(id: Long) = reminderDao.deleteById(id)

    suspend fun getAll(): List<ReminderEntity> = reminderDao.getAll()

    suspend fun insertAll(items: List<ReminderEntity>) = reminderDao.insertAll(items)

    suspend fun deleteAll() = reminderDao.deleteAll()
}
