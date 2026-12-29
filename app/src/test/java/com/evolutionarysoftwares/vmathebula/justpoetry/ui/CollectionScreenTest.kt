package com.evolutionarysoftwares.vmathebula.justpoetry.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.BundledPoem
import com.evolutionarysoftwares.vmathebula.justpoetry.data.bundledPoem
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.Poem
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.PoemCollection
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.PoemSummary
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.collection.CollectionUiState
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.Poet
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.collection.CollectionPoem
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.collection.CollectionScreen
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.collection.toShare
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.reader.ReaderScreen
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.reader.ReaderUiState
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.collection.Reading
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w400dp-h900dp")
class CollectionScreenTest {

    @get:Rule
    val compose = createComposeRule()

    private val poem = bundledPoem("dis-al", "Dis al")

    @Test
    fun bothTextsShowUntilOneIsChosen() {
        show(poem)
        compose.onNodeWithText("dis die veld").assertIsDisplayed()
        compose.onNodeWithText("it's the veld").assertIsDisplayed()

        compose.onNodeWithText("English").performClick()
        compose.onNodeWithText("dis die veld").assertDoesNotExist()
        compose.onNodeWithText("it's the veld").assertIsDisplayed()

        compose.onNodeWithText("Afrikaans").performClick()
        compose.onNodeWithText("dis die veld").assertIsDisplayed()
        compose.onNodeWithText("it's the veld").assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "w1000dp-h700dp")
    fun wideScreensPutTheTextsSideBySide() {
        show(poem)
        val original = compose.onNodeWithText("dis die veld").fetchSemanticsNode().boundsInRoot
        val english = compose.onNodeWithText("it's the veld").fetchSemanticsNode().boundsInRoot
        assertEquals(original.top, english.top)
        assert(english.left > original.right)
    }

    @Test
    fun aPoemWithOneTextOffersNoChoice() {
        show(poem.copy(original = null, contentNote = "Take care"))
        compose.onNodeWithText("it's the veld").assertIsDisplayed()
        compose.onNodeWithText("Take care").assertIsDisplayed()
        compose.onNodeWithText("Both").assertDoesNotExist()
    }

    @Test
    fun choosingAPoemOpensIt() {
        var opened: Long? = null
        compose.setContent {
            CollectionScreen(
                PoemCollection.AfricanVoices,
                CollectionUiState(listOf(CollectionPoem(PoemSummary(7, "Dis al", Poet("Poet"), 1, false), poem))),
                onBack = {},
                onPoemClick = { opened = it },
                onFilmClick = {},
            )
        }
        compose.onNodeWithText("Dis al").performClick()
        assertEquals(7L, opened)
    }

    @Test
    fun sharingFollowsTheChosenText() {
        val both = poem.toShare(Reading.Both, firstVisibleItem = 0)
        assertEquals(listOf("dis die veld", "", "it's the veld"), both.lines)
        assertEquals(listOf(null, "A translator"), both.pictures.map { it.credit })
        assertEquals(listOf("it's the veld"), poem.toShare(Reading.English, 0).lines)
        assertEquals(listOf("it's the veld"), poem.copy(original = null).toShare(Reading.Original, 0).lines)
    }

    @Test
    fun aLongPoemReopensWhereItWasLeftAndReportsWhereItStops() {
        val lines = (1..200).map { "line $it" }
        val positions = mutableListOf<Int?>()
        var isOpen by mutableStateOf(true)
        var state by mutableStateOf(ReaderUiState())
        compose.setContent { if (isOpen) Reader(state) { positions += it } }
        state = ReaderUiState(Poem(1, "Long", Poet("Poet"), lines, false, position = 100))

        compose.onNodeWithText("line 100").assertIsDisplayed()
        compose.onNodeWithText("line 1").assertDoesNotExist()

        isOpen = false
        compose.waitForIdle()
        assertEquals(listOf<Int?>(100), positions)
    }

    @Test
    fun aPoemReadToTheEndIsNotOfferedAgain() {
        val positions = mutableListOf<Int?>()
        var isOpen by mutableStateOf(true)
        val poem = Poem(1, "Long", Poet("Poet"), (1..200).map { "line $it" }, false, position = 199)
        compose.setContent { if (isOpen) Reader(ReaderUiState(poem)) { positions += it } }
        compose.onNodeWithText("line 200").assertIsDisplayed()

        isOpen = false
        compose.waitForIdle()
        assertEquals(listOf<Int?>(null), positions)
    }

    private fun show(poem: BundledPoem) = compose.setContent {
        val stored = Poem(1, poem.title, Poet(poem.poet), listOf("stored"), false, poem.id)
        Reader(ReaderUiState(stored, poem))
    }

    @Composable
    private fun Reader(state: ReaderUiState, onPositionChange: (Int?) -> Unit = {}) = ReaderScreen(
        uiState = state,
        onBack = {},
        onPoetClick = {},
        onRetry = {},
        onFavouriteChange = {},
        onPositionChange = onPositionChange,
        onTextScaleChange = {},
        onAppearanceChange = {},
    )
}
