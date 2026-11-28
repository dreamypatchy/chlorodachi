package com.stupid.chlorodachi.ui.zone

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.stupid.chlorodachi.R

@Composable
fun ZoneCard(
    zone: ZoneUiModel,
    zoneInfoType: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val noData = stringResource(R.string.no_data_short)
    val soilText = when (zone.soilStatus) {
        SoilStatus.DRY -> stringResource(R.string.soil_status_dry)
        SoilStatus.MOIST -> stringResource(R.string.soil_status_moist)
        SoilStatus.WET -> stringResource(R.string.soil_status_wet)
        SoilStatus.UNKNOWN -> noData
    }

    val cardModifier = modifier
        .fillMaxWidth()
        .height(100.dp)
    val content: @Composable ColumnScope.() -> Unit = {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp)
            ) {
                Text(
                    zone.name,
                    style = MaterialTheme.typography.titleMedium,
                )
                when (zoneInfoType) {
                    "measurements" ->
                        Text(
                            stringResource(
                                R.string.dashboard_screen_zones_section_zone_info,
                                zone.temperature?.let { "%.1f°C".format(it) } ?: noData,
                                zone.humidity?.let { "%.0f%%".format(it) } ?: noData,
                                zone.illuminance?.let { "%.0f lx".format(it) } ?: noData,
                                soilText
                            ),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    "coordinates" ->
                        Text(
                            stringResource(
                                R.string.zones_screen_zone_info,
                                zone.gridX,
                                zone.gridY,
                                zone.gridWidth,
                                zone.gridHeight
                            ),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    else ->
                        Text(
                            stringResource(R.string.no_data_long),
                            style = MaterialTheme.typography.bodyMedium
                        )
                }
            }
            Image(
                painter = painterResource(R.drawable.ic_launcher_background),
                contentDescription = zone.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(100.dp)
            )
        }
    }

    if (onClick != null) {
        OutlinedCard(onClick = onClick, modifier = cardModifier, content = content)
    } else {
        OutlinedCard(modifier = cardModifier, content = content)
    }
}