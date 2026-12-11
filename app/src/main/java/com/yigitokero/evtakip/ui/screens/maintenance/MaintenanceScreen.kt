package com.yigitokero.evtakip.ui.screens.maintenance

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yigitokero.evtakip.data.local.entity.MaintenanceWithDevice
import com.yigitokero.evtakip.domain.MaintenanceSchedule
import com.yigitokero.evtakip.domain.model.DeviceCategory
import com.yigitokero.evtakip.domain.model.MaintenanceUrgency
import com.yigitokero.evtakip.ui.components.Badge
import com.yigitokero.evtakip.ui.components.DatePickerModal
import com.yigitokero.evtakip.ui.components.EmptyState
import com.yigitokero.evtakip.util.DateFormats
import java.time.LocalDate

private enum class MaintenanceFilter(val label: String) {
    ALL("Tümü"),
    OVERDUE("Geciken"),
    UPCOMING("Yaklaşan"),
    COMPLETED("Tamamlanan"),
}

@Composable
fun MaintenanceScreen(
    onAddMaintenance: () -> Unit,
    onEditMaintenance: (Long) -> Unit,
    viewModel: MaintenanceViewModel = viewModel(factory = MaintenanceViewModel.factory()),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        viewModel.messages.collect { snackbar.showSnackbar(it) }
    }

    var filter by remember { mutableStateOf(MaintenanceFilter.ALL) }
    var openMenuId by remember { mutableStateOf<Long?>(null) }
    var postponeId by remember { mutableStateOf<Long?>(null) }
    var deleteId by remember { mutableStateOf<Long?>(null) }

    val overdue = state.open.filter {
        MaintenanceSchedule.urgency(it.maintenance.dueDate, state.today, false) == MaintenanceUrgency.OVERDUE
    }
    val upcoming = state.open.filter {
        MaintenanceSchedule.urgency(it.maintenance.dueDate, state.today, false) != MaintenanceUrgency.OVERDUE
    }
    val items = when (filter) {
        MaintenanceFilter.ALL -> state.open + state.completed
        MaintenanceFilter.OVERDUE -> overdue
        MaintenanceFilter.UPCOMING -> upcoming
        MaintenanceFilter.COMPLETED -> state.completed
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddMaintenance,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Bakım ekle")
            }
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp)) {
                Text("Bakım", style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "${state.open.size} açık bakım · ${state.completed.size} tamamlanan",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(top = 12.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MaintenanceFilter.entries.forEach { option ->
                        FilterChip(
                            selected = filter == option,
                            onClick = { filter = option },
                            label = {
                                val count = when (option) {
                                    MaintenanceFilter.ALL -> state.open.size + state.completed.size
                                    MaintenanceFilter.OVERDUE -> overdue.size
                                    MaintenanceFilter.UPCOMING -> upcoming.size
                                    MaintenanceFilter.COMPLETED -> state.completed.size
                                }
                                Text("${option.label} ($count)")
                            },
                        )
                    }
                }
            }

            if (items.isEmpty() && !state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    if (state.open.isEmpty() && state.completed.isEmpty()) {
                        EmptyState(
                            title = "Bakım planı boş",
                            message = "Cihazlarınız için bakım ekleyerek hatırlatma alabilirsiniz.",
                            actionLabel = "Bakım ekle",
                            onAction = onAddMaintenance,
                            modifier = Modifier.padding(top = 24.dp),
                        )
                    } else {
                        EmptyState(
                            title = "Bu filtrede kayıt yok",
                            message = "Başka bir filtre seçmeyi deneyin.",
                            modifier = Modifier.padding(top = 24.dp),
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 96.dp),
                ) {
                    items(items, key = { it.maintenance.id }) { item ->
                        MaintenanceFullRow(
                            item = item,
                            today = state.today,
                            menuOpen = openMenuId == item.maintenance.id,
                            onMenuOpenChange = { open ->
                                openMenuId = if (open) item.maintenance.id else null
                            },
                            onClick = { onEditMaintenance(item.maintenance.id) },
                            onComplete = {
                                openMenuId = null
                                viewModel.complete(item.maintenance.id)
                            },
                            onPostpone = {
                                openMenuId = null
                                postponeId = item.maintenance.id
                            },
                            onEdit = {
                                openMenuId = null
                                onEditMaintenance(item.maintenance.id)
                            },
                            onDelete = {
                                openMenuId = null
                                deleteId = item.maintenance.id
                            },
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }
    }

    postponeId?.let { id ->
        val current = state.open.firstOrNull { it.maintenance.id == id }?.maintenance
        DatePickerModal(
            initialDate = current?.dueDate ?: LocalDate.now(),
            onDismiss = { postponeId = null },
            onConfirm = { date ->
                postponeId = null
                viewModel.postpone(id, date)
            },
        )
    }

    deleteId?.let { id ->
        AlertDialog(
            onDismissRequest = { deleteId = null },
            title = { Text("Bakım silinsin mi?") },
            text = { Text("Bu bakım kaydı kalıcı olarak silinecek.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        deleteId = null
                        viewModel.delete(id)
                    }
                ) { Text("Sil", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteId = null }) { Text("Vazgeç") }
            },
        )
    }
}

@Composable
private fun MaintenanceFullRow(
    item: MaintenanceWithDevice,
    today: LocalDate,
    menuOpen: Boolean,
    onMenuOpenChange: (Boolean) -> Unit,
    onClick: () -> Unit,
    onComplete: () -> Unit,
    onPostpone: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val maintenance = item.maintenance
    val urgency = MaintenanceSchedule.urgency(maintenance.dueDate, today, maintenance.isCompleted)
    val days = MaintenanceSchedule.daysUntil(maintenance.dueDate, today)
    val category = DeviceCategory.fromKey(item.deviceCategory)
    val statusText = when (urgency) {
        MaintenanceUrgency.OVERDUE -> DateFormats.remainingDays(days)
        MaintenanceUrgency.DUE_SOON -> DateFormats.remainingDays(days)
        MaintenanceUrgency.UPCOMING -> DateFormats.remainingDays(days)
        MaintenanceUrgency.COMPLETED -> "Tamamlandı"
    }
    val statusColor = when (urgency) {
        MaintenanceUrgency.OVERDUE -> MaterialTheme.colorScheme.error
        MaintenanceUrgency.DUE_SOON -> MaterialTheme.colorScheme.tertiary
        MaintenanceUrgency.COMPLETED -> MaterialTheme.colorScheme.primary
        MaintenanceUrgency.UPCOMING -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = category.icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = maintenance.title,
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(top = 3.dp),
            ) {
                Text(
                    text = if (maintenance.isCompleted) {
                        DateFormats.short(maintenance.completedDate)
                    } else {
                        DateFormats.short(maintenance.dueDate)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text("·", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor,
                )
                if (maintenance.requiresProfessional) {
                    Spacer(Modifier.width(2.dp))
                    Badge("Servis", MaterialTheme.colorScheme.tertiary)
                }
            }
        }
        Box {
            IconButton(onClick = { onMenuOpenChange(true) }) {
                Icon(
                    Icons.Outlined.MoreVert,
                    contentDescription = "İşlemler",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { onMenuOpenChange(false) }) {
                if (!maintenance.isCompleted) {
                    DropdownMenuItem(
                        text = { Text("Tamamlandı işaretle") },
                        leadingIcon = { Icon(Icons.Outlined.Check, contentDescription = null) },
                        onClick = onComplete,
                    )
                    DropdownMenuItem(
                        text = { Text("Ertele") },
                        leadingIcon = { Icon(Icons.Outlined.Schedule, contentDescription = null) },
                        onClick = onPostpone,
                    )
                }
                DropdownMenuItem(
                    text = { Text("Düzenle") },
                    leadingIcon = { Icon(Icons.Outlined.Edit, contentDescription = null) },
                    onClick = onEdit,
                )
                DropdownMenuItem(
                    text = { Text("Sil", color = MaterialTheme.colorScheme.error) },
                    leadingIcon = {
                        Icon(
                            Icons.Outlined.Delete,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                        )
                    },
                    onClick = onDelete,
                )
            }
        }
    }
}
