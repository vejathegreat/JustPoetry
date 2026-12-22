package com.evolutionarysoftwares.vmathebula.justpoetry.ui.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.PoemRepository
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.PoetRepository
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.PoemSummary
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.Poet
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.asUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.transformLatest
import javax.inject.Inject

data class SearchUiState(
    val term: String = "",
    val poets: List<Poet> = emptyList(),
    val poems: List<PoemSummary> = emptyList(),
    val isSearching: Boolean = false,
    val isOffline: Boolean = false,
) {
    val hasNoResults get() = term.isNotEmpty() && !isSearching && poets.isEmpty() && poems.isEmpty()
}

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val poemRepository: PoemRepository,
    poetRepository: PoetRepository,
) : ViewModel() {

    val query: StateFlow<String> = savedStateHandle.getStateFlow(QUERY, "")

    private val term: Flow<String> = query
        .map { it.trim().takeIf { term -> term.length >= MIN_LENGTH }.orEmpty() }
        .distinctUntilChanged()

    /** Shows what is on the device at once, then again with whatever PoetryDB adds. */
    @OptIn(ExperimentalCoroutinesApi::class)
    private val poemMatches: Flow<SearchUiState> = term.transformLatest { term ->
        if (term.isEmpty()) {
            emit(SearchUiState())
            return@transformLatest
        }
        emit(SearchUiState(term, poems = poemRepository.searchStored(term), isSearching = true))
        delay(DEBOUNCE_MILLIS)
        val fetched = poemRepository.fetchMatches(term)
        emit(
            SearchUiState(
                term = term,
                poems = poemRepository.searchStored(term),
                isOffline = fetched.isFailure,
            ),
        )
    }

    val uiState: StateFlow<SearchUiState> =
        combine(poemMatches, poetRepository.observePoets()) { state, poets ->
            if (state.term.isEmpty()) return@combine state
            state.copy(poets = poets.filter { it.displayName.contains(state.term, ignoreCase = true) })
        }.asUiState(SearchUiState())

    fun setQuery(query: String) {
        savedStateHandle[QUERY] = query
    }

    private companion object {
        const val QUERY = "query"
        const val MIN_LENGTH = 2
        const val DEBOUNCE_MILLIS = 400L
    }
}
