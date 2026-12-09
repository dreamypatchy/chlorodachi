package com.stupid.chlorodachi.ui.device

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.stupid.chlorodachi.R
import com.stupid.chlorodachi.model.Metric
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun DeviceListItem(
    device: DeviceUiModel,
    shape: Shape,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    Surface(
        onClick = onClick,
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.fillMaxSize(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                painter = device.leadingIcon(),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp),
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = device.zoneName ?: stringResource(R.string.no_data_long),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = device.name,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = device.supportingText(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Icon(
                painter = painterResource(R.drawable.ic_arrow_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
internal fun DeviceUiModel.leadingIcon(): Painter = when (deviceType) {
    "temperature" -> painterResource(R.drawable.ic_thermostat)
    "humidity", "moisture" -> painterResource(R.drawable.ic_water_drop)
    "illuminance" -> painterResource(R.drawable.ic_light_mode)
    "irrigation" -> painterResource(R.drawable.ic_shower)
    "lamp" -> painterResource(R.drawable.ic_lightbulb)
    "thermostat", "termostat" -> painterResource(R.drawable.ic_thermostat)
    else -> painterResource(R.drawable.ic_sensors)
}

@Composable
private fun DeviceUiModel.supportingText(): String {
    if (enabled != null || level != null) {
        return when {
            enabled != true -> stringResource(R.string.device_enabled_false)
            deviceType in setOf("thermostat", "termostat") && level != null ->
                stringResource(R.string.device_actuator_with_temperature, level.toInt())
            deviceType == "lamp" && level != null ->
                stringResource(R.string.device_actuator_with_illuminance, level.toInt())
            level != null && level > 0.0 ->
                stringResource(R.string.device_actuator_with_level_info, (level * 100).toInt())
            else -> stringResource(R.string.device_enabled_true)
        }
    }

    if (!activated) return stringResource(R.string.device_activated_false)

    if (lastValue != null) {
        val unit = when (metric) {
            Metric.TEMPERATURE -> "°C"
            Metric.HUMIDITY, Metric.MOISTURE -> "%"
            Metric.ILLUMINANCE -> "lx"
            null -> when (deviceType) {
                "temperature" -> "°C"
                "humidity", "moisture" -> "%"
                "illuminance" -> "lx"
                else -> ""
            }
        }
        val value = "${lastValue.toInt()} $unit"
        return lastUpdate?.let { stringResource(R.string.device_sensor_with_last_update_info, value, formatTime(it)) } ?: value
    }

    return stringResource(R.string.device_enabled_false)
}

private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

private fun formatTime(epochSeconds: Int): String =
    Instant.ofEpochSecond(epochSeconds.toLong())
        .atZone(ZoneId.systemDefault())
        .format(timeFormatter)