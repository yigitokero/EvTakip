package com.yigitokero.evtakip.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.yigitokero.evtakip.data.local.entity.AttachmentEntity
import com.yigitokero.evtakip.data.local.entity.NotificationLogEntity
import com.yigitokero.evtakip.data.local.entity.ReminderEntity
import com.yigitokero.evtakip.data.local.entity.ServiceRecordEntity
import com.yigitokero.evtakip.data.local.entity.ServiceRecordWithDevice
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface ServiceRecordDao {
    @Query(
        """
        SELECT r.*, d.name AS deviceName
        FROM service_records r
        INNER JOIN devices d ON d.id = r.deviceId
        ORDER BY r.date DESC, r.id DESC
        """
    )
    fun observeAllWithDevice(): Flow<List<ServiceRecordWithDevice>>

    @Query(
        """
        SELECT r.*, d.name AS deviceName
        FROM service_records r
        INNER JOIN devices d ON d.id = r.deviceId
        WHERE r.deviceId = :deviceId
        ORDER BY r.date DESC, r.id DESC
        """
    )
    fun observeByDevice(deviceId: Long): Flow<List<ServiceRecordWithDevice>>

    @Query("SELECT * FROM service_records WHERE id = :id")
    suspend fun getById(id: Long): ServiceRecordEntity?

    @Query("SELECT * FROM service_records ORDER BY date ASC")
    suspend fun getAll(): List<ServiceRecordEntity>

    @Insert
    suspend fun insert(record: ServiceRecordEntity): Long

    @Insert
    suspend fun insertAll(records: List<ServiceRecordEntity>)

    @Update
    suspend fun update(record: ServiceRecordEntity)

    @Query("DELETE FROM service_records WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM service_records")
    suspend fun deleteAll()
}

@Dao
interface AttachmentDao {
    @Query("SELECT * FROM attachments WHERE deviceId = :deviceId ORDER BY createdAt DESC")
    fun observeByDevice(deviceId: Long): Flow<List<AttachmentEntity>>

    @Query("SELECT * FROM attachments WHERE serviceRecordId = :serviceRecordId ORDER BY createdAt DESC")
    fun observeByServiceRecord(serviceRecordId: Long): Flow<List<AttachmentEntity>>

    @Query("SELECT * FROM attachments WHERE serviceRecordId = :serviceRecordId")
    suspend fun getByServiceRecord(serviceRecordId: Long): List<AttachmentEntity>

    @Query("SELECT * FROM attachments WHERE id = :id")
    suspend fun getById(id: Long): AttachmentEntity?

    @Query("SELECT * FROM attachments WHERE deviceId = :deviceId")
    suspend fun getByDevice(deviceId: Long): List<AttachmentEntity>

    @Query("SELECT * FROM attachments")
    suspend fun getAll(): List<AttachmentEntity>

    @Insert
    suspend fun insert(attachment: AttachmentEntity): Long

    @Query("DELETE FROM attachments WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM attachments WHERE deviceId = :deviceId")
    suspend fun deleteByDevice(deviceId: Long)

    @Query("DELETE FROM attachments")
    suspend fun deleteAll()
}

@Dao
interface ReminderDao {
    @Query(
        """
        SELECT r.* FROM reminders r
        LEFT JOIN devices d ON d.id = r.deviceId
        ORDER BY r.triggerDate ASC
        """
    )
    fun observeAll(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE id = :id")
    suspend fun getById(id: Long): ReminderEntity?

    @Query("SELECT * FROM reminders WHERE triggerDate = :date AND isDone = 0")
    suspend fun getForDate(date: LocalDate): List<ReminderEntity>

    @Query("SELECT * FROM reminders WHERE isDone = 0")
    suspend fun getPending(): List<ReminderEntity>

    @Query("SELECT * FROM reminders ORDER BY triggerDate ASC")
    suspend fun getAll(): List<ReminderEntity>

    @Insert
    suspend fun insert(reminder: ReminderEntity): Long

    @Insert
    suspend fun insertAll(reminders: List<ReminderEntity>)

    @Update
    suspend fun update(reminder: ReminderEntity)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM reminders")
    suspend fun deleteAll()
}

@Dao
interface NotificationLogDao {
    @Query("SELECT dedupeKey FROM notification_log")
    suspend fun getAllKeys(): List<String>

    @Insert(onConflict = androidx.room.OnConflictStrategy.IGNORE)
    suspend fun insertLog(entry: NotificationLogEntity)

    @Insert(onConflict = androidx.room.OnConflictStrategy.IGNORE)
    suspend fun insertAll(entries: List<NotificationLogEntity>)

    @Query("DELETE FROM notification_log WHERE createdAt < :before")
    suspend fun deleteBefore(before: Long)

    @Query("DELETE FROM notification_log")
    suspend fun deleteAll()
}
