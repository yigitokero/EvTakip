package com.yigitokero.evtakip.ui.screens.devices

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DevicesOther
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yigitokero.evtakip.domain.MaintenanceSchedule
import com.yigitokero.evtakip.domain.WarrantyCalculator
import com.yigitokero.evtakip.domain.model.DeviceCategory
import com.yigitokero.evtakip.domain.model.WarrantyStatus
import com.yigitokero.evtakip.ui.components.Badge
import com.yigitokero.evtakip.ui.components.EmptyState
import com.yigitokero.evtakip.util.DateFormats
import java.time.LocalDate

@Composable
fun DevicesScreen(
    onDeviceClick: (Long) -> Unit,
    onAddDevice: () -> Unit,
    viewModel: DevicesViewModel = viewModel(factory = DevicesViewModel.factory()),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 96.dp),
        ) {
            item {
                Row(verticalAlignment = Alignment.Bottom) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Cihazlar", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            text = if (state.totalCount == 0) "Henüz cihaz eklenmedi"
                            else "${state.totalCount} cihaz kayıtlı",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                OutlinedTextField(
                    value = state.query,
                    onValueChange = viewModel::onQueryChange,
                    placeholder = { Text("Cihaz ara") },
                    leadingIcon = {
                        Icon(Icons.Outlined.Search, contentDescription = null, modifier = Modifier.size(20.dp))
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 10.dp),
                )
            }

            if (state.items.isEmpty() && !state.isLoading) {
                item {
                    if (state.totalCount == 0) {
                        EmptyState(
                            title = "Cihaz listeniz boş",
                            message = "Evinizdeki cihazları ekleyerek garanti ve bakım takibine başlayın.",
                            actionLabel = "Cihaz ekle",
                            onAction = onAddDevice,
                            modifier = Modifier.padding(top = 32.dp),
                        )
                    } else {
                        EmptyState(
                            title = "Sonuç bulunamadı",
                            message = "Arama terimini değiştirmeyi deneyin.",
                            modifier = Modifier.padding(top = 32.dp),
                        )
                    }
                }
            } else {
                items(state.items, key = { it.device.device.id }) { item ->
                    DeviceRow(item, onDeviceClick)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }

        FloatingActionButton(
            onClick = onAddDevice,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ) {
            Icon(Icons.Outlined.Add, contentDescription = "Cihaz ekle")
        }
    }
}

@Composable
private fun DeviceRow(item: DeviceListItem, onDeviceClick: (Long) -> Unit) {
    val device = item.device.device
    val today = LocalDate.now()
    val category = DeviceCategory.fromKey(device.category)
    val displayCategory = if (device.category == DeviceCategory.DIGER.name && device.customCategory.isNotBlank()) {
        device.customCategory
    } else {
        category.label
    }
    val status = WarrantyCalculator.status(item.device.warranty?.endDate, today)
    val subtitle = listOfNotNull(
        displayCategory.takeIf { it.isNotBlank() },
        device.brand.takeIf { it.isNotBlank() },
        device.model.takeIf { it.isNotBlank() },
    ).joinToString(" · ")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onDeviceClick(device.id) }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = category.icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = device.name,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle.ifBlank { "Cihaz" },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            item.nextMaintenance?.let { maintenance ->
                Text(
                    text = "Sonraki bakım: ${DateFormats.short(maintenance.dueDate)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            when (status) {
                WarrantyStatus.ACTIVE -> Badge("Garantili", MaterialTheme.colorScheme.primary)
                WarrantyStatus.EXPIRING_SOON -> Badge("Yakında bitiyor", MaterialTheme.colorScheme.tertiary)
                WarrantyStatus.EXPIRED -> Badge("Garanti bitti", MaterialTheme.colorScheme.error)
                WarrantyStatus.UNKNOWN -> Badge("Garanti yok", MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
