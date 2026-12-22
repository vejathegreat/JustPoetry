package com.evolutionarysoftwares.vmathebula.justpoetry.ui.reader

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.Appearance
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.PoemRepository
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.Settings
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.SettingsRepository
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.Poem
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.asUiState
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.navigation.ReaderDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReaderUiState(
    val poem: Poem? = null,
    val settings: Settings = Settings(),
    val hasFailed: Boolean = false,
)

@HiltViewModel
class ReaderViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val poemRepository: PoemRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val poemId = savedStateHandle.toRoute<ReaderDestination>().poemId
    private val hasFailed = MutableStateFlow(false)

    val uiState: StateFlow<ReaderUiState> = combine(
        poemRepository.observePoem(poemId),
        settingsRepository.settings,
        hasFailed,
        ::ReaderUiState,
    ).asUiState(ReaderUiState())

    init {
        download()
    }

    fun download() {
        hasFailed.value = false
        viewModelScope.launch { hasFailed.value = poemRepository.downloadPoem(poemId).isFailure }
    }

    fun setFavourite(isFavourite: Boolean) {
        viewModelScope.launch { poemRepository.setFavourite(poemId, isFavourite) }
    }

    fun setTextScale(scale: Float) {
        viewModelScope.launch { settingsRepository.setTextScale(scale) }
    }

    fun setAppearance(appearance: Appearance) {
        viewModelScope.launch { settingsRepository.setAppearance(appearance) }
    }
}
