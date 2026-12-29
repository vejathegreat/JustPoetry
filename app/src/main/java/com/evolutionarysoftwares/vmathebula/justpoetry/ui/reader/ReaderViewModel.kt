package com.evolutionarysoftwares.vmathebula.justpoetry.ui.reader

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.AfricanPoemRepository
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.Appearance
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.PoemRepository
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.Settings
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.SettingsRepository
import com.evolutionarysoftwares.vmathebula.justpoetry.di.ApplicationScope
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.AfricanPoem
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.Poem
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.asUiState
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.navigation.ReaderDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReaderUiState(
    val poem: Poem? = null,
    /** Both texts and the background, when the poem comes from African Voices. */
    val africanPoem: AfricanPoem? = null,
    val settings: Settings = Settings(),
    val hasFailed: Boolean = false,
)

@HiltViewModel
class ReaderViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val poemRepository: PoemRepository,
    private val africanPoemRepository: AfricanPoemRepository,
    private val settingsRepository: SettingsRepository,
    @param:ApplicationScope private val applicationScope: CoroutineScope,
) : ViewModel() {

    private val poemId = savedStateHandle.toRoute<ReaderDestination>().poemId
    private val hasFailed = MutableStateFlow(false)

    val uiState: StateFlow<ReaderUiState> = combine(
        poemRepository.observePoem(poemId)
            .map { poem -> poem to poem?.africanId?.let { africanPoemRepository.poem(it) } },
        settingsRepository.settings,
        hasFailed,
    ) { (poem, africanPoem), settings, hasFailed ->
        ReaderUiState(poem, africanPoem, settings, hasFailed)
    }.asUiState(ReaderUiState())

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

    /** Called as the reader closes, when [viewModelScope] may already be ending. */
    fun setPosition(position: Int?) {
        applicationScope.launch { poemRepository.setPosition(poemId, position) }
    }

    fun setTextScale(scale: Float) {
        viewModelScope.launch { settingsRepository.setTextScale(scale) }
    }

    fun setAppearance(appearance: Appearance) {
        viewModelScope.launch { settingsRepository.setAppearance(appearance) }
    }
}
