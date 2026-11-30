package com.stupid.chlorodachi

import androidx.compose.runtime.Composable
import com.stupid.chlorodachi.ui.deviceControl.DeviceControlRoute
import com.stupid.chlorodachi.ui.devices.DevicesRoute
import com.stupid.chlorodachi.ui.history.HistoryRoute
import com.stupid.chlorodachi.ui.zones.ZonesRoute

@Composable
fun ChlorodachiApp() {
    HistoryRoute(
        onGraphsClick = { }
    )
}