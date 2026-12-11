package com.yigitokero.evtakip.ui.screens.devices

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yigitokero.evtakip.AppContainer
import com.yigitokero.evtakip.data.local.entity.DeviceWithWarranty
import com.yigitokero.evtakip.data.local.entity.MaintenanceEntity
import com.yigitokero.evtakip.domain.model.DeviceCategory
import com.yigitokero.evtakip.ui.appViewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class DeviceListItem(
    val device: DeviceWithWarranty,
    val nextMaintenance: MaintenanceEntity?,
)

data class DevicesUiState(
    val isLoading: Boolean = true,
    val query: String = "",
    val items: List<DeviceListItem> = emptyList(),
    val totalCount: Int = 0,
)

class DevicesViewModel(container: AppContainer) : ViewModel() {

    private val query = MutableStateFlow("")

    val state: StateFlow<DevicesUiState> = combine(
        container.deviceRepository.observeDevices(),
        container.maintenanceRepository.observeOpen(),
        query,
    ) { devices, openMaintenances, search ->
        val nextByDevice = openMaintenances
            .groupBy { it.maintenance.deviceId }
            .mapValues { (_, list) -> list.minByOrNull { it.maintenance.dueDate }?.maintenance }
        val filtered = devices.filter { item ->
            if (search.isBlank()) return@filter true
            val text = search.trim().lowercase()
            val category = DeviceCategory.fromKey(item.device.category)
            listOf(
                item.device.name,
                item.device.brand,
                item.device.model,
                item.device.customCategory,
                category.label,
                category.groupLabel,
            ).any { it.lowercase().contains(text) }
        }
        DevicesUiState(
            isLoading = false,
            query = search,
            items = filtered.map { DeviceListItem(it, nextByDevice[it.device.id]) },
            totalCount = devices.size,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DevicesUiState(),
    )

    fun onQueryChange(value: String) {
        query.value = value
    }

    companion object {
        fun factory(): ViewModelProvider.Factory = appViewModelFactory { container ->
            DevicesViewModel(container)
        }
    }
}
