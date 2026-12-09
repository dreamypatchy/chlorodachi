package com.stupid.chlorodachi

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.stupid.chlorodachi.R
import com.stupid.chlorodachi.data.NetworkChlorodachiRepository
import com.stupid.chlorodachi.ui.dashboard.DashboardRoute
import com.stupid.chlorodachi.ui.deviceControl.DeviceControlRoute
import com.stupid.chlorodachi.ui.devices.DevicesRoute
import com.stupid.chlorodachi.ui.history.HistoryRoute
import com.stupid.chlorodachi.ui.login.LoginRoute
import com.stupid.chlorodachi.ui.notifications.NotificationsRoute
import com.stupid.chlorodachi.ui.settings.SettingsRoute
import com.stupid.chlorodachi.ui.common.repositoryViewModel
import com.stupid.chlorodachi.ui.session.SessionViewModel
import com.stupid.chlorodachi.ui.zones.ZonesRoute

enum class ChlorodachiScreen {
    Login,
    Dashboard,
    Devices,
    History,
    Zones,
    DeviceControl,
    Notifications,
    Settings
}

private data class BottomNavigationDestination(
    val screen: ChlorodachiScreen,
    @StringRes val label: Int,
    @DrawableRes val icon: Int
)

private val bottomNavigationDestinations = listOf(
    BottomNavigationDestination(
        screen = ChlorodachiScreen.Dashboard,
        label = R.string.dashboard_screen_title,
        icon = R.drawable.ic_dashboard
    ),
    BottomNavigationDestination(
        screen = ChlorodachiScreen.Devices,
        label = R.string.devices_screen_title,
        icon = R.drawable.ic_device
    ),
    BottomNavigationDestination(
        screen = ChlorodachiScreen.History,
        label = R.string.history_screen_title,
        icon = R.drawable.ic_chart
    )
)

@Composable
fun ChlorodachiApp() {
    val navController = rememberNavController()
    val repository = remember { NetworkChlorodachiRepository() }
    val sessionViewModel = repositoryViewModel(repository) { SessionViewModel(repository) }
    val sessionUiState by sessionViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentRoute by navController.currentBackStackEntryAsState()
    val currentScreen = currentRoute?.destination?.route
    val showBottomBar = bottomNavigationDestinations.any { it.screen.name == currentScreen }

    LaunchedEffect(sessionUiState.refreshError) {
        sessionUiState.refreshError?.let { error ->
            snackbarHostState.showSnackbar(error)
            sessionViewModel.clearRefreshError()
        }
    }

    LaunchedEffect(sessionUiState.logoutError) {
        sessionUiState.logoutError?.let { error ->
            snackbarHostState.showSnackbar(error)
            sessionViewModel.clearLogoutError()
        }
    }

    DisposableEffect(lifecycleOwner, sessionViewModel) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> sessionViewModel.startPolling()
                Lifecycle.Event.ON_STOP -> sessionViewModel.stopPolling()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            sessionViewModel.stopPolling()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                AppBottomNavigationBar(
                    currentScreen = currentScreen,
                    onDestinationClick = { destination ->
                        navController.navigate(destination.name) {
                            popUpTo(ChlorodachiScreen.Dashboard.name) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ChlorodachiScreen.Login.name,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(route = ChlorodachiScreen.Login.name) {
                LoginRoute(
                    repository = repository,
                    onConnected = {
                        sessionViewModel.startPolling()
                        navController.navigate(ChlorodachiScreen.Dashboard.name) {
                            popUpTo(ChlorodachiScreen.Login.name) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(route = ChlorodachiScreen.Dashboard.name) {
                DashboardRoute(
                    repository = repository,
                    onZoneClick = { navController.navigate(ChlorodachiScreen.Zones.name) },
                    onSeeAllClick = { navController.navigate(ChlorodachiScreen.Zones.name) },
                    onNotificationsClick = { navController.navigate(ChlorodachiScreen.Notifications.name) },
                    onSettingsClick = { navController.navigate(ChlorodachiScreen.Settings.name) }
                )
            }
            composable(route = ChlorodachiScreen.Devices.name) {
                DevicesRoute(
                    repository = repository,
                    onSeeAllClick = { navController.navigate(ChlorodachiScreen.DeviceControl.name) },
                    onNotificationsClick = { navController.navigate(ChlorodachiScreen.Notifications.name) },
                    onSettingsClick = { navController.navigate(ChlorodachiScreen.Settings.name) }
                )
            }
            composable(route = ChlorodachiScreen.History.name) {
                HistoryRoute(
                    repository = repository,
                    onGraphsClick = {},
                    onNotificationsClick = { navController.navigate(ChlorodachiScreen.Notifications.name) },
                    onSettingsClick = { navController.navigate(ChlorodachiScreen.Settings.name) }
                )
            }
            composable(route = ChlorodachiScreen.Zones.name) {
                ZonesRoute(
                    repository = repository,
                    onBackClick = { navController.popBackStack() },
                    onSearchClick = {}
                )
            }
            composable(route = ChlorodachiScreen.DeviceControl.name) {
                DeviceControlRoute(
                    repository = repository,
                    onBackClick = { navController.popBackStack() },
                    onSearchClick = {},
                    onDeviceClick = {}
                )
            }
            composable(route = ChlorodachiScreen.Notifications.name) {
                NotificationsRoute(
                    repository = repository,
                    onBackClick = { navController.popBackStack() },
                    onSearchClick = {},
                    onNotificationClick = {}
                )
            }
            composable(route = ChlorodachiScreen.Settings.name) {
                SettingsRoute(
                    onBackClick = { navController.popBackStack() },
                    onSearchClick = {},
                    onLogoutClick = {
                        sessionViewModel.logout {
                            navController.navigate(ChlorodachiScreen.Login.name) {
                                popUpTo(ChlorodachiScreen.Dashboard.name) {
                                    inclusive = true
                                }
                                launchSingleTop = true
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun AppBottomNavigationBar(
    currentScreen: String?,
    onDestinationClick: (ChlorodachiScreen) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 0.dp
    ) {
        bottomNavigationDestinations.forEach { destination ->
            val selected = currentScreen == destination.screen.name

            NavigationBarItem(
                selected = selected,
                onClick = { onDestinationClick(destination.screen) },
                icon = {
                    Icon(
                        painter = painterResource(destination.icon),
                        contentDescription = stringResource(destination.label)
                    )
                },
                label = { Text(stringResource(destination.label)) },
                alwaysShowLabel = true,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}
