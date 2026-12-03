package com.stupid.chlorodachi.data

import com.stupid.chlorodachi.model.ActionType
import com.stupid.chlorodachi.model.ActuatorConfig
import com.stupid.chlorodachi.model.Automation
import com.stupid.chlorodachi.model.AutomationBlockReason
import com.stupid.chlorodachi.model.Device
import com.stupid.chlorodachi.model.DeviceRole
import com.stupid.chlorodachi.model.Event
import com.stupid.chlorodachi.model.EventLevel
import com.stupid.chlorodachi.model.Metric
import com.stupid.chlorodachi.model.SensorConfig
import com.stupid.chlorodachi.model.TriggerType
import com.stupid.chlorodachi.model.Zone
import com.stupid.chlorodachi.model.ZoneInformation
import com.stupid.chlorodachi.model.ZoneRange

class Datasource {

    private val demoUpdate = 1795883827

    private fun sensor(serial: String, metric: Metric, value: Double): Device {
        val (type, name) = when (metric) {
            Metric.TEMPERATURE -> "temperature" to "Датчик температуры"
            Metric.HUMIDITY -> "humidity" to "Датчик влажности воздуха"
            Metric.MOISTURE -> "moisture" to "Датчик влажности почвы"
            Metric.ILLUMINANCE -> "illuminance" to "Датчик света"
        }
        return Device(
            serialNumber = serial,
            deviceType = type,
            name = name,
            deviceRole = DeviceRole.SENSOR,
            activated = true,
            activationDate = demoUpdate - 86_400 * 30,
            sensorConfig = SensorConfig(
                metric = metric,
                lastValue = value,
                lastUpdate = demoUpdate
            )
        )
    }

    private val demoDevices: List<Device> = listOf(
        // ---- Клубника (zone 1) ----
        sensor("1a", Metric.TEMPERATURE, 5.0),
        sensor("e41b7c3", Metric.HUMIDITY, 50.0),
        sensor("92fa0d6", Metric.MOISTURE, 25.0),
        sensor("3c5d8e1", Metric.ILLUMINANCE, 10000.0),
        Device(
            serialNumber = "cdb9564",
            deviceType = "irrigation",
            name = "Система полива",
            deviceRole = DeviceRole.ACTUATOR,
            activated = true,
            activationDate = 1795880219,
            actuatorConfig = ActuatorConfig(
                actionType = ActionType.SWITCH,
                enabled = false
            )
        ),

        // ---- Помидоры (zone 2) ----
        sensor("bf8d798", Metric.HUMIDITY, 55.0),
        sensor("6dc7250", Metric.TEMPERATURE, 13.0),
        sensor("a03e6b9", Metric.MOISTURE, 50.0),
        sensor("7f21c48", Metric.ILLUMINANCE, 10000.0),
        Device(
            serialNumber = "165c715",
            deviceType = "irrigation",
            name = "Система полива",
            deviceRole = DeviceRole.ACTUATOR,
            activated = true,
            activationDate = 1795883827,
            actuatorConfig = ActuatorConfig(
                actionType = ActionType.SWITCH,
                enabled = true
            )
        ),
        Device(
            serialNumber = "584640d",
            deviceType = "thermostat",
            name = "Термостат",
            deviceRole = DeviceRole.ACTUATOR,
            activated = true,
            activationDate = 1795876619,
            actuatorConfig = ActuatorConfig(
                actionType = ActionType.LEVEL,
                enabled = true,
                level = 13.0
            )
        ),

        // ---- Огурцы (zone 3) ----
        sensor("dab8d80", Metric.ILLUMINANCE, 10000.0),
        sensor("51c9e07", Metric.TEMPERATURE, 7.0),
        sensor("c8a4f32", Metric.HUMIDITY, 65.0),
        sensor("0d96b5a", Metric.MOISTURE, 65.0),

        // ---- Картофель (zone 4) ----
        sensor("b7e2491", Metric.TEMPERATURE, 5.0),
        sensor("28d0fa6", Metric.HUMIDITY, 55.0),
        sensor("f3a85c0", Metric.MOISTURE, 30.0),
        sensor("64b1d9e", Metric.ILLUMINANCE, 10000.0),

        // ---- Дыни (zone 5) ----
        sensor("9ae6073", Metric.TEMPERATURE, 16.0),
        sensor("1c4f8b5", Metric.HUMIDITY, 55.0),
        sensor("d52e7a8", Metric.MOISTURE, 55.0),
        sensor("47a9c1f", Metric.ILLUMINANCE, 10000.0),

        // ---- Базилик (zone 6) ----
        sensor("e08b3d4", Metric.TEMPERATURE, 19.0),
        sensor("5f7a216", Metric.HUMIDITY, 55.0),
        sensor("8c13e9b", Metric.MOISTURE, 55.0),
        sensor("a6d4f70", Metric.ILLUMINANCE, 10000.0),

        // ---- Арбузы (zone 7) ----
        sensor("3b95c2e", Metric.TEMPERATURE, 19.0),
        sensor("f1d8604", Metric.HUMIDITY, 55.0),
        sensor("7e2a4b9", Metric.MOISTURE, 55.0),
        sensor("c94f0d3", Metric.ILLUMINANCE, 10000.0),
        Device(
            serialNumber = "dce201b",
            deviceType = "lamp",
            name = "Лампа",
            deviceRole = DeviceRole.ACTUATOR,
            activated = true,
            activationDate = 1795869419,
            actuatorConfig = ActuatorConfig(
                actionType = ActionType.LEVEL,
                enabled = true,
                level = 0.8
            )
        ),
    )

    private fun devicesOf(vararg serials: String): List<Device> =
        serials.map { serial -> demoDevices.first { it.serialNumber == serial } }

    private fun device(serial: String): Device =
        demoDevices.first { it.serialNumber == serial }

    fun loadDemoZones(): List<Zone> {
        return listOf(
            Zone(
                id = "1_f9f354faa93872",
                name = "Клубника",
                x = 5.0,
                y = 1.0,
                w = 1.0,
                h = 2.0,
                devices = devicesOf("1a", "e41b7c3", "92fa0d6", "3c5d8e1", "cdb9564"),
                zoneInformation = ZoneInformation(
                    plant = "fragaria x ananassa",
                    temperature = 5.0,
                    humidity = 50.0,
                    moisture = 25.0,
                    illuminance = 10000.0,
                    ranges = ZoneRange(
                        temperature = 8.0..32.0,
                        humidity = 40.0..80.0,
                        moisture = 25.0..80.0,
                        illuminance = 4000.0..60000.0
                    ),
                    automation = listOf(
                        Automation(
                            name = "Поддержание влаги почвы",
                            enabled = true,
                            metric = Metric.MOISTURE,
                            triggerSensor = device("92fa0d6"),
                            actuator = device("cdb9564"),
                            triggerType = TriggerType.LESS_EQUAL,
                            triggerValue = 25.0,
                            targetValue = 50.0,
                            lastRun = null,
                            blockedReason = AutomationBlockReason.NO_WATER
                        )
                    )
                )
            ),
            Zone(
                id = "2_a7bd5faf4d1dc1",
                name = "Помидоры",
                x = 1.0,
                y = 1.0,
                w = 2.0,
                h = 2.0,
                devices = devicesOf("bf8d798", "6dc7250", "a03e6b9", "7f21c48", "165c715", "584640d"),
                zoneInformation = ZoneInformation(
                    plant = "tomato master no. 2 f1",
                    temperature = 13.0,
                    humidity = 55.0,
                    moisture = 50.0,
                    illuminance = 10000.0,
                    ranges = ZoneRange(
                        temperature = 10.0..32.0,
                        humidity = 30.0..70.0,
                        moisture = 20.0..65.0,
                        illuminance = 3500.0..130000.0
                    ),
                    automation = listOf(
                        Automation(
                            name = "Поддержание влаги почвы",
                            enabled = true,
                            metric = Metric.MOISTURE,
                            triggerSensor = device("a03e6b9"),
                            actuator = device("165c715"),
                            triggerType = TriggerType.LESS_EQUAL,
                            triggerValue = 20.0,
                            targetValue = 50.0,
                            lastRun = demoUpdate - 60 // 1 min ago
                        ),
                        Automation(
                            name = "Поддержание температуры воздуха",
                            enabled = true,
                            metric = Metric.TEMPERATURE,
                            triggerSensor = device("6dc7250"),
                            actuator = device("584640d"),
                            triggerType = TriggerType.LESS_EQUAL,
                            triggerValue = 10.0,
                            targetValue = 13.0,
                            lastRun = demoUpdate - 2 * 3_600 // 2 h ago
                        )
                    )
                )
            ),
            Zone(
                id = "3_a7bd5faf4d1dc1",
                name = "Огурцы",
                x = 3.0,
                y = 1.0,
                w = 2.0,
                h = 1.0,
                devices = devicesOf("dab8d80", "51c9e07", "c8a4f32", "0d96b5a"),
                zoneInformation = ZoneInformation(
                    plant = "cucumber bon odori f1",
                    temperature = 7.0,
                    humidity = 65.0,
                    moisture = 65.0,
                    illuminance = 10000.0,
                    ranges = ZoneRange(
                        temperature = 6.0..35.0,
                        humidity = 30.0..80.0,
                        moisture = 25.0..75.0,
                        illuminance = 3500.0..85000.0
                    )
                )
            ),
            Zone(
                id = "4_a7bd5faf4d1dc1",
                name = "Картофель",
                x = 3.0,
                y = 2.0,
                w = 2.0,
                h = 1.0,
                devices = devicesOf("b7e2491", "28d0fa6", "f3a85c0", "64b1d9e"),
                zoneInformation = ZoneInformation(
                    plant = "solanum tuberosum",
                    temperature = 5.0,
                    humidity = 55.0,
                    moisture = 30.0,
                    illuminance = 10000.0,
                    ranges = ZoneRange(
                        temperature = 5.0..35.0,
                        humidity = 30.0..80.0,
                        moisture = 20.0..65.0,
                        illuminance = 3500.0..80000.0
                    )
                )
            ),
            Zone(
                id = "5_a7bd5faf4d1dc1",
                name = "Дыни",
                x = 1.0,
                y = 3.0,
                w = 1.0,
                h = 1.0,
                devices = devicesOf("9ae6073", "1c4f8b5", "d52e7a8", "47a9c1f"),
                zoneInformation = ZoneInformation(
                    plant = "galia melon fandango f1 (trf11)",
                    temperature = 16.0,
                    humidity = 55.0,
                    moisture = 55.0,
                    illuminance = 10000.0,
                    ranges = ZoneRange(
                        temperature = 5.0..35.0,
                        humidity = 30.0..80.0,
                        moisture = 15.0..60.0,
                        illuminance = 4000.0..80000.0
                    )
                )
            ),
            Zone(
                id = "6_a7bd5faf4d1dc1",
                name = "Базилик",
                x = 2.0,
                y = 3.0,
                w = 3.0,
                h = 1.0,
                devices = devicesOf("e08b3d4", "5f7a216", "8c13e9b", "a6d4f70"),
                zoneInformation = ZoneInformation(
                    plant = "ocimum basilicum",
                    temperature = 19.0,
                    humidity = 55.0,
                    moisture = 55.0,
                    illuminance = 10000.0,
                    ranges = ZoneRange(
                        temperature = 8.0..32.0,
                        humidity = 30.0..80.0,
                        moisture = 15.0..60.0,
                        illuminance = 2500.0..60000.0
                    )
                )
            ),
            Zone(
                id = "7_a7bd5faf4d1dc1",
                name = "Арбузы",
                x = 5.0,
                y = 3.0,
                w = 1.0,
                h = 1.0,
                devices = devicesOf("3b95c2e", "f1d8604", "7e2a4b9", "c94f0d3", "dce201b"),
                zoneInformation = ZoneInformation(
                    plant = "water melon amphion f1",
                    temperature = 19.0,
                    humidity = 55.0,
                    moisture = 55.0,
                    illuminance = 10000.0,
                    ranges = ZoneRange(
                        temperature = 10.0..40.0,
                        humidity = 30.0..80.0,
                        moisture = 22.0..65.0,
                        illuminance = 4200.0..120000.0
                    ),
                    automation = listOf(
                        Automation(
                            name = "Освещение",
                            enabled = true,
                            metric = Metric.ILLUMINANCE,
                            triggerSensor = device("c94f0d3"),
                            actuator = device("dce201b"),
                            triggerType = TriggerType.LESS_EQUAL,
                            triggerValue = 4_200.0,
                            targetValue = 0.8,
                            lastRun = demoUpdate - 4 * 3_600 // 4 h ago
                        )
                    )
                )
            )
        )
    }

    fun loadDemoDevices(): List<Device> = demoDevices

    fun loadDemoAutomations(): List<Automation> =
        loadDemoZones().flatMap { it.zoneInformation?.automation.orEmpty() }

    fun loadDemoEvents(): List<Event> {
        val zones = loadDemoZones().associateBy { it.name }
        val now = (System.currentTimeMillis() / 1_000).toInt()
        return listOf(
            Event(
                id = "demo-event-1",
                level = EventLevel.INFO,
                time = now - 60,
                zoneId = zones.getValue("Помидоры").id,
                deviceSerial = "165c715",
                value = null,
                state = "Запущено"
            ),
            Event(
                id = "demo-event-2",
                level = EventLevel.INFO,
                time = now - 2 * 3_600,
                zoneId = zones.getValue("Помидоры").id,
                deviceSerial = "584640d",
                value = 12.0,
                state = "Установлена температура"
            ),
            Event(
                id = "demo-event-3",
                level = EventLevel.INFO,
                time = now - 4 * 3_600,
                zoneId = zones.getValue("Арбузы").id,
                deviceSerial = "dce201b",
                value = null,
                state = "Отключено"
            )
        )
    }
}