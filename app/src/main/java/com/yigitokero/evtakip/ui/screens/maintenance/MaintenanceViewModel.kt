package com.yigitokero.evtakip.ui.screens.maintenance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yigitokero.evtakip.AppContainer
import com.yigitokero.evtakip.data.local.entity.MaintenanceWithDevice
import com.yigitokero.evtakip.ui.appViewModelFactory
import com.yigitokero.evtakip.util.DateFormats
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class MaintenanceUiState(
    val isLoading: Boolean = true,
    val today: LocalDate = LocalDate.now(),
    val open: List<MaintenanceWithDevice> = emptyList(),
    val completed: List<MaintenanceWithDevice> = emptyList(),
)

class MaintenanceViewModel(private val container: AppContainer) : ViewModel() {

    val state: StateFlow<MaintenanceUiState> = container.maintenanceRepository.observeAll()
        .map { items ->
            val today = LocalDate.now()
            MaintenanceUiState(
                isLoading = false,
                today = today,
                open = items.filter { !it.maintenance.isCompleted }
                    .sortedBy { it.maintenance.dueDate },
                completed = items.filter { it.maintenance.isCompleted }
                    .sortedByDescending { it.maintenance.completedDate },
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MaintenanceUiState())

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages

    fun complete(id: Long) {
        viewModelScope.launch {
            val outcome = container.maintenanceRepository.complete(id, LocalDate.now())
            if (outcome == null) {
                _messages.emit("Bu bakım zaten tamamlanmış.")
            } else if (outcome.nextDueDate != null) {
                _messages.emit("Bakım tamamlandı. Sonraki bakım: ${DateFormats.long(outcome.nextDueDate)}")
            } else if (outcome.dateWasLocked) {
                _messages.emit("Bakım tamamlandı. Tarih sabit olduğu için yeni bakım oluşturulmadı.")
            } else {
                _messages.emit("Bakım tamamlandı.")
            }
        }
    }

    fun postpone(id: Long, newDate: LocalDate) {
        viewModelScope.launch {
            container.maintenanceRepository.postpone(id, newDate)
            _messages.emit("Bakım tarihi ${DateFormats.long(newDate)} olarak güncellendi.")
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch {
            container.maintenanceRepository.delete(id)
            _messages.emit("Bakım silindi.")
        }
    }

    companion object {
        fun factory(): ViewModelProvider.Factory = appViewModelFactory { container ->
            MaintenanceViewModel(container)
        }
    }
}
