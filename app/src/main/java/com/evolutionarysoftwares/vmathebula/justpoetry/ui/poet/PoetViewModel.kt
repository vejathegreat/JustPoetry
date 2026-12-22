package com.evolutionarysoftwares.vmathebula.justpoetry.ui.poet

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.PoemRepository
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.PoetRepository
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.PoemSummary
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.Poet
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.asUiState
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.navigation.PoetDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PoetUiState(
    val poet: Poet,
    val poems: List<PoemSummary> = emptyList(),
    val refresh: Refresh = Refresh.Running,
)

enum class Refresh { Running, Done, Failed }

@HiltViewModel
class PoetViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val poetRepository: PoetRepository,
    private val poemRepository: PoemRepository,
) : ViewModel() {

    private val name = savedStateHandle.toRoute<PoetDestination>().name
    private val refresh = MutableStateFlow(Refresh.Running)

    val uiState: StateFlow<PoetUiState> = combine(
        poetRepository.observePoet(name),
        poemRepository.observePoemsBy(name),
        refresh,
        ::PoetUiState,
    ).asUiState(PoetUiState(Poet(name)))

    init {
        refresh()
    }

    fun refresh() {
        refresh.value = Refresh.Running
        viewModelScope.launch {
            val result = poemRepository.refreshPoemsBy(name)
            refresh.value = if (result.isSuccess) Refresh.Done else Refresh.Failed
        }
    }

    fun setFavourite(isFavourite: Boolean) {
        viewModelScope.launch { poetRepository.setFavourite(name, isFavourite) }
    }
}
