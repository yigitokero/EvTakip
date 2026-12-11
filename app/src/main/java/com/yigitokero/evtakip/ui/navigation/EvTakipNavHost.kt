package com.yigitokero.evtakip.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DevicesOther
import androidx.compose.material.icons.outlined.Handyman
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.yigitokero.evtakip.ui.screens.dashboard.DashboardScreen
import com.yigitokero.evtakip.ui.screens.devices.DeviceDetailScreen
import com.yigitokero.evtakip.ui.screens.devices.DeviceEditScreen
import com.yigitokero.evtakip.ui.screens.devices.DevicesScreen
import com.yigitokero.evtakip.ui.screens.maintenance.MaintenanceEditScreen
import com.yigitokero.evtakip.ui.screens.maintenance.MaintenanceScreen
import com.yigitokero.evtakip.ui.screens.records.RecordEditScreen
import com.yigitokero.evtakip.ui.screens.records.RecordsScreen
import com.yigitokero.evtakip.ui.screens.settings.SettingsScreen

object Routes {
    const val DASHBOARD = "dashboard"
    const val DEVICES = "devices"
    const val MAINTENANCE = "maintenance"
    const val RECORDS = "records"
    const val SETTINGS = "settings"

    const val DEVICE_DETAIL = "device/{deviceId}"
    const val DEVICE_EDIT = "deviceEdit?deviceId={deviceId}"
    const val MAINTENANCE_EDIT = "maintenanceEdit?maintenanceId={maintenanceId}&deviceId={deviceId}"
    const val RECORD_EDIT = "recordEdit?recordId={recordId}&deviceId={deviceId}"

    fun deviceDetail(id: Long) = "device/$id"
    fun deviceEdit(id: Long = 0) = "deviceEdit?deviceId=$id"
    fun maintenanceEdit(id: Long = 0, deviceId: Long = 0) =
        "maintenanceEdit?maintenanceId=$id&deviceId=$deviceId"
    fun recordEdit(id: Long = 0, deviceId: Long = 0) =
        "recordEdit?recordId=$id&deviceId=$deviceId"
}

private data class BottomItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
)

private val bottomItems = listOf(
    BottomItem(Routes.DASHBOARD, "Özet", Icons.Outlined.Home),
    BottomItem(Routes.DEVICES, "Cihazlar", Icons.Outlined.DevicesOther),
    BottomItem(Routes.MAINTENANCE, "Bakım", Icons.Outlined.Handyman),
    BottomItem(Routes.RECORDS, "Kayıtlar", Icons.Outlined.ReceiptLong),
)

@Composable
fun EvTakipApp(navController: NavHostController = rememberNavController()) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = bottomItems.any { it.route == currentRoute }

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.background,
                    tonalElevation = 0.dp,
                ) {
                    bottomItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = { navigateTab(item.route) },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.DASHBOARD,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .statusBarsPadding()
                .then(if (showBottomBar) Modifier else Modifier.navigationBarsPadding()),
        ) {
            composable(Routes.DASHBOARD) {
                DashboardScreen(
                    onSettings = { navController.navigate(Routes.SETTINGS) },
                    onDevices = { navigateTab(Routes.DEVICES) },
                    onMaintenance = { navigateTab(Routes.MAINTENANCE) },
                    onAddDevice = { navController.navigate(Routes.deviceEdit()) },
                    onRecords = { navigateTab(Routes.RECORDS) },
                )
            }
            composable(Routes.DEVICES) {
                DevicesScreen(
                    onDeviceClick = { id -> navController.navigate(Routes.deviceDetail(id)) },
                    onAddDevice = { navController.navigate(Routes.deviceEdit()) },
                )
            }
            composable(Routes.MAINTENANCE) {
                MaintenanceScreen(
                    onAddMaintenance = { navController.navigate(Routes.maintenanceEdit()) },
                    onEditMaintenance = { id -> navController.navigate(Routes.maintenanceEdit(id)) },
                )
            }
            composable(Routes.RECORDS) {
                RecordsScreen(
                    onAddRecord = { navController.navigate(Routes.recordEdit()) },
                    onEditRecord = { id -> navController.navigate(Routes.recordEdit(id)) },
                    onEditMaintenance = { id -> navController.navigate(Routes.maintenanceEdit(id)) },
                )
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(onBack = { navController.popBackStack() })
            }

            composable(
                route = Routes.DEVICE_DETAIL,
                arguments = listOf(navArgument("deviceId") { type = NavType.LongType }),
            ) { entry ->
                val deviceId = entry.arguments?.getLong("deviceId") ?: 0L
                DeviceDetailScreen(
                    deviceId = deviceId,
                    onBack = { navController.popBackStack() },
                    onEdit = { navController.navigate(Routes.deviceEdit(deviceId)) },
                    onAddMaintenance = {
                        navController.navigate(Routes.maintenanceEdit(deviceId = deviceId))
                    },
                    onEditMaintenance = { id ->
                        navController.navigate(Routes.maintenanceEdit(id = id, deviceId = deviceId))
                    },
                    onAddRecord = {
                        navController.navigate(Routes.recordEdit(deviceId = deviceId))
                    },
                    onEditRecord = { id ->
                        navController.navigate(Routes.recordEdit(id = id, deviceId = deviceId))
                    },
                )
            }

            composable(
                route = Routes.DEVICE_EDIT,
                arguments = listOf(navArgument("deviceId") {
                    type = NavType.LongType
                    defaultValue = 0L
                }),
            ) { entry ->
                val deviceId = entry.arguments?.getLong("deviceId") ?: 0L
                DeviceEditScreen(
                    deviceId = deviceId,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(
                route = Routes.MAINTENANCE_EDIT,
                arguments = listOf(
                    navArgument("maintenanceId") {
                        type = NavType.LongType
                        defaultValue = 0L
                    },
                    navArgument("deviceId") {
                        type = NavType.LongType
                        defaultValue = 0L
                    },
                ),
            ) { entry ->
                MaintenanceEditScreen(
                    maintenanceId = entry.arguments?.getLong("maintenanceId") ?: 0L,
                    deviceId = entry.arguments?.getLong("deviceId") ?: 0L,
                    onBack = { navController.popBackStack() },
                    onAddDevice = { navController.navigate(Routes.deviceEdit()) },
                )
            }

            composable(
                route = Routes.RECORD_EDIT,
                arguments = listOf(
                    navArgument("recordId") {
                        type = NavType.LongType
                        defaultValue = 0L
                    },
                    navArgument("deviceId") {
                        type = NavType.LongType
                        defaultValue = 0L
                    },
                ),
            ) { entry ->
                RecordEditScreen(
                    recordId = entry.arguments?.getLong("recordId") ?: 0L,
                    deviceId = entry.arguments?.getLong("deviceId") ?: 0L,
                    onBack = { navController.popBackStack() },
                    onAddDevice = { navController.navigate(Routes.deviceEdit()) },
                )
            }
        }
    }
}
