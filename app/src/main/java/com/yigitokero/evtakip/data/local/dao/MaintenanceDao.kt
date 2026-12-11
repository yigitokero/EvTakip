package com.yigitokero.evtakip.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.yigitokero.evtakip.data.local.entity.MaintenanceEntity
import com.yigitokero.evtakip.data.local.entity.MaintenanceWithDevice
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface MaintenanceDao {
    @Query(
        """
        SELECT m.*, d.name AS deviceName, d.category AS deviceCategory
        FROM maintenances m
        INNER JOIN devices d ON d.id = m.deviceId
        ORDER BY m.isCompleted ASC, m.dueDate ASC
        """
    )
    fun observeAllWithDevice(): Flow<List<MaintenanceWithDevice>>

    @Query(
        """
        SELECT m.*, d.name AS deviceName, d.category AS deviceCategory
        FROM maintenances m
        INNER JOIN devices d ON d.id = m.deviceId
        WHERE m.isCompleted = 0
        ORDER BY m.dueDate ASC
        """
    )
    fun observeOpenWithDevice(): Flow<List<MaintenanceWithDevice>>

    @Query(
        """
        SELECT m.*, d.name AS deviceName, d.category AS deviceCategory
        FROM maintenances m
        INNER JOIN devices d ON d.id = m.deviceId
        WHERE m.deviceId = :deviceId
        ORDER BY m.isCompleted ASC, m.dueDate ASC
        """
    )
    fun observeByDevice(deviceId: Long): Flow<List<MaintenanceWithDevice>>

    @Query("SELECT * FROM maintenances WHERE id = :id")
    suspend fun getById(id: Long): MaintenanceEntity?

    @Query("SELECT * FROM maintenances WHERE deviceId = :deviceId ORDER BY dueDate ASC")
    suspend fun getByDevice(deviceId: Long): List<MaintenanceEntity>

    @Query("SELECT * FROM maintenances WHERE isCompleted = 0 ORDER BY dueDate ASC")
    suspend fun getOpen(): List<MaintenanceEntity>

    @Query("SELECT * FROM maintenances ORDER BY dueDate ASC")
    suspend fun getAll(): List<MaintenanceEntity>

    @Insert
    suspend fun insert(maintenance: MaintenanceEntity): Long

    @Insert
    suspend fun insertAll(maintenances: List<MaintenanceEntity>)

    @Update
    suspend fun update(maintenance: MaintenanceEntity)

    @Query("DELETE FROM maintenances WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM maintenances")
    suspend fun deleteAll()
}
