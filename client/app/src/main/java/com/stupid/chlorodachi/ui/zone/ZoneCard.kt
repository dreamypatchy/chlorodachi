package com.stupid.chlorodachi.ui.zone

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.stupid.chlorodachi.R
import android.graphics.BitmapFactory
import kotlinx.coroutines.CancellationException
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val zoneUpdateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

@Composable
fun ZoneCard(
    zone: ZoneUiModel,
    zoneInfoType: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    imageBytes: ByteArray? = null,
    loadZoneImage: (suspend (String) -> Unit)? = null,
    onImageClick: (() -> Unit)? = null
) {
    var imageLoadFailed by remember(zone.id) { mutableStateOf(false) }
    val zoneImage = remember(imageBytes) {
        imageBytes?.let { BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap() }
    }
    val imageActionDescription = stringResource(R.string.zone_image_change_description)

    LaunchedEffect(imageBytes) {
        imageLoadFailed = imageBytes != null && zoneImage == null
    }

    LaunchedEffect(zone.id) {
        if (imageBytes == null && loadZoneImage != null) {
            try {
                loadZoneImage(zone.id)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                imageLoadFailed = true
            }
        }
    }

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
                                soilText,
                                zone.lastUpdate?.toLong()?.let(::formatZoneUpdateTime) ?: noData,
                                zone.lastSyncedAt?.let(::formatZoneUpdateTime) ?: noData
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

            Box(
                modifier = Modifier
                    .size(100.dp)
                    .then(
                        if (onImageClick != null) {
                            Modifier
                                .clickable(
                                    role = Role.Button,
                                    onClick = onImageClick
                                )
                                .semantics {
                                    contentDescription = imageActionDescription
                                }
                        } else {
                            Modifier
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                when {
                    zoneImage != null -> Image(
                        bitmap = zoneImage,
                        contentDescription = zone.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    imageLoadFailed -> Text(
                        text = stringResource(R.string.zone_image_load_failed),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    else -> Image(
                        painter = painterResource(R.drawable.ic_launcher_background),
                        contentDescription = zone.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                if (zoneImage == null && !imageLoadFailed && onImageClick != null) {
                    Text(
                        text = stringResource(R.string.zone_image_add_hint),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }

    if (onClick != null) {
        OutlinedCard(onClick = onClick, modifier = cardModifier, content = content)
    } else {
        OutlinedCard(modifier = cardModifier, content = content)
    }
}

private fun formatZoneUpdateTime(epochSeconds: Long): String =
    Instant.ofEpochSecond(epochSeconds)
        .atZone(ZoneId.systemDefault())
        .format(zoneUpdateTimeFormatter)