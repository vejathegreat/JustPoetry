package com.evolutionarysoftwares.vmathebula.justpoetry.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontFamily
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.evolutionarysoftwares.vmathebula.justpoetry.MainActivity
import com.evolutionarysoftwares.vmathebula.justpoetry.R
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.PoemRepository
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.Poem
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.verses
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.reader.poemLine
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.theme.Gold
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.theme.Ink
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import java.time.LocalDate

/** The poem of the day on the home screen. It always shows the same poem as the app. */
class DailyPoemWidget : GlanceAppWidget() {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface Dependencies {
        fun poemRepository(): PoemRepository
        fun clock(): Clock
    }

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val dependencies = EntryPointAccessors.fromApplication(context, Dependencies::class.java)
        val repository = dependencies.poemRepository()
        provideContent {
            val today = LocalDate.now(dependencies.clock())
            val poem by remember(today) { repository.observePoemOfTheDay(today) }.collectAsState(null)
            LaunchedEffect(today) { repository.preparePoemOfTheDay(today) }
            DailyPoemContent(poem?.takeIf { it.lines != null })
        }
    }
}

class DailyPoemWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = DailyPoemWidget()
}

@Composable
internal fun DailyPoemContent(poem: Poem?) {
    val context = LocalContext.current
    Column(
        GlanceModifier
            .fillMaxSize()
            .background(Ink)
            .cornerRadius(24.dp)
            .clickable(actionStartActivity<MainActivity>())
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(context.getString(R.string.poem_of_the_day), style = textStyle(Gold, 12))
        if (poem != null) {
            Text(poem.title, style = textStyle(Color.White, 18, FontFamily.Serif), maxLines = 2)
            Text(poem.poet.displayName, style = textStyle(Muted, 12), maxLines = 1)
            Spacer(GlanceModifier.height(8.dp))
            Text(
                poem.lines.orEmpty().verses().firstOrNull().orEmpty()
                    .joinToString("\n") { poemLine(it).text },
                style = textStyle(Color.White, 14, FontFamily.Serif),
                maxLines = OPENING_LINES,
            )
        }
    }
}

private val Muted = Color.White.copy(alpha = 0.75f)
private const val OPENING_LINES = 4

private fun textStyle(color: Color, size: Int, family: FontFamily? = null) =
    TextStyle(ColorProvider(color), fontSize = size.sp, fontFamily = family)
