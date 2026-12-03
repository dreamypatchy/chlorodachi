package com.stupid.chlorodachi.ui.devices

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.stupid.chlorodachi.R
import com.stupid.chlorodachi.data.ChlorodachiRepository
import com.stupid.chlorodachi.data.Datasource
import com.stupid.chlorodachi.ui.components.ScreenTopBar
import com.stupid.chlorodachi.ui.components.SectionHeader
import com.stupid.chlorodachi.ui.components.SegmentedListCarousel
import com.stupid.chlorodachi.ui.device.DeviceListItem
import com.stupid.chlorodachi.ui.device.DeviceUiModel
import com.stupid.chlorodachi.ui.device.toUiModels
import com.stupid.chlorodachi.ui.common.repositoryViewModel
import com.stupid.chlorodachi.ui.theme.ChlorodachiTheme

@Composable
fun DevicesRoute(
    repository: ChlorodachiRepository,
    onSeeAllClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val viewModel = repositoryViewModel(repository) { DevicesViewModel(repository) }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DevicesScreen(
        uiState = uiState,
        onSeeAllClick = onSeeAllClick,
        onNotificationsClick = onNotificationsClick,
        onSettingsClick = onSettingsClick
    )
}

@Composable
fun DevicesScreen(
    uiState: DevicesUiState,
    onSeeAllClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxSize()
    ) {
        val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())

        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                ScreenTopBar(
                    title = stringResource(R.string.devices_screen_title),
                    onNotificationsClick = onNotificationsClick,
                    onSettingsClick = onSettingsClick,
                    scrollBehavior = scrollBehavior
                )
            }
        ) { innerPadding ->
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                DevicesContents(
                    devices = uiState.devices,
                    automations = uiState.automations,
                    onSeeAllClick = onSeeAllClick,
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                )
            }
        }
    }
}

@Composable
fun DevicesContents(
    devices: List<DeviceUiModel>,
    automations: List<AutomationUiModel>,
    onSeeAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier.padding(horizontal = 8.dp)) {
        item {
            DevicesHeader(
                onSeeAllClick = onSeeAllClick
            )
        }
        item {
            SegmentedListCarousel(
                items = devices,
                modifier = Modifier
            ) { device, shape ->
                DeviceListItem(
                    device = device,
                    shape = shape,
                    onClick = {}
                )
            }
        }
        item {
            AutomationHeader(
                onSeeAllClick = onSeeAllClick
            )
        }
        item {
            SegmentedListCarousel(
                items = automations,
                modifier = Modifier
            ) { automation, shape ->
                AutomationListItem(
                    automation = automation,
                    shape = shape,
                    onClick = {}
                )
            }
        }
    }
}

@Composable
fun DevicesHeader(
    onSeeAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SectionHeader(
        title = stringResource(R.string.devices_screen_devices_section_title),
        onSeeAllClick = onSeeAllClick,
        modifier = modifier.padding(horizontal = 8.dp)
    )
}

@Composable
fun AutomationHeader(
    onSeeAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SectionHeader(
        title = stringResource(R.string.devices_screen_automation_section_title),
        onSeeAllClick = onSeeAllClick,
        modifier = modifier.padding(horizontal = 8.dp)
    )
}

@Preview(showBackground = true)
@Composable
fun DevicesScreenPreview() {
    ChlorodachiTheme {
        DevicesScreen(
            uiState = DevicesUiState(
                isLoading = false,
                devices = Datasource().loadDemoDevices().toUiModels(Datasource().loadDemoZones()),
                automations = Datasource().loadDemoAutomations().toUiModels(Datasource().loadDemoZones())
            ),
            onSeeAllClick = {},
            onNotificationsClick = {},
            onSettingsClick = {}
        )
    }
}