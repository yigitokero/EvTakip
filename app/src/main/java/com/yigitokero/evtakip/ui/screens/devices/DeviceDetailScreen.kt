package com.yigitokero.evtakip.ui.screens.devices

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import com.yigitokero.evtakip.data.local.entity.AttachmentEntity
import com.yigitokero.evtakip.data.local.entity.DeviceWithWarranty
import com.yigitokero.evtakip.data.local.entity.MaintenanceWithDevice
import com.yigitokero.evtakip.data.local.entity.ReminderEntity
import com.yigitokero.evtakip.data.local.entity.ServiceRecordWithDevice
import com.yigitokero.evtakip.domain.MaintenanceSchedule
import com.yigitokero.evtakip.domain.TemplateDefinition
import com.yigitokero.evtakip.domain.WarrantyCalculator
import com.yigitokero.evtakip.domain.model.AttachmentType
import com.yigitokero.evtakip.domain.model.DeviceCategory
import com.yigitokero.evtakip.domain.model.MaintenanceUrgency
import com.yigitokero.evtakip.domain.model.ServiceType
import com.yigitokero.evtakip.domain.model.WarrantyStatus
import com.yigitokero.evtakip.ui.components.Badge
import com.yigitokero.evtakip.ui.components.DateField
import com.yigitokero.evtakip.ui.components.EmptyState
import com.yigitokero.evtakip.ui.components.FileImage
import com.yigitokero.evtakip.ui.components.InfoRow
import com.yigitokero.evtakip.ui.components.SectionHeader
import com.yigitokero.evtakip.util.DateFormats
import com.yigitokero.evtakip.util.Money
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceDetailScreen(
    deviceId: Long,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onAddMaintenance: () -> Unit,
    onEditMaintenance: (Long) -> Unit,
    onAddRecord: () -> Unit,
    onEditRecord: (Long) -> Unit,
    viewModel: DeviceDetailViewModel = viewModel(factory = DeviceDetailViewModel.factory(deviceId)),
) {
    val device by viewModel.device.collectAsStateWithLifecycle()
    val maintenances by viewModel.maintenances.collectAsStateWithLifecycle()
    val records by viewModel.records.collectAsStateWithLifecycle()
    val attachments by viewModel.attachments.collectAsStateWithLifecycle()
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()
    val templates by viewModel.templates.collectAsStateWithLifecycle()

    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        viewModel.messages.collect { snackbar.showSnackbar(it) }
    }
    LaunchedEffect(viewModel.deleted) {
        if (viewModel.deleted) onBack()
    }

    var pendingAttachmentType by remember { mutableStateOf(AttachmentType.INVOICE) }
    val documentPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri -> uri?.let { viewModel.addAttachment(it, pendingAttachmentType) } }

    var showAttachmentTypeDialog by remember { mutableStateOf(false) }
    var showDeleteDeviceDialog by remember { mutableStateOf(false) }
    var deleteLabel by remember { mutableStateOf<String?>(null) }
    var deleteAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var editingWarrantyNotes by remember { mutableStateOf(false) }
    var warrantyNotesDraft by remember { mutableStateOf("") }
    var showReminderDialog by remember { mutableStateOf(false) }

    fun confirmDelete(label: String, action: () -> Unit) {
        deleteLabel = label
        deleteAction = action
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = device?.device?.name ?: "Cihaz",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Outlined.ArrowBack, contentDescription = "Geri")
                    }
                },
                actions = {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Düzenle")
                    }
                    IconButton(onClick = { showDeleteDeviceDialog = true }) {
                        Icon(Icons.Outlined.Delete, contentDescription = "Sil")
                    }
                },
                windowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { padding ->
        val current = device
        if (current == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 28.dp),
        ) {
            item {
                if (current.device.photoPath != null) {
                    FileImage(
                        path = current.device.photoPath,
                        modifier = Modifier.fillMaxWidth().height(190.dp),
                        contentDescription = current.device.name,
                    )
                }
                DeviceHero(current)
            }

            item {
                SectionHeader(title = "Cihaz bilgileri", modifier = Modifier.padding(top = 18.dp))
            }
            item {
                val category = DeviceCategory.fromKey(current.device.category)
                val categoryText = if (current.device.category == DeviceCategory.DIGER.name &&
                    current.device.customCategory.isNotBlank()
                ) current.device.customCategory else category.label
                Column {
                    InfoRow("Kategori", categoryText)
                    if (current.device.brand.isNotBlank()) InfoRow("Marka", current.device.brand)
                    if (current.device.model.isNotBlank()) InfoRow("Model", current.device.model)
                    if (current.device.serialNumber.isNotBlank()) InfoRow("Seri numarası", current.device.serialNumber)
                    if (current.device.purchaseDate != null) {
                        InfoRow("Satın alma", DateFormats.long(current.device.purchaseDate))
                    }
                    if (current.device.purchasePrice != null) {
                        InfoRow("Fiyat", Money.format(current.device.purchasePrice))
                    }
                }
            }

            item {
                SectionHeader(
                    title = "Garanti",
                    actionLabel = "Not düzenle",
                    onAction = {
                        warrantyNotesDraft = current.warranty?.notes.orEmpty()
                        editingWarrantyNotes = true
                    },
                    modifier = Modifier.padding(top = 20.dp),
                )
            }
            item {
                WarrantyBlock(current)
            }

            item {
                SectionHeader(
                    title = "Bakım",
                    actionLabel = "Bakım ekle",
                    onAction = onAddMaintenance,
                    modifier = Modifier.padding(top = 20.dp),
                )
            }
            if (maintenances.isEmpty()) {
                item {
                    Text(
                        text = "Bu cihaz için planlanmış bakım yok.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 6.dp),
                    )
                }
            } else {
                items(maintenances.size) { index ->
                    MaintenanceDetailRow(
                        item = maintenances[index],
                        onComplete = { viewModel.completeMaintenance(maintenances[index].maintenance.id) },
                        onEdit = { onEditMaintenance(maintenances[index].maintenance.id) },
                        onDelete = {
                            confirmDelete("Bu bakım kaydı silinsin mi?") {
                                viewModel.deleteMaintenance(maintenances[index].maintenance.id)
                            }
                        },
                    )
                    if (index != maintenances.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }

            val suggestions = templates.filter { template ->
                maintenances.none { it.maintenance.templateKey == template.key }
            }.take(4)
            if (suggestions.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Önerilen bakımlar",
                        modifier = Modifier.padding(top = 20.dp),
                    )
                }
                items(suggestions.size) { index ->
                    TemplateRow(suggestions[index]) { viewModel.addTemplate(suggestions[index]) }
                    if (index != suggestions.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }

            item {
                SectionHeader(
                    title = "Servis ve bakım kayıtları",
                    actionLabel = "Kayıt ekle",
                    onAction = onAddRecord,
                    modifier = Modifier.padding(top = 20.dp),
                )
            }
            if (records.isEmpty()) {
                item {
                    Text(
                        text = "Henüz servis veya bakım kaydı yok.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                items(records.size) { index ->
                    RecordRow(
                        item = records[index],
                        onClick = { onEditRecord(records[index].record.id) },
                        onDelete = {
                            confirmDelete("Bu kayıt silinsin mi?") {
                                viewModel.deleteServiceRecord(records[index].record.id)
                            }
                        },
                    )
                    if (index != records.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }

            item {
                SectionHeader(
                    title = "Belgeler",
                    actionLabel = "Belge ekle",
                    onAction = { showAttachmentTypeDialog = true },
                    modifier = Modifier.padding(top = 20.dp),
                )
            }
            if (attachments.isEmpty()) {
                item {
                    Text(
                        text = "Fatura, garanti belgesi veya servis fişi ekleyebilirsiniz.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                items(attachments.size) { index ->
                    AttachmentRow(
                        attachment = attachments[index],
                        onDelete = {
                            confirmDelete("Bu belge silinsin mi?") {
                                viewModel.deleteAttachment(attachments[index].id)
                            }
                        },
                    )
                    if (index != attachments.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }

            item {
                SectionHeader(
                    title = "Hatırlatmalar",
                    actionLabel = "Ekle",
                    onAction = { showReminderDialog = true },
                    modifier = Modifier.padding(top = 20.dp),
                )
            }
            if (reminders.isEmpty()) {
                item {
                    Text(
                        text = "Bu cihaz için özel hatırlatma yok.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                items(reminders.size) { index ->
                    ReminderRow(
                        reminder = reminders[index],
                        onDelete = {
                            confirmDelete("Bu hatırlatma silinsin mi?") {
                                viewModel.deleteReminder(reminders[index].id)
                            }
                        },
                    )
                    if (index != reminders.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }

            if (current.device.notes.isNotBlank()) {
                item {
                    SectionHeader(title = "Notlar", modifier = Modifier.padding(top = 20.dp))
                    Text(
                        text = current.device.notes,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(bottom = 12.dp),
                    )
                }
            }
        }
    }

    if (showDeleteDeviceDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDeviceDialog = false },
            title = { Text("Cihaz silinsin mi?") },
            text = { Text("Cihazla birlikte bakım, servis ve belge kayıtları da silinecek. Bu işlem geri alınamaz.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDeviceDialog = false
                        viewModel.deleteDevice()
                    }
                ) { Text("Sil", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDeviceDialog = false }) { Text("Vazgeç") }
            },
        )
    }

    deleteLabel?.let { label ->
        AlertDialog(
            onDismissRequest = { deleteLabel = null; deleteAction = null },
            title = { Text("Silme onayı") },
            text = { Text(label) },
            confirmButton = {
                TextButton(
                    onClick = {
                        deleteAction?.invoke()
                        deleteLabel = null
                        deleteAction = null
                    }
                ) { Text("Sil", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteLabel = null; deleteAction = null }) { Text("Vazgeç") }
            },
        )
    }

    if (showAttachmentTypeDialog) {
        AlertDialog(
            onDismissRequest = { showAttachmentTypeDialog = false },
            title = { Text("Belge türü") },
            text = {
                Column {
                    AttachmentType.entries.filter { it != AttachmentType.DEVICE_PHOTO }.forEach { type ->
                        Text(
                            text = type.label,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    pendingAttachmentType = type
                                    showAttachmentTypeDialog = false
                                    documentPicker.launch(arrayOf("*/*"))
                                }
                                .padding(vertical = 12.dp),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAttachmentTypeDialog = false }) { Text("Vazgeç") }
            },
        )
    }

    if (editingWarrantyNotes) {
        AlertDialog(
            onDismissRequest = { editingWarrantyNotes = false },
            title = { Text("Garanti notu") },
            text = {
                OutlinedTextField(
                    value = warrantyNotesDraft,
                    onValueChange = { warrantyNotesDraft = it },
                    label = { Text("Not") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        editingWarrantyNotes = false
                        viewModel.updateWarrantyNotes(warrantyNotesDraft)
                    }
                ) { Text("Kaydet") }
            },
            dismissButton = {
                TextButton(onClick = { editingWarrantyNotes = false }) { Text("Vazgeç") }
            },
        )
    }

    if (showReminderDialog) {
        AddReminderDialog(
            onDismiss = { showReminderDialog = false },
            onConfirm = { title, message, date ->
                showReminderDialog = false
                viewModel.addReminder(title, message, date)
            },
        )
    }
}

@Composable
private fun DeviceHero(device: DeviceWithWarranty) {
    val today = LocalDate.now()
    val status = WarrantyCalculator.status(device.warranty?.endDate, today)
    val category = DeviceCategory.fromKey(device.device.category)
    Column(modifier = Modifier.padding(top = 14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = category.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = listOf(device.device.brand, device.device.model)
                    .filter { it.isNotBlank() }
                    .joinToString(" ")
                    .ifBlank { category.label },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(modifier = Modifier.padding(top = 8.dp)) {
            when (status) {
                WarrantyStatus.ACTIVE -> Badge("Garantili", MaterialTheme.colorScheme.primary)
                WarrantyStatus.EXPIRING_SOON -> Badge("Garanti bitişi yaklaşıyor", MaterialTheme.colorScheme.tertiary)
                WarrantyStatus.EXPIRED -> Badge("Garanti süresi dolmuş", MaterialTheme.colorScheme.error)
                WarrantyStatus.UNKNOWN -> Badge("Garanti tarihi belirtilmemiş", MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun WarrantyBlock(device: DeviceWithWarranty) {
    val today = LocalDate.now()
    val warranty = device.warranty
    Column {
        InfoRow("Başlangıç", DateFormats.long(warranty?.startDate))
        InfoRow("Bitiş", DateFormats.long(warranty?.endDate))
        val duration = WarrantyCalculator.durationLabel(warranty?.startDate, warranty?.endDate)
        if (duration != null) InfoRow("Süre", duration)
        InfoRow("Kalan", DateFormats.warrantyRemaining(warranty?.endDate, today))
        if (!warranty?.notes.isNullOrBlank()) {
            InfoRow("Garanti notu", warranty?.notes.orEmpty())
        }
    }
}

@Composable
private fun MaintenanceDetailRow(
    item: MaintenanceWithDevice,
    onComplete: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val today = LocalDate.now()
    val urgency = MaintenanceSchedule.urgency(item.maintenance.dueDate, today, item.maintenance.isCompleted)
    val days = MaintenanceSchedule.daysUntil(item.maintenance.dueDate, today)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.maintenance.title,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = if (item.maintenance.isCompleted) {
                    "Tamamlandı · ${DateFormats.short(item.maintenance.completedDate)}"
                } else {
                    "${DateFormats.short(item.maintenance.dueDate)} · ${DateFormats.remainingDays(days)}"
                },
                style = MaterialTheme.typography.bodySmall,
                color = when (urgency) {
                    MaintenanceUrgency.OVERDUE -> MaterialTheme.colorScheme.error
                    MaintenanceUrgency.DUE_SOON -> MaterialTheme.colorScheme.tertiary
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
        if (!item.maintenance.isCompleted) {
            IconButton(onClick = onComplete) {
                Icon(
                    Icons.Outlined.Check,
                    contentDescription = "Tamamlandı işaretle",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        IconButton(onClick = onDelete) {
            Icon(
                Icons.Outlined.Delete,
                contentDescription = "Bakımı sil",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(19.dp),
            )
        }
    }
}

@Composable
private fun TemplateRow(template: TemplateDefinition, onAdd: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = template.title,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = buildString {
                    append(template.sourceType.label)
                    if (template.requiresProfessional) append(" · Profesyonel servis")
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (template.requiresProfessional) {
                    MaterialTheme.colorScheme.tertiary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
        TextButton(onClick = onAdd) {
            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Text("Ekle", modifier = Modifier.padding(start = 4.dp))
        }
    }
}

@Composable
private fun RecordRow(item: ServiceRecordWithDevice, onClick: () -> Unit, onDelete: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            Icons.Outlined.ReceiptLong,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(19.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = ServiceType.fromKey(item.record.type).label,
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                text = listOfNotNull(
                    DateFormats.short(item.record.date),
                    item.record.description.takeIf { it.isNotBlank() },
                    item.record.serviceName.takeIf { it.isNotBlank() },
                ).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (item.record.cost != null) {
                Text(
                    text = Money.format(item.record.cost),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        IconButton(onClick = onDelete) {
            Icon(
                Icons.Outlined.Delete,
                contentDescription = "Kaydı sil",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun AttachmentRow(attachment: AttachmentEntity, onDelete: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            Icons.Outlined.Description,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = attachment.displayName,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = AttachmentType.fromKey(attachment.type).label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = onDelete) {
            Icon(
                Icons.Outlined.Delete,
                contentDescription = "Belgeyi sil",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun ReminderRow(reminder: ReminderEntity, onDelete: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            Icons.Outlined.NotificationsNone,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(19.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(text = reminder.title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = DateFormats.long(reminder.triggerDate),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = onDelete) {
            Icon(
                Icons.Outlined.Delete,
                contentDescription = "Hatırlatmayı sil",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun AddReminderDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, LocalDate) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var date by remember { mutableStateOf<LocalDate?>(LocalDate.now().plusDays(1)) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Hatırlatma ekle") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Başlık") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Not (isteğe bağlı)") },
                    modifier = Modifier.fillMaxWidth(),
                )
                DateField(
                    label = "Tarih",
                    date = date,
                    onDateSelected = { date = it },
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { date?.let { onConfirm(title, message, it) } },
                enabled = title.isNotBlank() && date != null,
            ) { Text("Ekle") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Vazgeç") }
        },
    )
}
