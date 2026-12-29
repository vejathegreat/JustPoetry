package com.evolutionarysoftwares.vmathebula.justpoetry.ui.film

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.evolutionarysoftwares.vmathebula.justpoetry.R

/** YouTube's own embedded player. It pauses with the screen and sends links to the browser. */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubePlayer(youtubeId: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var hasFailed by remember { mutableStateOf(false) }
    val webView = remember(context, youtubeId) {
        WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT)
            settings.javaScriptEnabled = true
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            setBackgroundColor(android.graphics.Color.BLACK)
            webViewClient = PlayerClient(onFailure = { hasFailed = true })
        }
    }
    // Asked first because YouTube's cached page comes up black, not as an error, without a connection.
    val load = {
        hasFailed = context.getSystemService(ConnectivityManager::class.java).activeNetwork == null
        if (!hasFailed) webView.loadPlayer(youtubeId)
    }
    LaunchedEffect(webView) { load() }
    LifecycleResumeEffect(webView) {
        webView.onResume()
        onPauseOrDispose { webView.onPause() }
    }
    // A WebView paints its background over its neighbours unless it is clipped.
    Box(modifier.clipToBounds(), contentAlignment = Alignment.Center) {
        AndroidView({ webView }, Modifier.fillMaxSize(), onRelease = WebView::destroy)
        if (hasFailed) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(stringResource(R.string.film_failed), color = Color.White)
                Button(onClick = load) { Text(stringResource(R.string.try_again)) }
            }
        }
    }
}

/** YouTube refuses to play for an app that doesn't say who it is, which the base URL does. */
private fun WebView.loadPlayer(youtubeId: String) {
    val page = """
        <!DOCTYPE html>
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <meta name="referrer" content="strict-origin-when-cross-origin">
        <style>html, body, iframe { margin: 0; width: 100%; height: 100%; border: 0; display: block; background: #000 }</style>
        <iframe src="https://$PLAYER_HOST/embed/$youtubeId?playsinline=1&rel=0&fs=0" allow="encrypted-media"></iframe>
    """.trimIndent()
    loadDataWithBaseURL("https://${context.packageName}", page, "text/html", "utf-8", null)
}

private class PlayerClient(private val onFailure: () -> Unit) : WebViewClient() {

    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
        if (!request.isForMainFrame) return false
        if (request.hasGesture() && request.url.scheme == "https") view.context.open(request)
        return true
    }

    override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
        if (request.url.host == PLAYER_HOST && request.url.path.orEmpty().startsWith("/embed/")) {
            view.loadUrl("about:blank")
            onFailure()
        }
    }

    private fun Context.open(request: WebResourceRequest) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, request.url))
        } catch (_: ActivityNotFoundException) {
            // Without a browser, the film simply stays where it is.
        }
    }
}

private const val PLAYER_HOST = "www.youtube-nocookie.com"
