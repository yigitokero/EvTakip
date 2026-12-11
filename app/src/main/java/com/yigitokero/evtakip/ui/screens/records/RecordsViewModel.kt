package com.yigitokero.evtakip.ui.screens.records

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yigitokero.evtakip.AppContainer
import com.yigitokero.evtakip.domain.model.ServiceType
import com.yigitokero.evtakip.ui.appViewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

data class RecordTimelineItem(
    val id: Long,
    val date: LocalDate,
    val title: String,
    val subtitle: String,
    val cost: Double?,
    val isMaintenance: Boolean,
)

data class RecordsUiState(
    val isLoading: Boolean = true,
    val serviceCount: Int = 0,
    val maintenanceCount: Int = 0,
    val items: List<RecordTimelineItem> = emptyList(),
)

class RecordsViewModel(container: AppContainer) : ViewModel() {

    val state: StateFlow<RecordsUiState> = combine(
        container.recordRepository.observeAll(),
        container.maintenanceRepository.observeAll(),
    ) { records, maintenances ->
        val completed = maintenances.filter {
            it.maintenance.isCompleted && it.maintenance.completedDate != null
        }
        val serviceItems = records.map { item ->
            RecordTimelineItem(
                id = item.record.id,
                date = item.record.date,
                title = ServiceType.fromKey(item.record.type).label,
                subtitle = listOfNotNull(
                    item.deviceName,
                    item.record.description.takeIf { it.isNotBlank() },
                ).joinToString(" · "),
                cost = item.record.cost,
                isMaintenance = false,
            )
        }
        val maintenanceItems = completed.map { item ->
            RecordTimelineItem(
                id = item.maintenance.id,
                date = item.maintenance.completedDate ?: LocalDate.now(),
                title = item.maintenance.title,
                subtitle = "${item.deviceName} · Bakım tamamlandı",
                cost = null,
                isMaintenance = true,
            )
        }
        RecordsUiState(
            isLoading = false,
            serviceCount = serviceItems.size,
            maintenanceCount = maintenanceItems.size,
            items = (serviceItems + maintenanceItems).sortedByDescending { it.date },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecordsUiState())

    companion object {
        fun factory(): ViewModelProvider.Factory = appViewModelFactory { container ->
            RecordsViewModel(container)
        }
    }
}
