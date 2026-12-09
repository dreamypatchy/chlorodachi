package com.stupid.chlorodachi.ui.deviceControl

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.stupid.chlorodachi.R
import com.stupid.chlorodachi.data.ChlorodachiRepository
import com.stupid.chlorodachi.data.Datasource
import com.stupid.chlorodachi.ui.components.ScreenBackTopBar
import com.stupid.chlorodachi.ui.device.DeviceListItem
import com.stupid.chlorodachi.ui.device.DeviceUiModel
import com.stupid.chlorodachi.ui.device.toUiModels
import com.stupid.chlorodachi.ui.common.repositoryViewModel
import com.stupid.chlorodachi.ui.theme.ChlorodachiTheme

@Composable
fun DeviceControlRoute(
    repository: ChlorodachiRepository,
    onBackClick: () -> Unit,
    onSearchClick: () -> Unit,
    onDeviceClick: (String) -> Unit
) {
    val viewModel = repositoryViewModel(repository) { DeviceControlViewModel(repository) }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DeviceControlScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onSearchClick = onSearchClick,
        onDeviceClick = onDeviceClick,
        onDeviceStateChange = viewModel::setDeviceState,
        onDeviceLevelChange = viewModel::setDeviceLevel,
        onClearControlError = viewModel::clearControlError
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceControlScreen(
    uiState: DeviceControlUiState,
    onBackClick: () -> Unit,
    onSearchClick: () -> Unit,
    onDeviceClick: (String) -> Unit,
    onDeviceStateChange: (String, Boolean) -> Unit = { _, _ -> },
    onDeviceLevelChange: (String, Double) -> Unit = { _, _ -> },
    onClearControlError: () -> Unit = {}
) {
    Surface(
        modifier = Modifier.fillMaxSize()
    ) {
        val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
        val listState = rememberLazyListState()
        var selectedDeviceSerial by remember { mutableStateOf<String?>(null) }
        val selectedDevice = uiState.devices.firstOrNull {
            it.serialNumber == selectedDeviceSerial
        }

        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                ScreenBackTopBar(
                    title = stringResource(R.string.device_control_screen_title),
                    onBackClick = onBackClick,
                    onSearchClick = onSearchClick,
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
                DeviceControlContents(
                    devices = uiState.devices,
                    listState = listState,
                    onDeviceClick = { device ->
                        selectedDeviceSerial = device.serialNumber
                        onDeviceClick(device.serialNumber)
                    },
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                )
            }
        }

        if (selectedDevice != null) {
            ModalBottomSheet(
                onDismissRequest = {
                    selectedDeviceSerial = null
                    onClearControlError()
                }
            ) {
                DeviceControlSheet(
                    device = selectedDevice,
                    isUpdating = uiState.isUpdatingDevice,
                    error = uiState.controlError,
                    onStateChange = { onDeviceStateChange(selectedDevice.serialNumber, it) },
                    onLevelChange = { onDeviceLevelChange(selectedDevice.serialNumber, it) }
                )
            }
        }
    }
}

@Composable
private fun DeviceControlSheet(
    device: DeviceUiModel,
    isUpdating: Boolean,
    error: String?,
    onStateChange: (Boolean) -> Unit,
    onLevelChange: (Double) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(device.name, style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
        Text(
            device.zoneName ?: stringResource(R.string.no_data_long),
            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium
        )
        Text(
            device.serialNumber,
            style = androidx.compose.material3.MaterialTheme.typography.bodySmall
        )

        if (device.actionType == com.stupid.chlorodachi.model.ActionType.LEVEL) {
            var levelText by remember(device.serialNumber, device.level) {
                mutableStateOf(device.level?.toString().orEmpty())
            }
            val level = levelText.replace(',', '.').toDoubleOrNull()
            OutlinedTextField(
                value = levelText,
                onValueChange = { levelText = it },
                label = { Text(stringResource(R.string.device_control_sheet_level)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                enabled = !isUpdating,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { level?.let(onLevelChange) },
                enabled = level != null && !isUpdating,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.device_control_sheet_apply))
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    stringResource(R.string.device_control_sheet_power),
                    style = androidx.compose.material3.MaterialTheme.typography.bodyLarge
                )
                Switch(
                    checked = device.enabled ?: device.activated,
                    onCheckedChange = onStateChange,
                    enabled = !isUpdating
                )
            }
        }

        if (error != null) {
            Text(
                text = error.ifBlank { stringResource(R.string.device_control_sheet_error) },
                color = androidx.compose.material3.MaterialTheme.colorScheme.error,
                style = androidx.compose.material3.MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
fun DeviceControlContents(
    devices: List<DeviceUiModel>,
    listState: LazyListState,
    onDeviceClick: (DeviceUiModel) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        state = listState,
        modifier = modifier.padding(horizontal = 8.dp),
        contentPadding = PaddingValues(bottom = 112.dp)
    ) {
        itemsIndexed(devices, key = { _, device -> device.serialNumber }) { index, device ->
            DeviceListItem(
                device = device,
                shape = RoundedCornerShape(
                    topStart = if (index == 0) 16.dp else 4.dp,
                    topEnd = if (index == 0) 16.dp else 4.dp,
                    bottomStart = if (index == devices.lastIndex) 16.dp else 4.dp,
                    bottomEnd = if (index == devices.lastIndex) 16.dp else 4.dp
                ),
                onClick = { onDeviceClick(device) }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DeviceControlScreenPreview() {
    val datasource = Datasource()
    val zones = datasource.loadDemoZones()
    ChlorodachiTheme {
        DeviceControlScreen(
            uiState = DeviceControlUiState(
                isLoading = false,
                devices = datasource.loadDemoDevices().toUiModels(zones)
            ),
            onBackClick = {},
            onSearchClick = {},
            onDeviceClick = {},
            onDeviceStateChange = { _, _ -> },
            onDeviceLevelChange = { _, _ -> }
        )
    }
}