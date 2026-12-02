package com.stupid.chlorodachi.ui.zones

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stupid.chlorodachi.data.ChlorodachiRepository
import com.stupid.chlorodachi.model.Zone
import com.stupid.chlorodachi.ui.zone.toUiModel
import com.stupid.chlorodachi.ui.zones.form.ZoneFormUiState
import com.stupid.chlorodachi.ui.zones.form.toFormState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.update

class ZonesViewModel (
    private val repository: ChlorodachiRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ZonesUiState())
    val uiState: StateFlow<ZonesUiState> = _uiState.asStateFlow()

    private var loadedZones: List<Zone> = emptyList()

    init {
        viewModelScope.launch {
            repository.greenhouse.filterNotNull().collectLatest { greenhouse ->
                val zones = withContext(Dispatchers.Default) {
                    greenhouse.zones
                }
                loadedZones = zones
                _uiState.update { it.copy(isLoading = false, zones = zones.map(Zone::toUiModel)) }
            }
        }
    }

    fun formStateFor(zoneId: String): ZoneFormUiState? =
        loadedZones.firstOrNull { it.id == zoneId }?.toFormState()
}