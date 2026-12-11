package com.yigitokero.evtakip.ui.screens.devices

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yigitokero.evtakip.AppContainer
import com.yigitokero.evtakip.data.local.entity.AttachmentEntity
import com.yigitokero.evtakip.data.local.entity.DeviceWithWarranty
import com.yigitokero.evtakip.data.local.entity.MaintenanceEntity
import com.yigitokero.evtakip.data.local.entity.MaintenanceWithDevice
import com.yigitokero.evtakip.data.local.entity.ReminderEntity
import com.yigitokero.evtakip.data.local.entity.ServiceRecordWithDevice
import com.yigitokero.evtakip.domain.TemplateDefinition
import com.yigitokero.evtakip.domain.model.AttachmentType
import com.yigitokero.evtakip.notifications.NotificationScheduler
import com.yigitokero.evtakip.ui.appViewModelFactory
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class DeviceDetailViewModel(
    private val container: AppContainer,
    private val deviceId: Long,
) : ViewModel() {

    val device: StateFlow<DeviceWithWarranty?> = container.deviceRepository.observeDevice(deviceId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val maintenances: StateFlow<List<MaintenanceWithDevice>> =
        container.maintenanceRepository.observeByDevice(deviceId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val records: StateFlow<List<ServiceRecordWithDevice>> =
        container.recordRepository.observeByDevice(deviceId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val attachments: StateFlow<List<AttachmentEntity>> =
        container.deviceRepository.observeAttachments(deviceId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val reminders: StateFlow<List<ReminderEntity>> = container.reminderRepository.observeAll()
        .combine(container.deviceRepository.observeDevice(deviceId)) { list, _ ->
            list.filter { it.deviceId == deviceId && !it.isDone }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val templates: StateFlow<List<TemplateDefinition>> = combine(
        container.deviceRepository.observeDevice(deviceId),
        container.templateRepository.observeAll(),
    ) { item, allTemplates ->
        val category = item?.device?.category ?: return@combine emptyList()
        allTemplates.filter { it.deviceCategory == category }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    var deleted by mutableStateOf(false)
        private set

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages

    fun completeMaintenance(id: Long) {
        viewModelScope.launch {
            val outcome = container.maintenanceRepository.complete(id, LocalDate.now())
            if (outcome == null) {
                _messages.emit("Bu bakım zaten tamamlanmış.")
            } else if (outcome.nextDueDate != null) {
                _messages.emit(
                    "Bakım tamamlandı. Sonraki bakım: ${com.yigitokero.evtakip.util.DateFormats.long(outcome.nextDueDate)}"
                )
            } else if (outcome.dateWasLocked) {
                _messages.emit("Bakım tamamlandı. Tarih sabit olduğu için yeni bakım oluşturulmadı.")
            } else {
                _messages.emit("Bakım tamamlandı.")
            }
        }
    }

    fun deleteMaintenance(id: Long) {
        viewModelScope.launch {
            container.maintenanceRepository.delete(id)
            _messages.emit("Bakım silindi.")
        }
    }

    fun addTemplate(template: TemplateDefinition) {
        viewModelScope.launch {
            val device = container.deviceRepository.getDevice(deviceId)
            if (device == null) {
                _messages.emit("Cihaz bulunamadı.")
                return@launch
            }
            container.maintenanceRepository.createFromTemplate(device, template, LocalDate.now())
            _messages.emit("Bakım plana eklendi.")
        }
    }

    fun addAttachment(uri: Uri, type: AttachmentType) {
        viewModelScope.launch {
            val ok = container.deviceRepository.addAttachment(deviceId, uri, type)
            _messages.emit(if (ok) "Belge eklendi." else "Belge eklenemedi.")
        }
    }

    fun deleteAttachment(id: Long) {
        viewModelScope.launch {
            container.deviceRepository.deleteAttachment(id)
            _messages.emit("Belge silindi.")
        }
    }

    fun updateWarrantyNotes(notes: String) {
        viewModelScope.launch {
            container.deviceRepository.updateWarrantyNotes(deviceId, notes)
            _messages.emit("Garanti notu kaydedildi.")
        }
    }

    fun addReminder(title: String, message: String, date: LocalDate) {
        viewModelScope.launch {
            val id = container.reminderRepository.save(
                ReminderEntity(
                    deviceId = deviceId,
                    title = title.trim(),
                    message = message.trim(),
                    triggerDate = date,
                )
            )
            NotificationScheduler.scheduleCustomReminder(container.appContext, id, date)
            _messages.emit("Hatırlatma eklendi.")
        }
    }

    fun deleteReminder(id: Long) {
        viewModelScope.launch {
            container.reminderRepository.delete(id)
            NotificationScheduler.cancelCustomReminder(container.appContext, id)
            _messages.emit("Hatırlatma silindi.")
        }
    }

    fun deleteServiceRecord(id: Long) {
        viewModelScope.launch {
            container.recordRepository.delete(id)
            _messages.emit("Kayıt silindi.")
        }
    }

    fun deleteDevice() {
        viewModelScope.launch {
            container.deviceRepository.deleteDevice(deviceId)
            deleted = true
        }
    }

    companion object {
        fun factory(deviceId: Long): ViewModelProvider.Factory = appViewModelFactory { container ->
            DeviceDetailViewModel(container, deviceId)
        }
    }
}
