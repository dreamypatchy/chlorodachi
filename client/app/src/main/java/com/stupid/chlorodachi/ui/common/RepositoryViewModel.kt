package com.stupid.chlorodachi.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.stupid.chlorodachi.data.ChlorodachiRepository

@Composable
inline fun <reified T : ViewModel> repositoryViewModel(
    repository: ChlorodachiRepository,
    crossinline create: () -> T
): T {
    val factory = remember(repository) {
        viewModelFactory {
            initializer { create() }
        }
    }
    return viewModel(factory = factory)
}
