package com.yigitokero.evtakip.ui.screens.settings

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yigitokero.evtakip.AppContainer
import com.yigitokero.evtakip.data.local.entity.ReminderEntity
import com.yigitokero.evtakip.domain.AppSettings
import com.yigitokero.evtakip.domain.model.ThemeMode
import com.yigitokero.evtakip.notifications.NotificationScheduler
import com.yigitokero.evtakip.ui.appViewModelFactory
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val container: AppContainer) : ViewModel() {

    val settings: StateFlow<AppSettings> = container.settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    val reminders: StateFlow<List<ReminderEntity>> = container.reminderRepository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    var isBusy by mutableStateOf(false)
        private set

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages

    val versionName: String = com.yigitokero.evtakip.BuildConfig.VERSION_NAME

    fun setTheme(mode: ThemeMode) {
        viewModelScope.launch { container.settingsRepository.setTheme(mode) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            container.settingsRepository.setNotificationsEnabled(enabled)
            val context = container.appContext
            if (enabled) {
                NotificationScheduler.ensureDaily(context)
                NotificationScheduler.runImmediateCheck(context)
            } else {
                NotificationScheduler.cancelDaily(context)
            }
        }
    }

    fun toggleMaintenanceDay(day: Int) {
        viewModelScope.launch {
            val current = settings.value.maintenanceDays.toMutableList()
            if (current.contains(day)) {
                if (current.size == 1) {
                    _messages.emit("En az bir hatırlatma zamanı seçili kalmalı.")
                    return@launch
                }
                current.remove(day)
            } else {
                current.add(day)
            }
            container.settingsRepository.setMaintenanceDays(current)
        }
    }

    fun toggleWarrantyDay(day: Int) {
        viewModelScope.launch {
            val current = settings.value.warrantyDays.toMutableList()
            if (current.contains(day)) {
                if (current.size == 1) {
                    _messages.emit("En az bir hatırlatma zamanı seçili kalmalı.")
                    return@launch
                }
                current.remove(day)
            } else {
                current.add(day)
            }
            container.settingsRepository.setWarrantyDays(current)
        }
    }

    fun deleteReminder(id: Long) {
        viewModelScope.launch {
            container.reminderRepository.delete(id)
            NotificationScheduler.cancelCustomReminder(container.appContext, id)
            _messages.emit("Hatırlatma silindi.")
        }
    }

    fun export(uri: Uri) {
        viewModelScope.launch {
            isBusy = true
            container.backupManager.exportTo(uri)
                .onSuccess { count ->
                    _messages.emit("Yedek oluşturuldu ($count cihaz).")
                }
                .onFailure {
                    _messages.emit("Yedek oluşturulamadı.")
                }
            isBusy = false
        }
    }

    fun import(uri: Uri) {
        viewModelScope.launch {
            isBusy = true
            container.backupManager.importFrom(uri)
                .onSuccess { count ->
                    _messages.emit("Yedek geri yüklendi ($count cihaz).")
                    NotificationScheduler.runImmediateCheck(container.appContext)
                }
                .onFailure {
                    _messages.emit("Yedek geri yüklenemedi. Dosya geçerli olmayabilir.")
                }
            isBusy = false
        }
    }

    companion object {
        fun factory(): ViewModelProvider.Factory = appViewModelFactory { container ->
            SettingsViewModel(container)
        }
    }
}
