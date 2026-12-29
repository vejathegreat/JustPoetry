package com.evolutionarysoftwares.vmathebula.justpoetry.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.PoemRepository
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.PoetRepository
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.Poem
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.PoemSummary
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.Poet
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.asUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlin.random.Random

data class HomeUiState(
    val date: LocalDate,
    val poemOfTheDay: DailyPoem = DailyPoem.Loading,
    val poetsToMeet: List<Poet> = emptyList(),
    val savedPoems: List<PoemSummary> = emptyList(),
    val continueReading: PoemSummary? = null,
)

sealed interface DailyPoem {
    data object Loading : DailyPoem
    data object Failed : DailyPoem
    data class Ready(val poem: Poem, val opening: List<String>) : DailyPoem
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val poemRepository: PoemRepository,
    private val poetRepository: PoetRepository,
    private val clock: Clock,
) : ViewModel() {

    private val date = MutableStateFlow(LocalDate.now(clock))
    private val dailyPoemFailed = MutableStateFlow(false)
    private var dailyPoemJob: Job? = null

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<HomeUiState> = combine(
        date,
        date.flatMapLatest(poemRepository::observePoemOfTheDay),
        dailyPoemFailed,
        poetRepository.observePoets(),
        combine(poemRepository.observeFavourites(), poemRepository.observeContinueReading(), ::Pair),
    ) { date, poem, failed, poets, (saved, unfinished) ->
        HomeUiState(
            date = date,
            poemOfTheDay = poem.toDailyPoem(failed),
            poetsToMeet = poets.filter { it.portrait != null }
                .shuffled(Random(date.toEpochDay()))
                .take(POETS_TO_MEET),
            savedPoems = saved.take(SAVED_POEMS),
            continueReading = unfinished,
        )
    }.asUiState(HomeUiState(date.value))

    init {
        viewModelScope.launch { poetRepository.refreshPoets() }
    }

    /** Called whenever the screen appears, because the day may have changed since. */
    fun refreshPoemOfTheDay() {
        date.value = LocalDate.now(clock)
        dailyPoemFailed.value = false
        dailyPoemJob?.cancel()
        dailyPoemJob = viewModelScope.launch {
            dailyPoemFailed.value = poemRepository.preparePoemOfTheDay(date.value).isFailure
        }
    }

    private fun Poem?.toDailyPoem(failed: Boolean): DailyPoem {
        val lines = this?.lines
        return when {
            lines != null -> DailyPoem.Ready(this, lines.takeWhile(String::isNotBlank).take(OPENING_LINES))
            failed -> DailyPoem.Failed
            else -> DailyPoem.Loading
        }
    }

    private companion object {
        const val POETS_TO_MEET = 12
        const val SAVED_POEMS = 5
        const val OPENING_LINES = 4
    }
}
