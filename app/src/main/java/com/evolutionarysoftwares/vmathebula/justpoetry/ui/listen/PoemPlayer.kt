package com.evolutionarysoftwares.vmathebula.justpoetry.ui.listen

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.ConnectivityManager
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleStartEffect
import java.io.IOException
import java.util.Locale

private const val VERSE_PAUSE_MILLIS = 500L
private const val START_TIMEOUT_MILLIS = 8_000L
private const val UNHURRIED = 0.9f

/** Reads poems aloud while the screen is showing. Use from the main thread. */
class PoemPlayer(context: Context) {

    var isPlaying by mutableStateOf(false)
        private set
    private var isVoiceReady by mutableStateOf(false)

    private val mainThread = Handler(Looper.getMainLooper())
    private val attributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()
    private val audio = context.getSystemService(AudioManager::class.java)
    private val connectivity = context.getSystemService(ConnectivityManager::class.java)
    private val focus = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
        .setAudioAttributes(attributes)
        .setOnAudioFocusChangeListener({ change -> if (change < 0) stop() }, mainThread)
        .build()
    private val voice = TextToSpeech(context.applicationContext) { status ->
        mainThread.post { isVoiceReady = status == TextToSpeech.SUCCESS }
    }
    private var recording: MediaPlayer? = null

    /** Tells the end of this reading from the end of one stopped earlier. */
    private var session = 0

    init {
        voice.setOnUtteranceProgressListener(
            object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String) = Unit
                override fun onDone(utteranceId: String) = finish(utteranceId)

                @Deprecated("Still abstract in the platform")
                override fun onError(utteranceId: String) = finish(utteranceId)

                private fun finish(utteranceId: String) {
                    mainThread.post { if (utteranceId == lastUtterance(session)) stop() }
                }
            },
        )
    }

    fun canPlay(listening: Listening): Boolean = listening.recordingUrl != null || canSpeak(listening)

    fun play(listening: Listening) {
        stop()
        if (audio.requestAudioFocus(focus) != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) return
        isPlaying = true
        if (listening.recordingUrl != null) playRecording(listening.recordingUrl, listening) else speak(listening)
    }

    fun stop() {
        session++
        voice.stop()
        recording?.release()
        recording = null
        audio.abandonAudioFocusRequest(focus)
        isPlaying = false
    }

    fun release() {
        stop()
        voice.shutdown()
    }

    /** Recordings are streamed. If one can't start, the device's voice reads instead. */
    private fun playRecording(url: String, listening: Listening) {
        if (connectivity.activeNetwork == null) return speak(listening)
        val player = MediaPlayer()
        recording = player
        var hasStarted = false
        fun speakInstead() {
            if (recording !== player) return
            recording = null
            player.release()
            speak(listening)
        }
        player.setAudioAttributes(attributes)
        player.setOnPreparedListener {
            hasStarted = true
            it.start()
        }
        player.setOnCompletionListener { stop() }
        player.setOnErrorListener { _, _, _ ->
            if (hasStarted) stop() else speakInstead()
            true
        }
        // Left alone, MediaPlayer retries for half a minute before it reports an error.
        mainThread.postDelayed({ if (!hasStarted) speakInstead() }, START_TIMEOUT_MILLIS)
        try {
            player.setDataSource(url)
            player.prepareAsync()
        } catch (_: IOException) {
            speakInstead()
        }
    }

    private fun speak(listening: Listening) {
        if (!canSpeak(listening) || listening.verses.isEmpty()) return stop()
        voice.setAudioAttributes(attributes)
        voice.language = Locale.forLanguageTag(listening.languageTag)
        voice.setSpeechRate(UNHURRIED)
        listening.verses.forEachIndexed { index, verse ->
            val isLast = index == listening.verses.lastIndex
            val id = if (isLast) lastUtterance(session) else "$session:$index"
            voice.speak(verse.text, TextToSpeech.QUEUE_ADD, null, id)
            if (!isLast) voice.playSilentUtterance(VERSE_PAUSE_MILLIS, TextToSpeech.QUEUE_ADD, "$id:pause")
        }
    }

    private fun canSpeak(listening: Listening): Boolean = isVoiceReady &&
        voice.isLanguageAvailable(Locale.forLanguageTag(listening.languageTag)) >= TextToSpeech.LANG_AVAILABLE

    private fun lastUtterance(session: Int) = "$session:last"
}

/** Stops when the screen goes to the background, and lets go of the voice when it closes. */
@Composable
fun rememberPoemPlayer(): PoemPlayer {
    val context = LocalContext.current
    val player = remember(context) { PoemPlayer(context) }
    LifecycleStartEffect(player) { onStopOrDispose { player.stop() } }
    DisposableEffect(player) { onDispose { player.release() } }
    return player
}
