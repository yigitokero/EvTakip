package com.yigitokero.evtakip.data.repository

import com.yigitokero.evtakip.data.local.dao.MaintenanceDao
import com.yigitokero.evtakip.data.local.entity.DeviceEntity
import com.yigitokero.evtakip.data.local.entity.MaintenanceEntity
import com.yigitokero.evtakip.data.local.entity.MaintenanceWithDevice
import com.yigitokero.evtakip.domain.MaintenanceSchedule
import com.yigitokero.evtakip.domain.TemplateDefinition
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

data class CompletionOutcome(
    val nextDueDate: LocalDate?,
    val dateWasLocked: Boolean,
)

class MaintenanceRepository(
    private val maintenanceDao: MaintenanceDao,
) {
    fun observeAll(): Flow<List<MaintenanceWithDevice>> = maintenanceDao.observeAllWithDevice()

    fun observeOpen(): Flow<List<MaintenanceWithDevice>> = maintenanceDao.observeOpenWithDevice()

    fun observeByDevice(deviceId: Long): Flow<List<MaintenanceWithDevice>> =
        maintenanceDao.observeByDevice(deviceId)

    suspend fun getById(id: Long): MaintenanceEntity? = maintenanceDao.getById(id)

    suspend fun getByDevice(deviceId: Long): List<MaintenanceEntity> =
        maintenanceDao.getByDevice(deviceId)

    suspend fun save(maintenance: MaintenanceEntity): Long =
        if (maintenance.id == 0L) {
            maintenanceDao.insert(maintenance)
        } else {
            maintenanceDao.update(maintenance)
            maintenance.id
        }

    suspend fun delete(id: Long) = maintenanceDao.deleteById(id)

    suspend fun complete(id: Long, completedOn: LocalDate): CompletionOutcome? {
        val current = maintenanceDao.getById(id) ?: return null
        if (current.isCompleted) return null
        maintenanceDao.update(
            current.copy(isCompleted = true, completedDate = completedOn)
        )
        val next = MaintenanceSchedule.nextDueDate(
            completedOn = completedOn,
            recurrenceMonths = current.recurrenceMonths,
            dateLocked = current.dateLocked,
        )
        if (next != null) {
            maintenanceDao.insert(
                current.copy(
                    id = 0,
                    dueDate = next,
                    isCompleted = false,
                    completedDate = null,
                    dateLocked = false,
                    createdAt = System.currentTimeMillis(),
                )
            )
        }
        return CompletionOutcome(next, current.dateLocked)
    }

    suspend fun postpone(id: Long, newDate: LocalDate): LocalDate? {
        val current = maintenanceDao.getById(id) ?: return null
        maintenanceDao.update(current.copy(dueDate = newDate))
        return newDate
    }

    suspend fun createFromTemplate(
        device: DeviceEntity,
        template: TemplateDefinition,
        today: LocalDate,
    ): Long {
        val due = MaintenanceSchedule.nextSeasonalDate(today, template.recommendedMonths)
            ?: today.plusDays(7)
        return maintenanceDao.insert(
            MaintenanceEntity(
                deviceId = device.id,
                title = template.title,
                description = template.description,
                dueDate = due,
                recurrenceMonths = template.recurrenceMonths,
                requiresProfessional = template.requiresProfessional,
                templateKey = template.key,
            )
        )
    }

    suspend fun getAll(): List<MaintenanceEntity> = maintenanceDao.getAll()

    suspend fun insertAll(items: List<MaintenanceEntity>) = maintenanceDao.insertAll(items)

    suspend fun deleteAll() = maintenanceDao.deleteAll()
}
