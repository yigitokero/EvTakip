package com.yigitokero.evtakip.ui.screens.devices

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yigitokero.evtakip.domain.model.DeviceCategory
import com.yigitokero.evtakip.ui.components.DateField
import com.yigitokero.evtakip.ui.components.DropdownField
import com.yigitokero.evtakip.ui.components.FileImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceEditScreen(
    deviceId: Long,
    onBack: () -> Unit,
    viewModel: DeviceEditViewModel = viewModel(factory = DeviceEditViewModel.factory(deviceId)),
) {
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri -> uri?.let(viewModel::setPhoto) }

    LaunchedEffect(viewModel.saveCompleted) {
        if (viewModel.saveCompleted) onBack()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text(if (viewModel.isNew) "Cihaz ekle" else "Cihazı düzenle") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Outlined.ArrowBack, contentDescription = "Geri")
                    }
                },
                actions = {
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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FileImage(
                path = viewModel.photoPath,
                modifier = Modifier.fillMaxWidth().height(150.dp),
                contentDescription = "Cihaz fotoğrafı",
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                ) {
                    Icon(
                        Icons.Outlined.AddPhotoAlternate,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Text("Fotoğraf seç", modifier = Modifier.padding(start = 6.dp))
                }
                if (viewModel.photoPath != null) {
                    TextButton(onClick = viewModel::removePhoto) { Text("Kaldır") }
                }
            }

            OutlinedTextField(
                value = viewModel.form.name,
                onValueChange = { value -> viewModel.updateForm { it.copy(name = value) } },
                label = { Text("Cihaz adı *") },
                singleLine = true,
                isError = viewModel.errors.nameError != null,
                supportingText = viewModel.errors.nameError?.let { { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
            )

            DropdownField(
                label = "Kategori *",
                selected = DeviceCategory.fromKey(viewModel.form.category),
                options = DeviceCategory.entries,
                optionLabel = { "${it.label} · ${it.groupLabel}" },
                onSelect = { category ->
                    viewModel.updateForm { it.copy(category = category.name) }
                },
                modifier = Modifier.fillMaxWidth(),
            )

            if (viewModel.form.category == DeviceCategory.DIGER.name) {
                OutlinedTextField(
                    value = viewModel.form.customCategory,
                    onValueChange = { value -> viewModel.updateForm { it.copy(customCategory = value) } },
                    label = { Text("Özel kategori") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            OutlinedTextField(
                value = viewModel.form.brand,
                onValueChange = { value -> viewModel.updateForm { it.copy(brand = value) } },
                label = { Text("Marka") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = viewModel.form.model,
                onValueChange = { value -> viewModel.updateForm { it.copy(model = value) } },
                label = { Text("Model") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = viewModel.form.serialNumber,
                onValueChange = { value -> viewModel.updateForm { it.copy(serialNumber = value) } },
                label = { Text("Seri numarası") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = viewModel.form.purchasePrice,
                onValueChange = { value -> viewModel.updateForm { it.copy(purchasePrice = value) } },
                label = { Text("Satın alma fiyatı (TL)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = viewModel.errors.priceError != null,
                supportingText = viewModel.errors.priceError?.let { { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
            )

            DateField(
                label = "Satın alma tarihi",
                date = viewModel.form.purchaseDate,
                onDateSelected = { date -> viewModel.updateForm { it.copy(purchaseDate = date) } },
            )
            if (viewModel.errors.purchaseError != null) {
                Text(
                    text = viewModel.errors.purchaseError!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            Text(
                text = "Garanti",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 10.dp),
            )
            DateField(
                label = "Garanti başlangıç tarihi",
                date = viewModel.form.warrantyStart,
                onDateSelected = { date -> viewModel.updateForm { it.copy(warrantyStart = date) } },
            )
            DateField(
                label = "Garanti bitiş tarihi",
                date = viewModel.form.warrantyEnd,
                onDateSelected = { date -> viewModel.updateForm { it.copy(warrantyEnd = date) } },
            )
            if (viewModel.errors.warrantyError != null) {
                Text(
                    text = viewModel.errors.warrantyError!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            Text(
                text = "Garanti belgesini cihaz detay ekranından belge olarak ekleyebilirsiniz.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            OutlinedTextField(
                value = viewModel.form.notes,
                onValueChange = { value -> viewModel.updateForm { it.copy(notes = value) } },
                label = { Text("Notlar") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
            )

            viewModel.errorMessage?.let { message ->
                Text(
                    text = message,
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
                    Text(if (viewModel.isNew) "Cihazı kaydet" else "Değişiklikleri kaydet")
                }
            }
            Text(
                text = "* Zorunlu alan",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 20.dp),
            )
        }
    }
}
