package com.yigitokero.evtakip.data.repository

import com.yigitokero.evtakip.data.local.dao.ServiceRecordDao
import com.yigitokero.evtakip.data.local.entity.ServiceRecordEntity
import com.yigitokero.evtakip.data.local.entity.ServiceRecordWithDevice
import kotlinx.coroutines.flow.Flow

class RecordRepository(private val recordDao: ServiceRecordDao) {
    fun observeAll(): Flow<List<ServiceRecordWithDevice>> = recordDao.observeAllWithDevice()

    fun observeByDevice(deviceId: Long): Flow<List<ServiceRecordWithDevice>> =
        recordDao.observeByDevice(deviceId)

    suspend fun getById(id: Long): ServiceRecordEntity? = recordDao.getById(id)

    suspend fun save(record: ServiceRecordEntity): Long =
        if (record.id == 0L) recordDao.insert(record) else {
            recordDao.update(record)
            record.id
        }

    suspend fun delete(id: Long) = recordDao.deleteById(id)

    suspend fun getAll(): List<ServiceRecordEntity> = recordDao.getAll()

    suspend fun insertAll(items: List<ServiceRecordEntity>) = recordDao.insertAll(items)

    suspend fun deleteAll() = recordDao.deleteAll()
}
