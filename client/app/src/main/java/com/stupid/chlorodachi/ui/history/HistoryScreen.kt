package com.stupid.chlorodachi.ui.history

import android.text.format.DateUtils
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.stupid.chlorodachi.data.ChlorodachiRepository
import com.stupid.chlorodachi.R
import com.stupid.chlorodachi.data.Datasource
import com.stupid.chlorodachi.model.Metric
import com.stupid.chlorodachi.ui.common.repositoryViewModel
import com.stupid.chlorodachi.ui.components.ScreenTopBar
import com.stupid.chlorodachi.ui.components.SectionHeader
import com.stupid.chlorodachi.ui.device.leadingIcon
import com.stupid.chlorodachi.ui.theme.ChlorodachiTheme
import com.stupid.chlorodachi.ui.theme.LocalGraphColors
import ir.ehsannarmani.compose_charts.models.HorizontalIndicatorProperties
import ir.ehsannarmani.compose_charts.models.LabelHelperProperties
import ir.ehsannarmani.compose_charts.LineChart
import ir.ehsannarmani.compose_charts.models.Line

@Composable
fun HistoryRoute(
    repository: ChlorodachiRepository,
    onGraphsClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val viewModel = repositoryViewModel(repository) { HistoryViewModel(repository) }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HistoryScreen(
        uiState = uiState,
        onGraphsClick = onGraphsClick,
        onNotificationsClick = onNotificationsClick,
        onSettingsClick = onSettingsClick
    )
}

@Composable
fun HistoryScreen(
    uiState: HistoryUiState,
    onGraphsClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    Surface(modifier = Modifier.fillMaxSize()) {
        val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())

        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                ScreenTopBar(
                    title = stringResource(R.string.history_screen_title),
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
                HistoryContents(
                    events = uiState.events,
                    onGraphsClick = onGraphsClick,
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                )
            }
        }
    }
}

@Composable
fun HistoryContents(
    events: List<EventUiModel>,
    onGraphsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val humidityColor = LocalGraphColors.current.humidity
    val chartTextStyle = MaterialTheme.typography.labelSmall.copy(
        color = MaterialTheme.colorScheme.onSurface
    )
    val humidityLine = remember(humidityColor) {
        listOf(
            Line(
                label = "humidity",
                values = listOf(28.0, 41.0, 5.0, 10.0, 35.0),
                color = SolidColor(humidityColor)
            )
        )
    }

    LazyColumn(modifier = modifier.padding(horizontal = 8.dp)) {
        item {
            GraphsHeader(onSeeAllClick = onGraphsClick)
        }
        item {
            Text(
                "makes no sense!!",
                fontSize = 24.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            LineChart(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp),
                data = humidityLine,
                indicatorProperties = HorizontalIndicatorProperties(
                    textStyle = chartTextStyle
                ),
                labelHelperProperties = LabelHelperProperties(
                    textStyle = chartTextStyle
                )
            )
        }
        item {
            EventsHeader()
        }
        itemsIndexed(
            items = events,
            key = { _, event -> event.id }
        ) { index, event ->
            EventListItem(
                event = event,
                shape = RoundedCornerShape(
                    topStart = if (index == 0) 16.dp else 4.dp,
                    topEnd = if (index == 0) 16.dp else 4.dp,
                    bottomStart = if (index == events.lastIndex) 16.dp else 4.dp,
                    bottomEnd = if (index == events.lastIndex) 16.dp else 4.dp
                )
            )
        }
    }
}

@Composable
fun GraphsHeader(
    onSeeAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SectionHeader(
        title = stringResource(R.string.history_screen_graphs_section_title),
        onSeeAllClick = onSeeAllClick,
        modifier = modifier.padding(horizontal = 8.dp)
    )
}

@Composable
fun EventsHeader(modifier: Modifier = Modifier) {
    SectionHeader(
        title = stringResource(R.string.history_screen_events_section_title),
        modifier = modifier.padding(horizontal = 8.dp)
    )
}

@Composable
private fun EventListItem(
    event: EventUiModel,
    shape: RoundedCornerShape,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                painter = event.device.leadingIcon(),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = event.zoneName,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Text(
                    text = event.device.name,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = event.supportingText(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }

            Text(
                text = DateUtils.getRelativeTimeSpanString(
                    event.time.toLong() * 1_000,
                    System.currentTimeMillis(),
                    DateUtils.MINUTE_IN_MILLIS
                ).toString(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
internal fun EventUiModel.supportingText(): String {
    val valueText = value?.let {
        val unit = when (metric) {
            Metric.TEMPERATURE -> "°C"
            Metric.HUMIDITY, Metric.MOISTURE -> "%"
            Metric.ILLUMINANCE -> "lx"
            null -> when (device.deviceType) {
                "temperature", "thermostat" -> "°C"
                "humidity", "moisture" -> "%"
                "illuminance" -> "lx"
                else -> ""
            }
        }
        val formattedValue = it.toString().removeSuffix(".0")
        "$formattedValue${if (unit.isEmpty()) "" else " $unit"}"
    }

    return listOfNotNull(state, valueText)
        .joinToString(" ")
        .ifEmpty { stringResource(R.string.no_data_long) }
}

@Preview(showBackground = true)
@Composable
fun HistoryScreenPreview() {
    val datasource = Datasource()
    val zones = datasource.loadDemoZones()
    ChlorodachiTheme {
        HistoryScreen(
            uiState = HistoryUiState(
                isLoading = false,
                events = datasource.loadDemoEvents().toUiModels(zones)
            ),
            onGraphsClick = {},
            onNotificationsClick = {},
            onSettingsClick = {}
        )
    }
}

