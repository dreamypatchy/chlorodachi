package com.stupid.chlorodachi.ui.zone

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.stupid.chlorodachi.R
import android.graphics.BitmapFactory
import kotlinx.coroutines.CancellationException

@Composable
fun ZoneTile(
    zone: ZoneUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    imageBytes: ByteArray? = null,
    loadZoneImage: (suspend (String) -> Unit)? = null
) {
    val zoneImage = remember(imageBytes) {
        imageBytes?.let { BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap() }
    }
    var imageLoadFailed by remember(zone.id) { mutableStateOf(false) }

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

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .clickable(onClick = onClick)
    ) {
        if (zoneImage != null) {
            Image(
                bitmap = zoneImage,
                contentDescription = zone.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Image(
                painterResource(R.drawable.ic_launcher_background),
                contentDescription = zone.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        if (imageLoadFailed) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.error.copy(alpha = 0.18f))
            )
        }
        if (zone.needsAttention) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, MaterialTheme.colorScheme.error)
                        )
                    )
            )
        }
    }
}