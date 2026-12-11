package com.yigitokero.evtakip.ui.screens.maintenance

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yigitokero.evtakip.AppContainer
import com.yigitokero.evtakip.data.local.entity.DeviceEntity
import com.yigitokero.evtakip.data.local.entity.MaintenanceEntity
import com.yigitokero.evtakip.domain.TemplateDefinition
import com.yigitokero.evtakip.ui.appViewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class MaintenanceEditViewModel(
    private val container: AppContainer,
    private val maintenanceId: Long,
    preselectedDeviceId: Long,
) : ViewModel() {

    val isNew: Boolean = maintenanceId == 0L

    val devices: StateFlow<List<DeviceEntity>> = container.deviceRepository.observeDevices()
        .map { list -> list.map { it.device } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val templates: StateFlow<List<TemplateDefinition>> = container.templateRepository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    var deviceId by mutableStateOf(preselectedDeviceId)
        private set
    var title by mutableStateOf("")
        private set
    var description by mutableStateOf("")
        private set
    var dueDate by mutableStateOf<LocalDate?>(LocalDate.now().plusDays(7))
        private set
    var recurrenceMonths by mutableStateOf(12)
        private set
    var requiresProfessional by mutableStateOf(false)
        private set
    var dateLocked by mutableStateOf(false)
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

    private var existing: MaintenanceEntity? = null

    init {
        if (!isNew) {
            viewModelScope.launch {
                runCatching { container.maintenanceRepository.getById(maintenanceId) }
                    .onSuccess { item ->
                        if (item != null) {
                            existing = item
                            deviceId = item.deviceId
                            title = item.title
                            description = item.description
                            dueDate = item.dueDate
                            recurrenceMonths = item.recurrenceMonths
                            requiresProfessional = item.requiresProfessional
                            dateLocked = item.dateLocked
                        } else {
                            errorMessage = "Bakım kaydı bulunamadı."
                        }
                    }
                    .onFailure { errorMessage = "Bakım kaydı yüklenemedi." }
                isLoading = false
            }
        }
    }

    fun selectDevice(id: Long) {
        deviceId = id
        errorMessage = null
    }

    fun updateTitle(value: String) {
        title = value
        errorMessage = null
    }

    fun updateDescription(value: String) {
        description = value
    }

    fun updateDueDate(date: LocalDate) {
        dueDate = date
        errorMessage = null
    }

    fun updateRecurrence(months: Int) {
        recurrenceMonths = months
    }

    fun updateProfessional(value: Boolean) {
        requiresProfessional = value
    }

    fun updateDateLocked(value: Boolean) {
        dateLocked = value
    }

    fun applyTemplate(template: TemplateDefinition, today: LocalDate) {
        title = template.title
        description = template.description
        recurrenceMonths = template.recurrenceMonths
        requiresProfessional = template.requiresProfessional
        dueDate = com.yigitokero.evtakip.domain.MaintenanceSchedule.nextSeasonalDate(
            today,
            template.recommendedMonths,
        ) ?: today.plusDays(7)
    }

    fun save() {
        val date = dueDate
        when {
            deviceId == 0L -> {
                errorMessage = "Bir cihaz seçin."
                return
            }
            title.isBlank() -> {
                errorMessage = "Bakım adı zorunludur."
                return
            }
            date == null -> {
                errorMessage = "Bakım tarihi seçin."
                return
            }
        }
        viewModelScope.launch {
            isSaving = true
            runCatching {
                val base = existing
                container.maintenanceRepository.save(
                    MaintenanceEntity(
                        id = base?.id ?: 0,
                        deviceId = deviceId,
                        title = title.trim(),
                        description = description.trim(),
                        dueDate = date,
                        recurrenceMonths = recurrenceMonths,
                        isCompleted = base?.isCompleted ?: false,
                        completedDate = base?.completedDate,
                        dateLocked = dateLocked,
                        requiresProfessional = requiresProfessional,
                        templateKey = base?.templateKey,
                        createdAt = base?.createdAt ?: System.currentTimeMillis(),
                    )
                )
            }.onSuccess { saveCompleted = true }
                .onFailure { errorMessage = "Bakım kaydedilemedi." }
            isSaving = false
        }
    }

    fun delete() {
        if (isNew) return
        viewModelScope.launch {
            container.maintenanceRepository.delete(maintenanceId)
            deleted = true
        }
    }

    companion object {
        fun factory(maintenanceId: Long, deviceId: Long): ViewModelProvider.Factory =
            appViewModelFactory { container ->
                MaintenanceEditViewModel(container, maintenanceId, deviceId)
            }
    }
}
