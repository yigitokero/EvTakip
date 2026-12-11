package com.yigitokero.evtakip.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.yigitokero.evtakip.domain.AppSettings
import com.yigitokero.evtakip.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.settingsDataStore by preferencesDataStore(name = "evtakip_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val theme = stringPreferencesKey("theme_mode")
        val notifications = booleanPreferencesKey("notifications_enabled")
        val maintenanceDays = stringPreferencesKey("maintenance_notification_days")
        val warrantyDays = stringPreferencesKey("warranty_notification_days")
    }

    val settings: Flow<AppSettings> = context.settingsDataStore.data
        .catch { error ->
            if (error is IOException) emit(androidx.datastore.preferences.core.emptyPreferences()) else throw error
        }
        .map { prefs ->
            AppSettings(
                themeMode = ThemeMode.fromKey(prefs[Keys.theme]),
                notificationsEnabled = prefs[Keys.notifications] ?: true,
                maintenanceDays = parseDays(prefs[Keys.maintenanceDays], listOf(7, 3, 0)),
                warrantyDays = parseDays(prefs[Keys.warrantyDays], listOf(30, 7, 1)),
            )
        }

    suspend fun setTheme(mode: ThemeMode) {
        context.settingsDataStore.edit { it[Keys.theme] = mode.name }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.notifications] = enabled }
    }

    suspend fun setMaintenanceDays(days: List<Int>) {
        context.settingsDataStore.edit { it[Keys.maintenanceDays] = days.sortedDescending().joinToString(",") }
    }

    suspend fun setWarrantyDays(days: List<Int>) {
        context.settingsDataStore.edit { it[Keys.warrantyDays] = days.sortedDescending().joinToString(",") }
    }

    private fun parseDays(value: String?, fallback: List<Int>): List<Int> {
        if (value.isNullOrBlank()) return fallback
        val parsed = value.split(",").mapNotNull { it.trim().toIntOrNull() }.filter { it in 0..365 }
        return if (parsed.isEmpty()) fallback else parsed.distinct().sortedDescending()
    }
}
