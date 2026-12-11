package com.yigitokero.evtakip.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yigitokero.evtakip.AppContainer
import com.yigitokero.evtakip.data.local.entity.DeviceWithWarranty
import com.yigitokero.evtakip.data.local.entity.MaintenanceWithDevice
import com.yigitokero.evtakip.domain.MaintenanceSchedule
import com.yigitokero.evtakip.domain.model.MaintenanceUrgency
import com.yigitokero.evtakip.ui.appViewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

data class RecentAction(
    val date: LocalDate,
    val title: String,
    val subtitle: String,
    val isMaintenance: Boolean,
)

data class DashboardData(
    val isLoading: Boolean = true,
    val today: LocalDate = LocalDate.now(),
    val devices: List<DeviceWithWarranty> = emptyList(),
    val openMaintenances: List<MaintenanceWithDevice> = emptyList(),
    val completedThisMonth: Int = 0,
    val recentActions: List<RecentAction> = emptyList(),
) {
    val overdueCount: Int
        get() = openMaintenances.count {
            MaintenanceSchedule.urgency(it.maintenance.dueDate, today, false) == MaintenanceUrgency.OVERDUE
        }

    val upcomingCount: Int
        get() = openMaintenances.count {
            val urgency = MaintenanceSchedule.urgency(it.maintenance.dueDate, today, false)
            urgency == MaintenanceUrgency.UPCOMING || urgency == MaintenanceUrgency.DUE_SOON
        }
}

class DashboardViewModel(container: AppContainer) : ViewModel() {

    val state: StateFlow<DashboardData> = combine(
        container.deviceRepository.observeDevices(),
        container.maintenanceRepository.observeAll(),
        container.recordRepository.observeAll(),
    ) { devices, maintenances, records ->
        val today = LocalDate.now()
        val open = maintenances.filter { !it.maintenance.isCompleted }
        val completed = maintenances.filter {
            it.maintenance.isCompleted && it.maintenance.completedDate != null
        }
        val completedThisMonth = completed.count {
            val date = it.maintenance.completedDate
            date != null && date.year == today.year && date.monthValue == today.monthValue
        }
        val recentFromMaintenance = completed.mapNotNull { item ->
            val date = item.maintenance.completedDate ?: return@mapNotNull null
            RecentAction(
                date = date,
                title = item.maintenance.title,
                subtitle = item.deviceName,
                isMaintenance = true,
            )
        }
        val recentFromRecords = records.map { item ->
            RecentAction(
                date = item.record.date,
                title = com.yigitokero.evtakip.domain.model.ServiceType.fromKey(item.record.type).label,
                subtitle = item.deviceName,
                isMaintenance = false,
            )
        }
        val recent = (recentFromMaintenance + recentFromRecords)
            .sortedByDescending { it.date }
            .take(3)

        DashboardData(
            isLoading = false,
            today = today,
            devices = devices,
            openMaintenances = open.sortedBy { it.maintenance.dueDate },
            completedThisMonth = completedThisMonth,
            recentActions = recent,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardData(),
    )

    companion object {
        fun factory(): ViewModelProvider.Factory = appViewModelFactory { container ->
            DashboardViewModel(container)
        }
    }
}
