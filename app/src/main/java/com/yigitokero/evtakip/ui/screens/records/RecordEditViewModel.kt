package com.yigitokero.evtakip.ui.screens.records

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yigitokero.evtakip.AppContainer
import com.yigitokero.evtakip.data.local.entity.AttachmentEntity
import com.yigitokero.evtakip.data.local.entity.DeviceEntity
import com.yigitokero.evtakip.data.local.entity.ServiceRecordEntity
import com.yigitokero.evtakip.domain.model.AttachmentType
import com.yigitokero.evtakip.domain.model.ServiceType
import com.yigitokero.evtakip.ui.appViewModelFactory
import com.yigitokero.evtakip.util.Money
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class RecordEditViewModel(
    private val container: AppContainer,
    private val recordId: Long,
    preselectedDeviceId: Long,
) : ViewModel() {

    val isNew: Boolean = recordId == 0L

    val devices: StateFlow<List<DeviceEntity>> = container.deviceRepository.observeDevices()
        .map { list -> list.map { it.device } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val attachments: StateFlow<List<AttachmentEntity>> =
        if (isNew) kotlinx.coroutines.flow.flowOf<List<AttachmentEntity>>(emptyList()).stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
        ) else container.deviceRepository.observeRecordAttachments(recordId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    var deviceId by mutableStateOf(preselectedDeviceId)
        private set
    var date by mutableStateOf(LocalDate.now())
        private set
    var type by mutableStateOf(ServiceType.ROUTINE_MAINTENANCE)
        private set
    var description by mutableStateOf("")
        private set
    var serviceName by mutableStateOf("")
        private set
    var servicePhone by mutableStateOf("")
        private set
    var cost by mutableStateOf("")
        private set
    var notes by mutableStateOf("")
        private set

    var isLoading by mutableStateOf(!isNew)
        private set
    var isSaving by mutableStateOf(false)
        private set
    var saveCompleted by mutableStateOf(false)
        private set
    var deleted by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    val pendingAttachmentNames = mutableListOf<String>()
    private val pendingAttachments = mutableListOf<Uri>()
    var pendingVersion by mutableStateOf(0)
        private set

    private var existing: ServiceRecordEntity? = null

    init {
        if (!isNew) {
            viewModelScope.launch {
                runCatching { container.recordRepository.getById(recordId) }
                    .onSuccess { record ->
                        if (record != null) {
                            existing = record
                            deviceId = record.deviceId
                            date = record.date
                            type = ServiceType.fromKey(record.type)
                            description = record.description
                            serviceName = record.serviceName
                            servicePhone = record.servicePhone
                            cost = record.cost?.let { formatCost(it) } ?: ""
                            notes = record.notes
                        } else {
                            errorMessage = "Kayıt bulunamadı."
                        }
                    }
                    .onFailure { errorMessage = "Kayıt yüklenemedi." }
                isLoading = false
            }
        }
    }

    fun selectDevice(id: Long) {
        deviceId = id
        errorMessage = null
    }

    fun updateDate(value: LocalDate) {
        date = value
    }

    fun updateType(value: ServiceType) {
        type = value
    }

    fun updateDescription(value: String) {
        description = value
        errorMessage = null
    }

    fun updateServiceName(value: String) {
        serviceName = value
    }

    fun updateServicePhone(value: String) {
        servicePhone = value
    }

    fun updateCost(value: String) {
        cost = value
        errorMessage = null
    }

    fun updateNotes(value: String) {
        notes = value
    }

    fun addPendingAttachment(uri: Uri, name: String) {
        pendingAttachments.add(uri)
        pendingAttachmentNames.add(name)
        pendingVersion++
    }

    fun removePendingAttachment(index: Int) {
        if (index in pendingAttachments.indices) {
            pendingAttachments.removeAt(index)
            pendingAttachmentNames.removeAt(index)
            pendingVersion++
        }
    }

    fun deleteAttachment(id: Long) {
        viewModelScope.launch {
            container.deviceRepository.deleteAttachment(id)
        }
    }

    fun save() {
        if (deviceId == 0L) {
            errorMessage = "Bir cihaz seçin."
            return
        }
        if (description.isBlank()) {
            errorMessage = "Açıklama zorunludur."
            return
        }
        val parsedCost = if (cost.isBlank()) null else Money.parse(cost)
        if (cost.isNotBlank() && parsedCost == null) {
            errorMessage = "Geçerli bir ücret girin."
            return
        }

        viewModelScope.launch {
            isSaving = true
            runCatching {
                val base = existing
                val id = container.recordRepository.save(
                    ServiceRecordEntity(
                        id = base?.id ?: 0,
                        deviceId = deviceId,
                        date = date,
                        type = type.name,
                        description = description.trim(),
                        serviceName = serviceName.trim(),
                        servicePhone = servicePhone.trim(),
                        cost = parsedCost,
                        notes = notes.trim(),
                        createdAt = base?.createdAt ?: System.currentTimeMillis(),
                    )
                )
                pendingAttachments.toList().forEach { uri ->
                    container.deviceRepository.addAttachment(
                        deviceId = deviceId,
                        uri = uri,
                        type = AttachmentType.SERVICE_RECEIPT,
                        serviceRecordId = id,
                    )
                }
                pendingAttachments.clear()
                pendingAttachmentNames.clear()
            }.onSuccess {
                saveCompleted = true
            }.onFailure {
                errorMessage = "Kayıt kaydedilemedi."
            }
            isSaving = false
        }
    }

    fun delete() {
        if (isNew) return
        viewModelScope.launch {
            container.deviceRepository.let { repo ->
                attachments.value.forEach { repo.deleteAttachment(it.id) }
            }
            container.recordRepository.delete(recordId)
            deleted = true
        }
    }

    private fun formatCost(value: Double): String =
        if (value % 1.0 == 0.0) value.toLong().toString() else value.toString().replace('.', ',')

    companion object {
        fun factory(recordId: Long, deviceId: Long): ViewModelProvider.Factory =
            appViewModelFactory { container ->
                RecordEditViewModel(container, recordId, deviceId)
            }
    }
}
