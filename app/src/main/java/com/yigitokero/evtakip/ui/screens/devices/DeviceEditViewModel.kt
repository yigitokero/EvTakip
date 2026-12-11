package com.yigitokero.evtakip.ui.screens.devices

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yigitokero.evtakip.AppContainer
import com.yigitokero.evtakip.domain.DeviceFormData
import com.yigitokero.evtakip.domain.DeviceValidationResult
import com.yigitokero.evtakip.domain.DeviceValidator
import com.yigitokero.evtakip.domain.model.DeviceCategory
import com.yigitokero.evtakip.ui.appViewModelFactory
import kotlinx.coroutines.launch

class DeviceEditViewModel(
    private val container: AppContainer,
    private val deviceId: Long,
) : ViewModel() {

    val isNew: Boolean = deviceId == 0L

    var form by mutableStateOf(
        DeviceFormData(
            name = "",
            category = DeviceCategory.DIGER.name,
            customCategory = "",
            brand = "",
            model = "",
            serialNumber = "",
            purchaseDate = null,
            warrantyStart = null,
            warrantyEnd = null,
            purchasePrice = "",
            notes = "",
        )
    )
        private set

    var photoPath by mutableStateOf<String?>(null)
        private set

    var errors by mutableStateOf(DeviceValidationResult())
        private set

    var isLoading by mutableStateOf(!isNew)
        private set

    var isSaving by mutableStateOf(false)
        private set

    var saveCompleted by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    private var originalPhotoPath: String? = null

    init {
        if (!isNew) {
            viewModelScope.launch {
                runCatching {
                    container.deviceRepository.getDeviceWithWarranty(deviceId)
                }.onSuccess { item ->
                    if (item != null) {
                        val device = item.device
                        val warranty = item.warranty
                        originalPhotoPath = device.photoPath
                        photoPath = device.photoPath
                        form = DeviceFormData(
                            name = device.name,
                            category = device.category,
                            customCategory = device.customCategory,
                            brand = device.brand,
                            model = device.model,
                            serialNumber = device.serialNumber,
                            purchaseDate = device.purchaseDate,
                            warrantyStart = warranty?.startDate,
                            warrantyEnd = warranty?.endDate,
                            purchasePrice = device.purchasePrice?.let { formatPrice(it) } ?: "",
                            notes = device.notes,
                        )
                    } else {
                        errorMessage = "Cihaz bulunamadı."
                    }
                }.onFailure {
                    errorMessage = "Cihaz yüklenemedi."
                }
                isLoading = false
            }
        }
    }

    fun updateForm(transform: (DeviceFormData) -> DeviceFormData) {
        form = transform(form)
        errors = DeviceValidationResult()
        errorMessage = null
    }

    fun setPhoto(uri: Uri) {
        viewModelScope.launch {
            val stored = container.fileStorage.import(uri, "photo")
            if (stored != null) {
                if (photoPath != null && photoPath != originalPhotoPath) {
                    container.fileStorage.delete(photoPath)
                }
                photoPath = stored.path
            } else {
                errorMessage = "Fotoğraf eklenemedi."
            }
        }
    }

    fun removePhoto() {
        if (photoPath != null && photoPath != originalPhotoPath) {
            container.fileStorage.delete(photoPath)
        }
        photoPath = null
    }

    fun save() {
        val validation = DeviceValidator.validate(form)
        errors = validation
        if (!validation.isValid) return
        viewModelScope.launch {
            isSaving = true
            runCatching {
                container.deviceRepository.saveDevice(
                    id = if (isNew) null else deviceId,
                    form = form,
                    photoPath = photoPath,
                )
            }.onSuccess {
                if (originalPhotoPath != null && originalPhotoPath != photoPath) {
                    container.fileStorage.delete(originalPhotoPath)
                }
                saveCompleted = true
            }.onFailure {
                errorMessage = "Cihaz kaydedilemedi. Lütfen tekrar deneyin."
            }
            isSaving = false
        }
    }

    private fun formatPrice(value: Double): String =
        if (value % 1.0 == 0.0) value.toLong().toString() else value.toString().replace('.', ',')

    companion object {
        fun factory(deviceId: Long): ViewModelProvider.Factory = appViewModelFactory { container ->
            DeviceEditViewModel(container, deviceId)
        }
    }
}
