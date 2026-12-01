package com.stupid.chlorodachi.ui.devices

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
import com.stupid.chlorodachi.model.AutomationBlockReason
import com.stupid.chlorodachi.model.Metric
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun AutomationListItem(
    automation: AutomationUiModel,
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
                painter = automation.leadingIcon(),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp),
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = automation.zoneName ?: stringResource(R.string.no_data_long),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = automation.name,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = automation.supportingText(),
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
internal fun AutomationUiModel.leadingIcon(): Painter = when (metric) {
    Metric.TEMPERATURE -> painterResource(R.drawable.ic_thermostat)
    Metric.MOISTURE, Metric.HUMIDITY -> painterResource(R.drawable.ic_water_drop)
    Metric.ILLUMINANCE -> painterResource(R.drawable.ic_light_mode)
}

@Composable
internal fun AutomationUiModel.supportingText(): String {
    blockedReason?.let { reason ->
        val reasonText = when (reason) {
            AutomationBlockReason.NO_WATER -> stringResource(R.string.automation_blocked_no_water)
        }
        return stringResource(R.string.automation_cant_run, reasonText)
    }

    lastRun?.let { return stringResource(R.string.automation_last_run, formatTime(it)) }

    return if (enabled) {
        stringResource(R.string.device_enabled_true)
    } else {
        stringResource(R.string.device_enabled_false)
    }
}

private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

private fun formatTime(epochSeconds: Int): String =
    Instant.ofEpochSecond(epochSeconds.toLong())
        .atZone(ZoneId.systemDefault())
        .format(timeFormatter)