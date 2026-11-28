package com.stupid.chlorodachi.ui.zones.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.RangeSliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun ZoneDataRangeSlider(
    title: String,
    value: ClosedFloatingPointRange<Double>,
    bounds: ClosedFloatingPointRange<Double>,
    stepSize: Double,
    onValueChangeFinished: (ClosedFloatingPointRange<Double>) -> Unit,
    modifier: Modifier = Modifier,
    valueLabel: (Double) -> String = { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() },
) {
    val steps = ((bounds.endInclusive - bounds.start) / stepSize).roundToInt() - 1
    val trackRange = bounds.start.toFloat()..bounds.endInclusive.toFloat()

    fun Float.toCleanDouble(): Double =
        bounds.start + ((this - bounds.start) / stepSize.toFloat()).roundToInt() * stepSize

    val state = rememberSaveable(
        steps, trackRange,
        saver = RangeSliderState.Saver(steps, trackRange),
    ) {
        RangeSliderState(
            startValue = value.start.toFloat(),
            endValue = value.endInclusive.toFloat(),
            steps = steps,
            trackRange = trackRange,
        )
    }

    LaunchedEffect(value) {
        if (state.startValue != value.start.toFloat()) state.startValue = value.start.toFloat()
        if (state.endValue != value.endInclusive.toFloat()) state.endValue = value.endInclusive.toFloat()
    }

    val currentOnFinished by rememberUpdatedState(onValueChangeFinished)
    val span = trackRange.endInclusive - trackRange.start
    val startFraction = (state.startValue - trackRange.start) / span
    val endFraction = (state.endValue - trackRange.start) / span

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall
        )

        Box(Modifier.fillMaxWidth()) {
            ThumbLabel(startFraction, valueLabel(state.startValue.toCleanDouble()))
            ThumbLabel(endFraction, valueLabel(state.endValue.toCleanDouble()))
        }

        RangeSlider(
            state = state,
            onValueChange = { range ->
                state.startValue = range.start
                state.endValue = range.endInclusive
            },
            onValueChangeFinished = {
                currentOnFinished(
                    state.startValue.toCleanDouble()..state.endValue.toCleanDouble()
                )
            },
            modifier = Modifier.fillMaxWidth(),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                valueLabel(bounds.start),
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                valueLabel(bounds.endInclusive),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
fun ZoneDataTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
    )
}

@Composable
fun ZoneDataDoubleField(
    value: Double,
    onValueChange: (Double) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    var text by remember { mutableStateOf(value.toString()) }

    LaunchedEffect(value) {
        if (text.toDoubleOrNull() != value) {
            text = value.toString()
        }
    }

    OutlinedTextField(
        value = text,
        onValueChange = { input ->
            if (input.isEmpty() || input.matches(Regex("^-?\\d*[.,]?\\d*$"))) {
                text = input
                input.replace(',', '.').toDoubleOrNull()?.let(onValueChange)
            }
        },
        modifier = modifier,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
    )
}

@Composable
private fun ThumbLabel(
    fraction: Float,
    text: String,
    thumbWidth: Dp = 4.dp
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        maxLines = 1,
        modifier = Modifier.layout { measurable, constraints ->
            val placeable = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
            val thumbPx = thumbWidth.roundToPx()
            val center = thumbPx / 2f + fraction * (constraints.maxWidth - thumbPx)
            val x = (center - placeable.width / 2f).roundToInt()
                .coerceIn(0, (constraints.maxWidth - placeable.width).coerceAtLeast(0))
            layout(constraints.maxWidth, placeable.height) {
                placeable.place(x, 0)
            }
        }
    )
}