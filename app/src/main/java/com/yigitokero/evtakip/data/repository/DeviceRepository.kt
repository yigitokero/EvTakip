package com.yigitokero.evtakip.data.repository

import android.net.Uri
import com.yigitokero.evtakip.data.local.dao.AttachmentDao
import com.yigitokero.evtakip.data.local.dao.DeviceDao
import com.yigitokero.evtakip.data.local.dao.WarrantyDao
import com.yigitokero.evtakip.data.local.entity.AttachmentEntity
import com.yigitokero.evtakip.data.local.entity.DeviceEntity
import com.yigitokero.evtakip.data.local.entity.DeviceWithWarranty
import com.yigitokero.evtakip.data.local.entity.WarrantyEntity
import com.yigitokero.evtakip.domain.DeviceFormData
import com.yigitokero.evtakip.domain.model.AttachmentType
import com.yigitokero.evtakip.storage.FileStorage
import com.yigitokero.evtakip.util.Money
import kotlinx.coroutines.flow.Flow

class DeviceRepository(
    private val deviceDao: DeviceDao,
    private val warrantyDao: WarrantyDao,
    private val attachmentDao: AttachmentDao,
    private val fileStorage: FileStorage,
) {
    fun observeDevices(): Flow<List<DeviceWithWarranty>> = deviceDao.observeAllWithWarranty()

    fun observeDevice(id: Long): Flow<DeviceWithWarranty?> = deviceDao.observeWithWarranty(id)

    fun observeDeviceEntity(id: Long): Flow<DeviceEntity?> = deviceDao.observeById(id)

    fun observeAttachments(deviceId: Long): Flow<List<AttachmentEntity>> =
        attachmentDao.observeByDevice(deviceId)

    fun observeRecordAttachments(recordId: Long): Flow<List<AttachmentEntity>> =
        attachmentDao.observeByServiceRecord(recordId)

    fun observeDeviceCount(): Flow<Int> = deviceDao.observeCount()

    suspend fun getDevice(id: Long): DeviceEntity? = deviceDao.getById(id)

    suspend fun getDeviceWithWarranty(id: Long): DeviceWithWarranty? = deviceDao.getWithWarranty(id)

    suspend fun saveDevice(id: Long?, form: DeviceFormData, photoPath: String?): Long {
        val existing = id?.let { deviceDao.getById(it) }
        val entity = DeviceEntity(
            id = existing?.id ?: 0,
            name = form.name.trim(),
            category = form.category,
            customCategory = form.customCategory.trim(),
            brand = form.brand.trim(),
            model = form.model.trim(),
            serialNumber = form.serialNumber.trim(),
            purchaseDate = form.purchaseDate,
            purchasePrice = Money.parse(form.purchasePrice),
            photoPath = photoPath,
            notes = form.notes.trim(),
            createdAt = existing?.createdAt ?: System.currentTimeMillis(),
        )
        val deviceId = if (existing == null) {
            deviceDao.insert(entity)
        } else {
            deviceDao.update(entity)
            existing.id
        }
        val hasWarranty = form.warrantyStart != null || form.warrantyEnd != null
        if (hasWarranty) {
            val old = warrantyDao.getByDevice(deviceId)
            warrantyDao.upsert(
                WarrantyEntity(
                    deviceId = deviceId,
                    startDate = form.warrantyStart,
                    endDate = form.warrantyEnd,
                    notes = old?.notes ?: "",
                    documentPath = old?.documentPath,
                )
            )
        } else {
            warrantyDao.deleteByDevice(deviceId)
        }
        return deviceId
    }

    suspend fun setPhotoPath(deviceId: Long, path: String?) {
        val device = deviceDao.getById(deviceId) ?: return
        deviceDao.update(device.copy(photoPath = path))
    }

    suspend fun updateWarrantyNotes(deviceId: Long, notes: String) {
        val existing = warrantyDao.getByDevice(deviceId)
        warrantyDao.upsert(
            (existing ?: WarrantyEntity(deviceId = deviceId)).copy(notes = notes.trim())
        )
    }

    suspend fun deleteDevice(deviceId: Long) {
        val device = deviceDao.getById(deviceId)
        val attachments = attachmentDao.getByDevice(deviceId)
        fileStorage.delete(device?.photoPath)
        attachments.forEach { fileStorage.delete(it.filePath) }
        deviceDao.deleteById(deviceId)
    }

    suspend fun addAttachment(
        deviceId: Long,
        uri: Uri,
        type: AttachmentType,
        serviceRecordId: Long? = null,
    ): Boolean {
        val stored = fileStorage.import(uri, type.name.lowercase()) ?: return false
        attachmentDao.insert(
            AttachmentEntity(
                deviceId = deviceId,
                serviceRecordId = serviceRecordId,
                type = type.name,
                displayName = stored.displayName,
                filePath = stored.path,
                mimeType = stored.mimeType,
                sizeBytes = stored.sizeBytes,
            )
        )
        return true
    }

    suspend fun deleteAttachment(id: Long) {
        val attachment = attachmentDao.getById(id) ?: return
        fileStorage.delete(attachment.filePath)
        attachmentDao.deleteById(id)
    }

    suspend fun getDeviceName(deviceId: Long): String =
        deviceDao.getById(deviceId)?.name ?: "Cihaz"

    suspend fun getAllDevicesWithWarranty(): List<DeviceWithWarranty> =
        deviceDao.getAll().map { device ->
            DeviceWithWarranty(device, warrantyDao.getByDevice(device.id))
        }
}
