package com.evolutionarysoftwares.vmathebula.justpoetry.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.Poet
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.theme.Gold
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.theme.Ink
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val Monochrome = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })

/** Portraits are usually framed with the face above the centre. */
private val FaceAlignment = BiasAlignment(horizontalBias = 0f, verticalBias = -0.75f)

/**
 * A poet's portrait inside the ring from the app's logo. Showing every portrait in
 * monochrome lets oil paintings, engravings and photographs sit together as one set.
 *
 * The initials lie underneath, so they show while loading, offline, and for poets of whom
 * no picture exists. Purely decorative: always place it next to the poet's name.
 */
@Composable
fun PoetMedallion(
    poet: Poet,
    size: Dp,
    modifier: Modifier = Modifier,
    ornate: Boolean = false,
) {
    val ringWidth = if (ornate) size * 0.09f else 3.dp
    Box(
        modifier
            .size(size)
            .clearAndSetSemantics {}
            .drawBehind { if (ornate) drawOrnateRing(ringWidth.toPx()) else drawRing() }
            .padding(ringWidth)
            .clip(CircleShape)
            .background(Ink),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = poet.initials,
            color = Gold,
            fontFamily = FontFamily.Serif,
            fontSize = with(LocalDensity.current) { (size * 0.3f).toSp() },
        )
        AsyncImage(
            model = poet.portrait?.url,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            alignment = FaceAlignment,
            contentScale = ContentScale.Crop,
            colorFilter = Monochrome,
        )
    }
}

private fun DrawScope.drawRing() {
    val stroke = 1.dp.toPx()
    drawCircle(Gold, radius = (size.minDimension - stroke) / 2, style = Stroke(stroke))
}

private fun DrawScope.drawOrnateRing(width: Float) {
    val stroke = 1.5.dp.toPx()
    drawCircle(Gold, radius = (size.minDimension - stroke) / 2, style = Stroke(stroke))
    val radius = (size.minDimension - width) / 2
    repeat(DOTS) { index ->
        val angle = 2 * PI * index / DOTS
        val offset = Offset(cos(angle).toFloat(), sin(angle).toFloat()) * radius
        drawCircle(Gold, radius = 1.dp.toPx(), center = center + offset)
    }
}

private const val DOTS = 72

internal val Poet.initials: String
    get() = displayName.split(" ")
        .filter { it.firstOrNull()?.isUpperCase() == true && !it.endsWith(".") }
        .let { words -> listOfNotNull(words.firstOrNull(), words.drop(1).lastOrNull()) }
        .joinToString("") { it.take(1) }
