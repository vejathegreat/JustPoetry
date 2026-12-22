package com.evolutionarysoftwares.vmathebula.justpoetry.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/** Keeps collecting through a rotation, and stops soon after the screen goes away. */
context(viewModel: ViewModel)
fun <T> Flow<T>.asUiState(initial: T): StateFlow<T> =
    stateIn(viewModel.viewModelScope, SharingStarted.WhileSubscribed(5_000), initial)
