package com.stupid.chlorodachi.ui.history

import com.stupid.chlorodachi.model.Event
import com.stupid.chlorodachi.ui.device.toUiModel

fun Event.toUiModel(): EventUiModel =
    EventUiModel(
        level = level,
        time = time,
        zoneName = zone.name,
        device = device.toUiModel(zoneName = zone.name),
        value = value,
        state = state
    )

fun List<Event>.toUiModels(): List<EventUiModel> = map(Event::toUiModel)
