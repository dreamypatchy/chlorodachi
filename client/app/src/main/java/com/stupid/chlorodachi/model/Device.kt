package com.stupid.chlorodachi.model

enum class DeviceRole { ACTUATOR, SENSOR }
enum class ActionType { SWITCH, LEVEL }

data class SensorConfig(
    val metric: Metric,
    val lastValue: Double? = null,
    val lastUpdate: Int? = null
)

data class ActuatorConfig(
    val actionType: ActionType = ActionType.SWITCH,
    val enabled: Boolean = false,
    val level: Double = 0.0
)

data class Device(
    val serialNumber: String,
    val deviceType: String? = null,
    val name: String = deviceType.toString(),
    val deviceRole: DeviceRole,
    val activated: Boolean = false,
    val activationDate: Int? = null,
    val sensorConfig: SensorConfig? = null,
    val actuatorConfig: ActuatorConfig? = null
)