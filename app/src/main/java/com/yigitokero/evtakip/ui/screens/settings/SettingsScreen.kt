package com.yigitokero.evtakip.ui.screens.settings

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yigitokero.evtakip.domain.model.ThemeMode
import com.yigitokero.evtakip.notifications.NotificationHelper
import com.yigitokero.evtakip.ui.components.SettingsRow
import com.yigitokero.evtakip.ui.components.SwitchRow
import com.yigitokero.evtakip.util.DateFormats
import java.time.LocalDate

private const val GITHUB_URL = "https://github.com/yigitokero/EvTakip"

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.factory()),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    var notificationsCanPost by remember { mutableStateOf(NotificationHelper.canPostNotifications(context)) }
    var pendingImportUri by remember { mutableStateOf<Uri?>(null) }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { snackbar.showSnackbar(it) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        notificationsCanPost = NotificationHelper.canPostNotifications(context)
        if (granted) {
            viewModel.setNotificationsEnabled(true)
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri -> uri?.let(viewModel::export) }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri -> uri?.let { pendingImportUri = it } }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text("Ayarlar") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Outlined.ArrowBack, contentDescription = "Geri")
                    }
                },
                windowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 28.dp),
        ) {
            SectionLabel("Görünüm")
            ThemeMode.entries.forEach { mode ->
                SettingsRow(
                    title = mode.label,
                    onClick = { viewModel.setTheme(mode) },
                    trailing = {
                        RadioButton(
                            selected = settings.themeMode == mode,
                            onClick = { viewModel.setTheme(mode) },
                        )
                    },
                )
            }

            SectionLabel("Bildirimler")
            SwitchRow(
                title = "Bildirimler",
                subtitle = "Bakım, garanti ve özel hatırlatmalar",
                checked = settings.notificationsEnabled,
                onCheckedChange = viewModel::setNotificationsEnabled,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(start = 20.dp))

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                SettingsRow(
                    title = "Bildirim izni",
                    subtitle = if (granted) "Verildi" else "Verilmedi; hatırlatmalar gösterilemez.",
                    trailing = {
                        if (!granted) {
                            TextButton(onClick = {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }) { Text("İzin ver") }
                        }
                    },
                )
            }

            Text(
                text = "Bakım hatırlatma zamanları",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 4.dp),
            )
            NotificationDayChips(
                options = listOf(30, 14, 7, 3, 1, 0),
                selected = settings.maintenanceDays,
                labelFor = { if (it == 0) "Bakım günü" else "$it gün önce" },
                onToggle = viewModel::toggleMaintenanceDay,
            )
            Text(
                text = "Garanti hatırlatma zamanları",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 4.dp),
            )
            NotificationDayChips(
                options = listOf(60, 30, 14, 7, 1, 0),
                selected = settings.warrantyDays,
                labelFor = { if (it == 0) "Bitiş günü" else "$it gün önce" },
                onToggle = viewModel::toggleWarrantyDay,
            )
            Text(
                text = "Bildirimler cihaz üzerinde yerel olarak planlanır; internet gerekmez. " +
                    "Saat garantisi için sistem pil optimizasyonları etkileyebilir.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
            )

            SectionLabel("Veri")
            SettingsRow(
                title = "Yedeği dışa aktar",
                subtitle = "Cihaz, bakım, garanti ve kayıt bilgileri (JSON)",
                onClick = {
                    exportLauncher.launch("evtakip-yedek-${LocalDate.now()}.json")
                },
            )
            SettingsRow(
                title = "Yedekten geri yükle",
                subtitle = "Mevcut verilerin üzerine yazılır",
                onClick = {
                    importLauncher.launch(arrayOf("application/json", "text/*", "application/octet-stream"))
                },
            )
            Text(
                text = "JSON yedeğine fotoğraf ve belge dosyaları dahil edilmez. " +
                    "Yalnızca kayıt bilgileri aktarılır; belgeler yeni cihazda yeniden eklenmelidir.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            )
            if (viewModel.isBusy) {
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Text("İşlem sürüyor…", style = MaterialTheme.typography.bodySmall)
                }
            }

            SectionLabel("Hatırlatmalar")
            val activeReminders = reminders.filter { !it.isDone }
            if (activeReminders.isEmpty()) {
                Text(
                    text = "Özel hatırlatma yok. Cihaz detayından ekleyebilirsiniz.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                )
            } else {
                activeReminders.forEach { reminder ->
                    SettingsRow(
                        title = reminder.title,
                        subtitle = DateFormats.long(reminder.triggerDate),
                        trailing = {
                            IconButton(onClick = { viewModel.deleteReminder(reminder.id) }) {
                                Icon(
                                    Icons.Outlined.Delete,
                                    contentDescription = "Sil",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                        },
                    )
                }
            }

            SectionLabel("Hakkında")
            SettingsRow(
                title = "Uygulama sürümü",
                trailing = { Text(viewModel.versionName, style = MaterialTheme.typography.bodyMedium) },
            )
            SettingsRow(
                title = "Geliştirici",
                subtitle = "Yiğit Kerem Sezgin",
                trailing = {
                    Text(
                        text = "@yigitokero",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
            )
            SettingsRow(
                title = "GitHub",
                subtitle = "github.com/yigitokero/EvTakip",
                onClick = {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_URL)))
                    }
                },
                trailing = {
                    Icon(
                        Icons.Outlined.OpenInNew,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp),
                    )
                },
            )
            Text(
                text = "EvTakip, evdeki cihazların bakım ve garanti takibini çevrimdışı yapmak için " +
                    "geliştirilmiş yerel bir uygulamadır. Veriler yalnızca bu cihazda saklanır.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
            )
        }
    }

    pendingImportUri?.let { uri ->
        AlertDialog(
            onDismissRequest = { pendingImportUri = null },
            title = { Text("Yedek geri yüklensin mi?") },
            text = {
                Text(
                    "Mevcut cihaz, bakım, garanti ve servis kayıtları silinip yedekteki veriler yüklenecek. " +
                        "Bu işlem geri alınamaz. Fotoğraf ve belge dosyaları yedeğe dahil değildir."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingImportUri = null
                        viewModel.import(uri)
                    }
                ) { Text("Geri yükle", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { pendingImportUri = null }) { Text("Vazgeç") }
            },
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 8.dp),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NotificationDayChips(
    options: List<Int>,
    selected: List<Int>,
    labelFor: (Int) -> String,
    onToggle: (Int) -> Unit,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { day ->
            FilterChip(
                selected = selected.contains(day),
                onClick = { onToggle(day) },
                label = { Text(labelFor(day), maxLines = 1, overflow = TextOverflow.Ellipsis) },
            )
        }
    }
}
