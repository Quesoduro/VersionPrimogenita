package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.text.TextUtils
import android.view.ViewGroup
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.cloud.CloudNewsComment
import com.example.data.cloud.GoogleSignInButton
import com.example.data.remote.LiveCumanaApis
import com.example.ui.theme.ChickYellow
import com.example.ui.theme.CoralDeep
import com.example.ui.theme.CoralSunset
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SeaMist
import com.example.ui.theme.SlateMuted
import java.util.concurrent.atomic.AtomicBoolean

private val SAFE_YOUTUBE_ID_REGEX = Regex("^[A-Za-z0-9_-]{6,15}$")

private fun safeOpenExternalUrl(context: Context, url: String) {
    val trimmed = url.trim()
    if (!trimmed.startsWith("https://", ignoreCase = true) && !trimmed.startsWith("http://", ignoreCase = true)) {
        return
    }
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(trimmed)))
    }
}

private fun safeDestroyWebView(view: WebView?, destroyedFlag: AtomicBoolean) {
    if (view == null || !destroyedFlag.compareAndSet(false, true)) return
    runCatching {
        view.stopLoading()
        view.onPause()
        view.webChromeClient = null
        (view.parent as? ViewGroup)?.removeView(view)
        view.removeAllViews()
        view.destroy()
    }
}

private fun isAllowedEmbedHost(target: String): Boolean {
    val uri = runCatching { Uri.parse(target) }.getOrNull() ?: return false
    if (!uri.scheme.equals("https", ignoreCase = true)) return false
    val host = uri.host?.lowercase().orEmpty()
    return host == "www.youtube.com" ||
        host == "youtube.com" ||
        host == "m.youtube.com" ||
        host == "www.youtube-nocookie.com" ||
        host == "youtube-nocookie.com"
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun EmbeddedNewsVideoPlayer(
    videoUrl: String,
    thumbnailUrl: String = "",
    fallbackKey: String = "noticias",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val safeUrl = remember(videoUrl) { videoUrl.trim() }
    val ytId = remember(safeUrl) {
        LiveCumanaApis.extractYoutubeVideoId(safeUrl)?.takeIf { SAFE_YOUTUBE_ID_REGEX.matches(it) }
    }
    val isDirectVideo = remember(safeUrl) {
        safeUrl.startsWith("https://", ignoreCase = true) &&
            (safeUrl.contains(".mp4", ignoreCase = true) || safeUrl.contains(".m3u8", ignoreCase = true))
    }
    val canEmbedInline = (ytId != null || isDirectVideo) && safeUrl.startsWith("https://", ignoreCase = true)

    var playInside by remember(safeUrl) { mutableStateOf(false) }
    var rendererCrashed by remember(safeUrl) { mutableStateOf(false) }
    var webViewRef by remember(safeUrl) { mutableStateOf<Pair<WebView, AtomicBoolean>?>(null) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StatusPill("Video", CoralSunset, PureWhite, Icons.Rounded.PlayArrow)
        }

        if (canEmbedInline && playInside && !rendererCrashed) {
            DisposableEffect(safeUrl, playInside) {
                onDispose {
                    webViewRef?.let { (view, flag) -> safeDestroyWebView(view, flag) }
                    webViewRef = null
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(NavyDeep)
                    .border(1.dp, NavyDeep.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
            ) {
                AndroidView(
                    factory = { ctx ->
                        val instanceDestroyed = AtomicBoolean(false)
                        WebView(ctx).apply {
                            setBackgroundColor(0xFF0B2545.toInt())
                            settings.apply {
                                javaScriptEnabled = ytId != null
                                domStorageEnabled = ytId != null
                                allowFileAccess = false
                                allowContentAccess = false
                                mediaPlaybackRequiresUserGesture = true
                                setSupportZoom(false)
                                builtInZoomControls = false
                                displayZoomControls = false
                                loadWithOverviewMode = true
                                useWideViewPort = true
                                cacheMode = WebSettings.LOAD_DEFAULT
                                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                            }
                            webChromeClient = WebChromeClient()
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean {
                                    val target = request?.url?.toString().orEmpty()
                                    if (ytId != null && isAllowedEmbedHost(target)) {
                                        return false
                                    }
                                    safeOpenExternalUrl(ctx, target)
                                    return true
                                }

                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?
                                ) {
                                    if (request?.isForMainFrame == true && !instanceDestroyed.get()) {
                                        post {
                                            if (webViewRef?.first === view) {
                                                rendererCrashed = true
                                                playInside = false
                                            }
                                        }
                                    }
                                }

                                @RequiresApi(Build.VERSION_CODES.O)
                                override fun onRenderProcessGone(
                                    view: WebView?,
                                    detail: RenderProcessGoneDetail?
                                ): Boolean {
                                    val isCurrent = webViewRef?.first === view
                                    safeDestroyWebView(view, instanceDestroyed)
                                    if (isCurrent) {
                                        webViewRef = null
                                        rendererCrashed = true
                                        playInside = false
                                    }
                                    return true
                                }
                            }

                            if (ytId != null) {
                                val html = """
                                    <!DOCTYPE html>
                                    <html>
                                    <head>
                                      <meta name="viewport" content="width=device-width,initial-scale=1.0">
                                      <style>html,body{margin:0;padding:0;background:#0B2545;height:100%;overflow:hidden;}iframe{width:100%;height:100%;border:0;}</style>
                                    </head>
                                    <body>
                                      <iframe src="https://www.youtube-nocookie.com/embed/$ytId?rel=0&modestbranding=1&playsinline=1"
                                              allow="accelerometer; encrypted-media; gyroscope; picture-in-picture; fullscreen"
                                              allowfullscreen></iframe>
                                    </body>
                                    </html>
                                """.trimIndent()
                                loadDataWithBaseURL(
                                    "https://www.youtube-nocookie.com",
                                    html,
                                    "text/html",
                                    "UTF-8",
                                    null
                                )
                            } else {
                                val escaped = TextUtils.htmlEncode(safeUrl)
                                val html = """
                                    <!DOCTYPE html>
                                    <html>
                                    <head>
                                      <meta name="viewport" content="width=device-width,initial-scale=1.0">
                                      <style>html,body{margin:0;padding:0;background:#0B2545;height:100%;display:flex;align-items:center;}video{width:100%;max-height:100%;}</style>
                                    </head>
                                    <body>
                                      <video controls playsinline preload="metadata" src="$escaped"></video>
                                    </body>
                                    </html>
                                """.trimIndent()
                                loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
                            }
                            webViewRef = this to instanceDestroyed
                        }
                    },
                    modifier = Modifier.fillMaxSize().testTag("news_embedded_video_webview")
                )
            }
        } else {
            val resolvedThumbnail = remember(thumbnailUrl, ytId) {
                thumbnailUrl.trim().ifBlank {
                    if (ytId != null) "https://img.youtube.com/vi/$ytId/hqdefault.jpg" else ""
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(NavyDeep)
                    .clickable {
                        if (canEmbedInline) {
                            rendererCrashed = false
                            playInside = true
                        } else if (safeUrl.startsWith("http", ignoreCase = true)) {
                            safeOpenExternalUrl(context, safeUrl)
                        }
                    }
                    .testTag("news_video_preview_card"),
                contentAlignment = Alignment.Center
            ) {
                if (resolvedThumbnail.isNotBlank() || drawableForKey(fallbackKey) != null) {
                    PlacePhotoImage(
                        photoUrl = resolvedThumbnail,
                        fallbackKey = fallbackKey,
                        contentDescription = "Vista previa del video",
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    NavyDeep.copy(alpha = 0.35f),
                                    NavyDeep.copy(alpha = 0.80f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(CoralSunset),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (rendererCrashed) Icons.Rounded.Refresh else Icons.Rounded.PlayArrow,
                            contentDescription = "Reproducir video",
                            tint = PureWhite,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Text(
                        text = when {
                            rendererCrashed -> "No se pudo reproducir."
                            canEmbedInline -> "Reproducir"
                            else -> "Abrir enlace"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = PureWhite,
                        textAlign = TextAlign.Center
                    )
                    if (canEmbedInline) {
                        Button(
                            onClick = {
                                rendererCrashed = false
                                playInside = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ChickYellow, contentColor = NavyDeep),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (rendererCrashed) "Reintentar aquí" else "Reproducir aquí",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        if (safeUrl.startsWith("http", ignoreCase = true)) {
            OutlinedButton(
                onClick = { safeOpenExternalUrl(context, safeUrl) },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Rounded.OpenInBrowser, null, tint = NavyDeep, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Abrir en navegador", color = NavyDeep)
            }
        }
    }
}

@Composable
fun NewsCommentsSection(
    comments: List<CloudNewsComment>,
    isSignedIn: Boolean,
    currentUserId: String?,
    onSubmitComment: (String) -> Unit,
    onDeleteComment: (String) -> Unit,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit
) {
    var draft by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Comentarios (${comments.size})",
            style = MaterialTheme.typography.titleMedium,
            color = NavyDeep
        )

        if (isSignedIn) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Escribe un comentario...") },
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).testTag("news_comment_input")
                )
                IconButton(
                    onClick = {
                        if (draft.trim().length >= 2) {
                            onSubmitComment(draft.trim())
                            draft = ""
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(NavyDeep)
                        .testTag("news_comment_send_button")
                ) {
                    Icon(Icons.Rounded.Send, "Enviar comentario", tint = ChickYellow)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SeaMist)
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Inicia sesión para comentar.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateMuted
                )
                GoogleSignInButton(
                    onAuthSuccess = onAuthSuccess,
                    onAuthError = onAuthError,
                    modifier = Modifier.height(48.dp)
                )
            }
        }

        if (comments.isEmpty()) {
            Text(
                text = "Sin comentarios.",
                style = MaterialTheme.typography.bodySmall,
                color = SlateMuted
            )
        } else {
            comments.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(NavySoft)
                        .padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(item.authorName, style = MaterialTheme.typography.labelLarge, color = NavyDeep)
                        Text(item.comment, style = MaterialTheme.typography.bodyMedium, color = NavyDeep)
                    }
                    if (currentUserId != null && item.authorId == currentUserId) {
                        IconButton(onClick = { onDeleteComment(item.id) }) {
                            Icon(Icons.Rounded.Delete, "Eliminar comentario", tint = CoralDeep, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}
