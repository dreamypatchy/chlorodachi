package com.stupid.chlorodachi.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ZoneRange(
    @SerialName(value = "max_humidity")
    val maxHumidity: Double,

    @SerialName(value = "min_humidity")
    val minHumidity: Double,

    @SerialName(value = "max_temperature")
    val maxTemperature: Double,

    @SerialName(value = "min_temperature")
    val minTemperature: Double,

    @SerialName(value = "max_moisture")
    val maxMoisture: Double,

    @SerialName(value = "min_moisture")
    val minMoisture: Double,

    @SerialName(value = "max_illuminance")
    val maxIlluminance: Double,

    @SerialName(value = "min_illuminance")
    val minIlluminance: Double
)
