package com.yigitokero.evtakip.ui.screens.records

import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yigitokero.evtakip.domain.model.ServiceType
import com.yigitokero.evtakip.ui.components.DateField
import com.yigitokero.evtakip.ui.components.DropdownField
import com.yigitokero.evtakip.ui.components.EmptyState
import com.yigitokero.evtakip.util.DateFormats

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordEditScreen(
    recordId: Long,
    deviceId: Long,
    onBack: () -> Unit,
    onAddDevice: () -> Unit,
    viewModel: RecordEditViewModel = viewModel(
        factory = RecordEditViewModel.factory(recordId, deviceId)
    ),
) {
    val devices by viewModel.devices.collectAsStateWithLifecycle()
    val existingAttachments by viewModel.attachments.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }
    var pendingVersion by remember { mutableStateOf(0) }

    val documentPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            val name = runCatching {
                context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                    ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
            }.getOrNull() ?: "Belge"
            viewModel.addPendingAttachment(uri, name)
            pendingVersion = viewModel.pendingVersion
        }
    }

    LaunchedEffect(viewModel.saveCompleted, viewModel.deleted) {
        if (viewModel.saveCompleted || viewModel.deleted) onBack()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text(if (viewModel.isNew) "Kayıt ekle" else "Kaydı düzenle") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Outlined.ArrowBack, contentDescription = "Geri")
                    }
                },
                actions = {
                    if (!viewModel.isNew) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Sil")
                        }
                    }
                    TextButton(
                        onClick = viewModel::save,
                        enabled = !viewModel.isSaving && !viewModel.isLoading,
                    ) { Text("Kaydet") }
                },
                windowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { padding ->
        if (viewModel.isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                CircularProgressIndicator(modifier = Modifier.padding(24.dp))
            }
            return@Scaffold
        }

        if (devices.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                EmptyState(
                    title = "Önce cihaz ekleyin",
                    message = "Servis kaydı oluşturmak için en az bir cihaz kayıtlı olmalı.",
                    actionLabel = "Cihaz ekle",
                    onAction = onAddDevice,
                )
            }
            return@Scaffold
        }

        val selectedDevice = devices.firstOrNull { it.id == viewModel.deviceId }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DropdownField(
                label = "Cihaz *",
                selected = selectedDevice,
                options = devices,
                optionLabel = { it.name },
                onSelect = { viewModel.selectDevice(it.id) },
                modifier = Modifier.fillMaxWidth(),
            )
            DropdownField(
                label = "İşlem türü",
                selected = viewModel.type,
                options = ServiceType.entries,
                optionLabel = { it.label },
                onSelect = viewModel::updateType,
                modifier = Modifier.fillMaxWidth(),
            )
            DateField(
                label = "İşlem tarihi",
                date = viewModel.date,
                onDateSelected = viewModel::updateDate,
            )
            OutlinedTextField(
                value = viewModel.description,
                onValueChange = viewModel::updateDescription,
                label = { Text("Açıklama *") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = viewModel.serviceName,
                onValueChange = viewModel::updateServiceName,
                label = { Text("Servis adı") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = viewModel.servicePhone,
                onValueChange = viewModel::updateServicePhone,
                label = { Text("Servis telefonu") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = viewModel.cost,
                onValueChange = viewModel::updateCost,
                label = { Text("Ücret (TL)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = viewModel.notes,
                onValueChange = viewModel::updateNotes,
                label = { Text("Notlar") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth(),
            )

            Text(
                text = "Belgeler",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 8.dp),
            )
            Text(
                text = "Servis fişi, fatura veya fotoğraf ekleyebilirsiniz.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            existingAttachments.forEach { attachment ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Outlined.AttachFile,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = attachment.displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                    )
                    IconButton(onClick = { viewModel.deleteAttachment(attachment.id) }) {
                        Icon(
                            Icons.Outlined.Close,
                            contentDescription = "Belgeyi sil",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            @Suppress("UNUSED_EXPRESSION")
            pendingVersion
            viewModel.pendingAttachmentNames.forEachIndexed { index, name ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Outlined.AttachFile,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = name,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                    )
                    IconButton(
                        onClick = {
                            viewModel.removePendingAttachment(index)
                            pendingVersion = viewModel.pendingVersion
                        }
                    ) {
                        Icon(
                            Icons.Outlined.Close,
                            contentDescription = "Kaldır",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            OutlinedButton(onClick = { documentPicker.launch(arrayOf("*/*")) }) {
                Icon(Icons.Outlined.AttachFile, contentDescription = null, modifier = Modifier.size(18.dp))
                Text("Belge ekle", modifier = Modifier.padding(start = 6.dp))
            }

            viewModel.errorMessage?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            Button(
                onClick = viewModel::save,
                enabled = !viewModel.isSaving,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            ) {
                if (viewModel.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text(if (viewModel.isNew) "Kaydı kaydet" else "Değişiklikleri kaydet")
                }
            }
            Text(" ", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(bottom = 16.dp))
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Kayıt silinsin mi?") },
            text = { Text("Bu servis kaydı ve bağlı belgeleri kalıcı olarak silinecek.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.delete()
                    }
                ) { Text("Sil", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Vazgeç") }
            },
        )
    }
}
