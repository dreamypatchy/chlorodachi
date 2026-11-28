package com.stupid.chlorodachi.ui.zones.form

class ZoneFormActions(
    val onNameChange: (String) -> Unit = {},
    val onPlantChange: (String) -> Unit = {},
    val onXChange: (Double) -> Unit = {},
    val onYChange: (Double) -> Unit = {},
    val onWChange: (Double) -> Unit = {},
    val onHChange: (Double) -> Unit = {},
    val onMinIlluminanceChange: (Double) -> Unit = {},
    val onMaxIlluminanceChange: (Double) -> Unit = {},
    val onValidTemperatureChange: (ClosedFloatingPointRange<Double>) -> Unit = {},
    val onValidHumidityChange: (ClosedFloatingPointRange<Double>) -> Unit = {},
    val onValidMoistureChange: (ClosedFloatingPointRange<Double>) -> Unit = {},
)