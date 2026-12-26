package com.ikdhun.app.components

import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun EmbeddedVideo(
    embedUrl: String,
    title: String,
    modifier: Modifier = Modifier
) {
    if (!isAllowedEmbedUrl(embedUrl)) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .height(220.dp),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("This video link is not supported.")
            }
        }
        return
    }

    val webViewRef = remember(embedUrl) { mutableStateOf<WebView?>(null) }
    DisposableEffect(embedUrl) {
        onDispose {
            webViewRef.value?.apply {
                stopLoading()
                loadUrl("about:blank")
                destroy()
            }
            webViewRef.value = null
        }
    }

    AndroidView(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(14.dp)),
        factory = { context ->
            WebView(context).apply {
                tag = embedUrl
                contentDescription = title
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = true
                settings.javaScriptCanOpenWindowsAutomatically = false
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView,
                        request: WebResourceRequest
                    ): Boolean {
                        val uri = request.url
                        return uri.scheme != "https" || uri.host !in allowedNavigationHosts
                    }
                }
                webChromeClient = WebChromeClient()
                loadUrl(embedUrl)
                webViewRef.value = this
            }
        },
        update = { webView ->
            webView.contentDescription = title
            if (webView.tag != embedUrl) {
                webView.tag = embedUrl
                webView.loadUrl(embedUrl)
            }
        }
    )
}

private fun isAllowedEmbedUrl(value: String): Boolean {
    val uri = Uri.parse(value)
    if (uri.scheme != "https" || uri.userInfo != null || uri.port != -1 ||
        uri.query != null || uri.fragment != null) return false

    return when (uri.host) {
        "share.descript.com" -> Regex("^/embed/[A-Za-z0-9_-]{6,100}$").matches(uri.path.orEmpty())
        "api.riverside.fm" -> Regex(
            "^/embeddable-components/embedded-assets/public/[A-Za-z0-9_-]{8,100}$"
        ).matches(uri.path.orEmpty())
        "www.youtube-nocookie.com" -> Regex("^/embed/[A-Za-z0-9_-]{11}$").matches(uri.path.orEmpty())
        else -> false
    }
}

private val allowedNavigationHosts = setOf(
    "share.descript.com",
    "api.riverside.fm",
    "www.youtube-nocookie.com",
    "www.youtube.com",
    "m.youtube.com"
)
