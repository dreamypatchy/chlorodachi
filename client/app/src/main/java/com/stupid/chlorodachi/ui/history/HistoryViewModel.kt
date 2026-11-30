package com.stupid.chlorodachi.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.stupid.chlorodachi.data.Datasource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HistoryViewModel(
    private val datasource: Datasource
) : ViewModel() {
    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        loadEvents()
    }

    private fun loadEvents() {
        viewModelScope.launch {
            val events = withContext(Dispatchers.Default) {
                datasource.loadDemoEvents().toUiModels()
            }
            _uiState.update { it.copy(isLoading = false, events = events) }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { HistoryViewModel(Datasource()) }
        }
    }
}