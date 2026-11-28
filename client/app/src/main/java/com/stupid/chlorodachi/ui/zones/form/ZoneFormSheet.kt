package com.stupid.chlorodachi.ui.zones.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.stupid.chlorodachi.R
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val ZONE_FORM_ROW_SPACING = 32.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZoneFormSheet(
    state: ZoneFormUiState,
    actions: ZoneFormActions,
    confirmText: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )
    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        ZoneFormContent(
            state = state,
            actions = actions,
            confirmText = confirmText,
            onConfirmClick = {
                scope.launch { sheetState.hide() }.invokeOnCompletion {
                    if (!sheetState.isVisible) onConfirm()
                }
            },
        )
    }
}

@Composable
fun ZoneFormContent(
    state: ZoneFormUiState,
    actions: ZoneFormActions,
    confirmText: String,
    onConfirmClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ZoneDataTextField(
                value = state.name,
                onValueChange = actions.onNameChange,
                label = stringResource(R.string.zones_screen_zone_dialog_zone_name),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            ZoneDataTextField(
                value = state.plant,
                onValueChange = actions.onPlantChange,
                label = stringResource(R.string.zones_screen_zone_dialog_plant),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ZONE_FORM_ROW_SPACING)
            ) {
                ZoneDataDoubleField(
                    value = state.x,
                    onValueChange = actions.onXChange,
                    label = stringResource(R.string.zones_screen_zone_dialog_x),
                    modifier = Modifier.weight(1f)
                )
                ZoneDataDoubleField(
                    value = state.y,
                    onValueChange = actions.onYChange,
                    label = stringResource(R.string.zones_screen_zone_dialog_y),
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ZONE_FORM_ROW_SPACING)
            ) {
                ZoneDataDoubleField(
                    value = state.w,
                    onValueChange = actions.onWChange,
                    label = stringResource(R.string.zones_screen_zone_dialog_width),
                    modifier = Modifier.weight(1f)
                )
                ZoneDataDoubleField(
                    value = state.h,
                    onValueChange = actions.onHChange,
                    label = stringResource(R.string.zones_screen_zone_dialog_height),
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ZONE_FORM_ROW_SPACING)
            ) {
                ZoneDataDoubleField(
                    value = state.minIlluminance,
                    onValueChange = actions.onMinIlluminanceChange,
                    label = stringResource(R.string.zones_screen_zone_dialog_min_illuminance),
                    modifier = Modifier.weight(1f)
                )
                ZoneDataDoubleField(
                    value = state.maxIlluminance,
                    onValueChange = actions.onMaxIlluminanceChange,
                    label = stringResource(R.string.zones_screen_zone_dialog_max_illuminance),
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            ZoneDataRangeSlider(
                title = stringResource(R.string.zones_screen_zone_dialog_valid_temperature),
                value = state.validTemperature,
                bounds = VALID_TEMPERATURE_RANGE,
                stepSize = 5.0,
                onValueChangeFinished = actions.onValidTemperatureChange,
                valueLabel = { "${it.roundToInt()}°" },
                modifier = Modifier
            )
        }
        item {
            ZoneDataRangeSlider(
                title = stringResource(R.string.zones_screen_zone_dialog_valid_humidity),
                value = state.validHumidity,
                bounds = VALID_HUMIDITY_RANGE,
                stepSize = 5.0,
                onValueChangeFinished = actions.onValidHumidityChange,
                valueLabel = { "${it.roundToInt()}%" },
                modifier = Modifier
            )
        }
        item {
            ZoneDataRangeSlider(
                title = stringResource(R.string.zones_screen_zone_dialog_valid_moisture),
                value = state.validMoisture,
                bounds = VALID_MOISTURE_RANGE,
                stepSize = 5.0,
                onValueChangeFinished = actions.onValidMoistureChange,
                valueLabel = { "${it.roundToInt()}%" },
                modifier = Modifier
            )
        }
        item {
            Button(
                onClick = onConfirmClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(confirmText)
            }
        }
    }
}