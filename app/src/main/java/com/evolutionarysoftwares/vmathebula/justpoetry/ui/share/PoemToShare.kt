package com.evolutionarysoftwares.vmathebula.justpoetry.ui.share

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private const val MAX_LINES = 14

/** What the share sheet offers: all of [lines] as text, or one of [pictures]. */
data class PoemToShare(
    val title: String,
    val poet: String,
    val lines: List<String>,
    val pictures: List<VersePicture>,
    val firstLine: Int = 0,
) {
    /** The verse on screen when sharing began, so nobody pages through a long poem to find it. */
    val firstPicture get() = pictures.indexOfFirst { firstLine <= it.lastLine }.coerceAtLeast(0)
}

/** [credit] names the translator; [lastLine] is the verse's place in its text. */
data class VersePicture(val lines: List<String>, val lastLine: Int, val credit: String? = null)

/** One picture per verse, with verses too long to read in a picture split evenly. */
fun List<String>.toPictures(credit: String? = null): List<VersePicture> {
    val pictures = mutableListOf<VersePicture>()
    var start = 0
    while (start < size) {
        val verse = drop(start).takeWhile(String::isNotBlank)
        if (verse.isNotEmpty()) {
            val parts = (verse.size + MAX_LINES - 1) / MAX_LINES
            verse.chunked((verse.size + parts - 1) / parts).fold(start) { first, lines ->
                pictures += VersePicture(lines, first + lines.lastIndex, credit)
                first + lines.size
            }
        }
        start += verse.size + 1
    }
    return pictures
}

fun Context.shareText(poem: PoemToShare) {
    val text = (listOf(poem.title, poem.poet, "") + poem.lines).joinToString("\n")
    val send = Intent(Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(Intent.EXTRA_SUBJECT, poem.title)
        .putExtra(Intent.EXTRA_TEXT, text.trimEnd())
    startActivity(Intent.createChooser(send, null))
}

suspend fun Context.sharePicture(picture: Bitmap, title: String) {
    val file = withContext(Dispatchers.IO) {
        File(cacheDir, "shared").apply { mkdirs() }.resolve("poem.png").also { file ->
            file.outputStream().use { picture.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }
    val uri = FileProvider.getUriForFile(this, "$packageName.files", file)
    val send = Intent(Intent.ACTION_SEND)
        .setType("image/png")
        .putExtra(Intent.EXTRA_STREAM, uri)
        .putExtra(Intent.EXTRA_TITLE, title)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    startActivity(Intent.createChooser(send, null))
}
