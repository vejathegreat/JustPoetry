package com.evolutionarysoftwares.vmathebula.justpoetry.ui.share

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.evolutionarysoftwares.vmathebula.justpoetry.R
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.reader.poemLine
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.theme.Gold
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.theme.Ink
import kotlinx.coroutines.launch
import java.io.IOException
import kotlin.math.roundToInt

private const val PICTURE_WIDTH = 1080f

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareSheet(poem: PoemToShare, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        ShareOptions(poem, onDismiss)
    }
}

@Composable
private fun ShareOptions(poem: PoemToShare, onDone: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val layer = rememberGraphicsLayer()
    val failed = stringResource(R.string.share_failed)
    var index by rememberSaveable(poem) { mutableIntStateOf(poem.firstPicture) }
    val picture = poem.pictures.getOrNull(index)

    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (picture != null) {
            VerseCard(poem, picture, layer)
            if (poem.pictures.size > 1) {
                VersePicker(index, poem.pictures.size, onIndexChange = { index = it })
            }
            Button(
                onClick = {
                    scope.launch {
                        try {
                            context.sharePicture(layer.toImageBitmap().asAndroidBitmap(), poem.title)
                            onDone()
                        } catch (_: IOException) {
                            Toast.makeText(context, failed, Toast.LENGTH_LONG).show()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.share_picture))
            }
        }
        OutlinedButton(
            onClick = {
                context.shareText(poem)
                onDone()
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.share_text))
        }
    }
}

@Composable
private fun VersePicker(index: Int, count: Int, onIndexChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { onIndexChange(index - 1) }, enabled = index > 0) {
            Icon(painterResource(R.drawable.ic_back), stringResource(R.string.previous_verse))
        }
        Text(
            stringResource(R.string.verse_position, index + 1, count),
            style = MaterialTheme.typography.bodyMedium,
        )
        IconButton(onClick = { onIndexChange(index + 1) }, enabled = index < count - 1) {
            Icon(
                painterResource(R.drawable.ic_back),
                stringResource(R.string.next_verse),
                Modifier.rotate(180f),
            )
        }
    }
}

/** The preview is the picture: [layer] records it again at full size, ready to share. */
@Composable
private fun VerseCard(poem: PoemToShare, picture: VersePicture, layer: GraphicsLayer) {
    // A large system font must not change how the picture looks to whoever receives it.
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 1f)) {
        Column(
            Modifier
                .width(288.dp)
                .aspectRatio(4f / 5f)
                .drawWithContent {
                    val scale = PICTURE_WIDTH / size.width
                    val fullSize = IntSize(PICTURE_WIDTH.roundToInt(), (size.height * scale).roundToInt())
                    layer.record(size = fullSize) {
                        scale(scale, pivot = Offset.Zero) { this@drawWithContent.drawContent() }
                    }
                    drawContent()
                }
                .background(Ink)
                .padding(24.dp),
        ) {
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.CenterStart,
            ) {
                BasicText(
                    text = buildAnnotatedString { picture.lines.forEach { append(poemLine(it)) } },
                    style = TextStyle(Color.White, fontFamily = FontFamily.Serif, lineHeight = 1.4.em),
                    autoSize = TextAutoSize.StepBased(minFontSize = 6.sp, maxFontSize = 19.sp),
                )
            }
            Text(
                poem.title,
                Modifier.padding(top = 16.dp),
                color = Gold,
                style = TextStyle(fontFamily = FontFamily.Serif, fontSize = 14.sp),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            val small = TextStyle(Color.White.copy(alpha = 0.75f), fontSize = 10.sp, lineHeight = 1.4.em)
            Text(poem.poet, Modifier.padding(top = 2.dp), style = small)
            picture.credit?.let { Text(stringResource(R.string.english_by, it), style = small) }
        }
    }
}
