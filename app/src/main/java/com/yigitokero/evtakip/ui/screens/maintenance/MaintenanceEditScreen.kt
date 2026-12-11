package com.yigitokero.evtakip.ui.screens.maintenance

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
import androidx.compose.material.icons.outlined.Delete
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yigitokero.evtakip.ui.components.DateField
import com.yigitokero.evtakip.ui.components.DropdownField
import com.yigitokero.evtakip.ui.components.EmptyState
import com.yigitokero.evtakip.ui.components.SwitchRow
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaintenanceEditScreen(
    maintenanceId: Long,
    deviceId: Long,
    onBack: () -> Unit,
    onAddDevice: () -> Unit,
    viewModel: MaintenanceEditViewModel = viewModel(
        factory = MaintenanceEditViewModel.factory(maintenanceId, deviceId)
    ),
) {
    val devices by viewModel.devices.collectAsStateWithLifecycle()
    val templates by viewModel.templates.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel.saveCompleted, viewModel.deleted) {
        if (viewModel.saveCompleted || viewModel.deleted) onBack()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text(if (viewModel.isNew) "Bakım ekle" else "Bakımı düzenle") },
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
                    message = "Bakım oluşturmak için en az bir cihaz kayıtlı olmalı.",
                    actionLabel = "Cihaz ekle",
                    onAction = onAddDevice,
                )
            }
            return@Scaffold
        }

        val selectedDevice = devices.firstOrNull { it.id == viewModel.deviceId }
        val category = selectedDevice?.category
        val relevantTemplates = templates.filter { it.deviceCategory == category }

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

            OutlinedTextField(
                value = viewModel.title,
                onValueChange = viewModel::updateTitle,
                label = { Text("Bakım adı *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = viewModel.description,
                onValueChange = viewModel::updateDescription,
                label = { Text("Açıklama") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
            )
            DateField(
                label = "Bakım tarihi *",
                date = viewModel.dueDate,
                onDateSelected = viewModel::updateDueDate,
            )
            DropdownField(
                label = "Tekrarlama",
                selected = viewModel.recurrenceMonths,
                options = listOf(0, 1, 3, 6, 12, 24),
                optionLabel = { months ->
                    when (months) {
                        0 -> "Tekrarlanmaz"
                        1 -> "Her ay"
                        3 -> "3 ayda bir"
                        6 -> "6 ayda bir"
                        12 -> "Yılda bir"
                        24 -> "2 yılda bir"
                        else -> "$months ayda bir"
                    }
                },
                onSelect = viewModel::updateRecurrence,
                modifier = Modifier.fillMaxWidth(),
            )

            Column {
                SwitchRow(
                    title = "Tarihi sabitle",
                    subtitle = "Açıksa tamamlandığında sonraki bakım otomatik oluşturulmaz.",
                    checked = viewModel.dateLocked,
                    onCheckedChange = viewModel::updateDateLocked,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(horizontal = 20.dp))
                SwitchRow(
                    title = "Profesyonel servis gerekli",
                    subtitle = "Gazlı ve teknik işlemlerde yetkili servis önerilir.",
                    checked = viewModel.requiresProfessional,
                    onCheckedChange = viewModel::updateProfessional,
                )
            }

            if (relevantTemplates.isNotEmpty()) {
                Text(
                    text = "Bakım önerileri",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp),
                )
                Text(
                    text = "Önerileri uygulayarak alanları doldurabilirsiniz.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                relevantTemplates.take(3).forEach { template ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.applyTemplate(template, LocalDate.now()) }
                            .padding(vertical = 9.dp),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(template.title, style = MaterialTheme.typography.bodyLarge)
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
                        Text(
                            text = "Uygula",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 12.dp),
                        )
                    }
                }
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
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            ) {
                if (viewModel.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text(if (viewModel.isNew) "Bakımı kaydet" else "Değişiklikleri kaydet")
                }
            }
            Text(
                text = " ",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(bottom = 16.dp),
            )
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Bakım silinsin mi?") },
            text = { Text("Bu bakım kaydı kalıcı olarak silinecek.") },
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
