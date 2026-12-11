package com.yigitokero.evtakip.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Handyman
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yigitokero.evtakip.domain.MaintenanceSchedule
import com.yigitokero.evtakip.domain.WarrantyCalculator
import com.yigitokero.evtakip.domain.model.DeviceCategory
import com.yigitokero.evtakip.domain.model.MaintenanceUrgency
import com.yigitokero.evtakip.domain.model.WarrantyStatus
import com.yigitokero.evtakip.ui.components.Badge
import com.yigitokero.evtakip.ui.components.SectionHeader
import com.yigitokero.evtakip.util.DateFormats
import java.time.LocalTime

@Composable
fun DashboardScreen(
    onSettings: () -> Unit,
    onDevices: () -> Unit,
    onMaintenance: () -> Unit,
    onAddDevice: () -> Unit,
    onRecords: () -> Unit,
    viewModel: DashboardViewModel = viewModel(factory = DashboardViewModel.factory()),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val greeting = remember {
        when (LocalTime.now().hour) {
            in 5..11 -> "Günaydın"
            in 12..17 -> "İyi günler"
            else -> "İyi akşamlar"
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 12.dp,
            bottom = 28.dp,
        ),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("EvTakip", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = DateFormats.longWithDay(state.today),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
                IconButton(onClick = onSettings) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = "Ayarlar",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(
                text = "$greeting. Evinizin bakım ve garanti durumu aşağıda.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp, bottom = 18.dp),
            )
        }

        if (!state.isLoading && state.devices.isEmpty()) {
            item {
                FirstDeviceCard(
                    onAddDevice = onAddDevice,
                    onMaintenance = onMaintenance,
                )
            }
            return@LazyColumn
        }

        item {
            SummaryBlock(state)
        }

        item {
            SectionHeader(
                title = "Yaklaşan işlemler",
                actionLabel = if (state.openMaintenances.isNotEmpty()) "Tümü" else null,
                onAction = onMaintenance,
                modifier = Modifier.padding(top = 24.dp),
            )
        }
        if (state.openMaintenances.isEmpty()) {
            item { MutedLine("Planlanmış bakım bulunmuyor.") }
        } else {
            items(state.openMaintenances.take(4).size) { index ->
                val item = state.openMaintenances[index]
                MaintenanceRow(item, state.today) { onMaintenance() }
                if (index != state.openMaintenances.take(4).lastIndex) {
                    RowDivider()
                }
            }
        }

        item {
            SectionHeader(
                title = "Garanti durumu",
                modifier = Modifier.padding(top = 24.dp),
            )
        }
        item {
            WarrantySummary(state)
        }

        item {
            SectionHeader(
                title = "Son işlemler",
                actionLabel = if (state.recentActions.isNotEmpty()) "Kayıtlar" else null,
                onAction = onRecords,
                modifier = Modifier.padding(top = 24.dp),
            )
        }
        if (state.recentActions.isEmpty()) {
            item { MutedLine("Henüz tamamlanmış bakım veya servis kaydı yok.") }
        } else {
            items(state.recentActions.size) { index ->
                val action = state.recentActions[index]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onRecords() }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = if (action.isMaintenance) Icons.Outlined.CheckCircle else Icons.Outlined.ReceiptLong,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = action.title,
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = action.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = DateFormats.short(action.date),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (index != state.recentActions.lastIndex) RowDivider()
            }
        }
    }
}

@Composable
private fun SummaryBlock(state: DashboardData) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
            Row {
                SummaryMetric(
                    value = state.upcomingCount.toString(),
                    label = "Yaklaşan bakım",
                    modifier = Modifier.weight(1f),
                )
                SummaryMetric(
                    value = state.overdueCount.toString(),
                    label = "Geciken bakım",
                    valueColor = if (state.overdueCount > 0) MaterialTheme.colorScheme.error else null,
                    modifier = Modifier.weight(1f),
                )
            }
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                modifier = Modifier.padding(vertical = 10.dp),
            )
            Row {
                SummaryMetric(
                    value = state.completedThisMonth.toString(),
                    label = "Bu ay tamamlanan",
                    modifier = Modifier.weight(1f),
                )
                SummaryMetric(
                    value = state.devices.size.toString(),
                    label = "Kayıtlı cihaz",
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun SummaryMetric(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    valueColor: Color? = null,
) {
    Column(modifier = modifier) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Medium,
            color = valueColor ?: MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun MaintenanceRow(
    item: com.yigitokero.evtakip.data.local.entity.MaintenanceWithDevice,
    today: java.time.LocalDate,
    onClick: () -> Unit,
) {
    val urgency = MaintenanceSchedule.urgency(item.maintenance.dueDate, today, false)
    val days = MaintenanceSchedule.daysUntil(item.maintenance.dueDate, today)
    val category = DeviceCategory.fromKey(item.deviceCategory)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = category.icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(19.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.maintenance.title,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = item.deviceName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = DateFormats.short(item.maintenance.dueDate),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            val color = when (urgency) {
                MaintenanceUrgency.OVERDUE -> MaterialTheme.colorScheme.error
                MaintenanceUrgency.DUE_SOON -> MaterialTheme.colorScheme.tertiary
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
            Text(
                text = DateFormats.remainingDays(days),
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun WarrantySummary(state: DashboardData) {
    val active = state.devices.count {
        WarrantyCalculator.status(it.warranty?.endDate, state.today) == WarrantyStatus.ACTIVE
    }
    val expiring = state.devices.count {
        WarrantyCalculator.status(it.warranty?.endDate, state.today) == WarrantyStatus.EXPIRING_SOON
    }
    val expired = state.devices.count {
        WarrantyCalculator.status(it.warranty?.endDate, state.today) == WarrantyStatus.EXPIRED
    }
    Column {
        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
            SummaryMetric(active.toString(), "Garantili", Modifier.weight(1f))
            SummaryMetric(
                expiring.toString(),
                "Yakında bitiyor",
                Modifier.weight(1f),
                if (expiring > 0) MaterialTheme.colorScheme.tertiary else null,
            )
            SummaryMetric(expired.toString(), "Süresi dolmuş", Modifier.weight(1f))
        }
        val expiringDevices = state.devices.filter {
            WarrantyCalculator.status(it.warranty?.endDate, state.today) == WarrantyStatus.EXPIRING_SOON
        }
        expiringDevices.take(2).forEach { item ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.VerifiedUser,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = item.device.name,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = DateFormats.warrantyRemaining(item.warranty?.endDate, state.today),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary,
                )
            }
        }
    }
}

@Composable
private fun FirstDeviceCard(onAddDevice: () -> Unit, onMaintenance: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            Icon(
                imageVector = Icons.Outlined.Handyman,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text("Evinizdeki cihazları ekleyerek bakım takibine başlayın.", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Garanti tarihlerini ve bakım zamanlarını tek yerden takip edebilirsiniz.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp),
            )
            Row(modifier = Modifier.padding(top = 12.dp)) {
                TextButton(onClick = onAddDevice) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text("Cihaz ekle", modifier = Modifier.padding(start = 6.dp))
                }
                TextButton(onClick = onMaintenance) { Text("Bakım takvimi") }
            }
        }
    }
}

@Composable
private fun MutedLine(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(vertical = 10.dp),
    )
}

@Composable
private fun RowDivider() {
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}
