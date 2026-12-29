package com.evolutionarysoftwares.vmathebula.justpoetry.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.evolutionarysoftwares.vmathebula.justpoetry.R
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.PoemCollection
import kotlinx.serialization.Serializable

@Serializable
data object TodayDestination

@Serializable
data object PoetsDestination

@Serializable
data object SearchDestination

@Serializable
data object SavedDestination

@Serializable
data class PoetDestination(val name: String)

@Serializable
data class ReaderDestination(val poemId: Long)

@Serializable
data class CollectionDestination(val collection: PoemCollection)

@Serializable
data class FilmDestination(val youtubeId: String)

enum class Tab(val destination: Any, @param:StringRes val label: Int, @param:DrawableRes val icon: Int) {
    Today(TodayDestination, R.string.tab_today, R.drawable.ic_today),
    Poets(PoetsDestination, R.string.tab_poets, R.drawable.ic_poets),
    Search(SearchDestination, R.string.tab_search, R.drawable.ic_search),
    Saved(SavedDestination, R.string.tab_saved, R.drawable.ic_favourite),
}
