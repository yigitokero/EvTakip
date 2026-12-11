package com.yigitokero.evtakip.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.yigitokero.evtakip.data.local.entity.DeviceEntity
import com.yigitokero.evtakip.data.local.entity.DeviceWithWarranty
import com.yigitokero.evtakip.data.local.entity.WarrantyEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DeviceDao {
    @Query("SELECT * FROM devices ORDER BY name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<DeviceEntity>>

    @Query("SELECT * FROM devices WHERE id = :id")
    fun observeById(id: Long): Flow<DeviceEntity?>

    @Query("SELECT * FROM devices WHERE id = :id")
    suspend fun getById(id: Long): DeviceEntity?

    @Transaction
    @Query("SELECT * FROM devices ORDER BY name COLLATE NOCASE ASC")
    fun observeAllWithWarranty(): Flow<List<DeviceWithWarranty>>

    @Transaction
    @Query("SELECT * FROM devices WHERE id = :id")
    fun observeWithWarranty(id: Long): Flow<DeviceWithWarranty?>

    @Transaction
    @Query("SELECT * FROM devices WHERE id = :id")
    suspend fun getWithWarranty(id: Long): DeviceWithWarranty?

    @Query("SELECT * FROM devices ORDER BY name COLLATE NOCASE ASC")
    suspend fun getAll(): List<DeviceEntity>

    @Query("SELECT COUNT(*) FROM devices")
    fun observeCount(): Flow<Int>

    @Insert
    suspend fun insert(device: DeviceEntity): Long

    @Update
    suspend fun update(device: DeviceEntity)

    @Query("DELETE FROM devices WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM devices")
    suspend fun deleteAll()
}

@Dao
interface WarrantyDao {
    @Query("SELECT * FROM warranties WHERE deviceId = :deviceId")
    fun observeByDevice(deviceId: Long): Flow<WarrantyEntity?>

    @Query("SELECT * FROM warranties WHERE deviceId = :deviceId")
    suspend fun getByDevice(deviceId: Long): WarrantyEntity?

    @Query("SELECT * FROM warranties")
    suspend fun getAll(): List<WarrantyEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(warranty: WarrantyEntity)

    @Query("DELETE FROM warranties WHERE deviceId = :deviceId")
    suspend fun deleteByDevice(deviceId: Long)

    @Query("DELETE FROM warranties")
    suspend fun deleteAll()
}
