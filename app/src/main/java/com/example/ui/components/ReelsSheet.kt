package com.example.ui.components

import android.net.Uri
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.cloud.CloudReel
import com.example.data.cloud.CloudReelLike
import com.example.data.cloud.MAX_REEL_FILE_SIZE_BYTES
import com.example.ui.theme.CoralSunset
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.PureWhite
import java.io.File
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReelsSheet(
    currentUid: String?,
    reels: List<CloudReel>,
    reelLikes: List<CloudReelLike>,
    uploadProgress: Float?,
    isUploading: Boolean,
    onGetVideoSizeBytes: (Uri) -> Long,
    onUploadReel: (uri: Uri, caption: String, sector: String, onComplete: (Boolean) -> Unit) -> Unit,
    onResolveReelFile: suspend (CloudReel) -> Result<File>,
    onToggleLike: (String) -> Unit,
    onDeleteReel: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showComposer by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Black
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Reels",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = PureWhite,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { showComposer = !showComposer },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralSunset, contentColor = PureWhite),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("reels_toggle_composer_button")
                ) {
                    Icon(
                        if (showComposer) Icons.Rounded.PlayArrow else Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(if (showComposer) "Ver Reels" else "Subir")
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("reels_close_button")
                ) {
                    Icon(Icons.Rounded.Close, "Cerrar", tint = PureWhite)
                }
            }

            if (showComposer) {
                ReelComposer(
                    uploadProgress = uploadProgress,
                    isUploading = isUploading,
                    onGetVideoSizeBytes = onGetVideoSizeBytes,
                    onUploadReel = { uri, cap, sector ->
                        onUploadReel(uri, cap, sector) { ok ->
                            if (ok) showComposer = false
                        }
                    }
                )
            } else if (reels.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Rounded.VideoLibrary,
                            contentDescription = null,
                            tint = PureWhite.copy(alpha = 0.7f),
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            "Sin Reels todavía",
                            color = PureWhite,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Button(
                            onClick = { showComposer = true },
                            colors = ButtonDefaults.buttonColors(containerColor = CoralSunset, contentColor = PureWhite),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Subir el primero")
                        }
                    }
                }
            } else {
                val pagerState = rememberPagerState(pageCount = { reels.size })
                VerticalPager(
                    state = pagerState,
                    modifier = Modifier.weight(1f)
                ) { page ->
                    val reel = reels[page]
                    val isCurrentPage = pagerState.currentPage == page
                    val likes = reelLikes.filter { it.reelId == reel.id }
                    val likedByMe = currentUid != null && likes.any { it.authorUid == currentUid }
                    ReelPlayerPage(
                        reel = reel,
                        isCurrentPage = isCurrentPage,
                        likeCount = likes.size,
                        likedByMe = likedByMe,
                        canDelete = reel.authorUid == currentUid,
                        onResolveReelFile = onResolveReelFile,
                        onToggleLike = { onToggleLike(reel.id) },
                        onDelete = { onDeleteReel(reel.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ReelPlayerPage(
    reel: CloudReel,
    isCurrentPage: Boolean,
    likeCount: Int,
    likedByMe: Boolean,
    canDelete: Boolean,
    onResolveReelFile: suspend (CloudReel) -> Result<File>,
    onToggleLike: () -> Unit,
    onDelete: () -> Unit
) {
    var resolvedUri by remember(reel.id, reel.uploadType, reel.videoUrl) {
        mutableStateOf(
            if (reel.uploadType != "CHUNKS" && reel.videoUrl.startsWith("https://")) {
                runCatching { Uri.parse(reel.videoUrl) }.getOrNull()
            } else {
                null
            }
        )
    }
    var loading by remember(reel.id) { mutableStateOf(resolvedUri == null) }
    var loadError by remember(reel.id) { mutableStateOf<String?>(null) }
    var isPaused by remember(reel.id) { mutableStateOf(false) }
    var videoViewRef by remember(reel.id) { mutableStateOf<VideoView?>(null) }

    LaunchedEffect(reel.id, reel.uploadType) {
        if (reel.uploadType == "CHUNKS" && resolvedUri == null) {
            loading = true
            loadError = null
            onResolveReelFile(reel)
                .onSuccess { file ->
                    resolvedUri = Uri.fromFile(file)
                    loading = false
                }
                .onFailure {
                    loadError = "No se pudo cargar el video."
                    loading = false
                }
        }
    }

    LaunchedEffect(isCurrentPage, isPaused, resolvedUri) {
        val vv = videoViewRef ?: return@LaunchedEffect
        if (isCurrentPage && !isPaused && resolvedUri != null) {
            runCatching { if (!vv.isPlaying) vv.start() }
        } else {
            runCatching { if (vv.isPlaying) vv.pause() }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                if (resolvedUri != null) isPaused = !isPaused
            }
    ) {
        if (reel.thumbnailDataUrl.isNotBlank() && (resolvedUri == null || loading)) {
            DecodedPhotoImage(
                photoSource = reel.thumbnailDataUrl,
                contentDescription = reel.caption.ifBlank { "Reel" },
                contentScale = ContentScale.Crop,
                bypassDataSaver = true,
                modifier = Modifier.fillMaxSize()
            )
        }

        resolvedUri?.let { uri ->
            AndroidView(
                factory = { ctx ->
                    VideoView(ctx).apply {
                        videoViewRef = this
                        setOnPreparedListener { mp ->
                            mp.isLooping = true
                            if (isCurrentPage && !isPaused) start()
                        }
                        setOnErrorListener { _, _, _ ->
                            loadError = "Error al reproducir."
                            true
                        }
                        tag = uri.toString()
                        setVideoURI(uri)
                    }
                },
                update = { view ->
                    videoViewRef = view
                    if (view.tag != uri.toString()) {
                        view.tag = uri.toString()
                        view.setVideoURI(uri)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        if (loading) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PureWhite, strokeWidth = 3.dp, modifier = Modifier.size(28.dp))
            }
        } else if (loadError != null) {
            Surface(
                color = Color.Black.copy(alpha = 0.65f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Text(
                    loadError ?: "",
                    color = PureWhite,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        } else if (isPaused) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.48f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.PlayArrow, "Reproducir", tint = PureWhite, modifier = Modifier.size(38.dp))
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f)))
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
                .padding(end = 72.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                reel.authorName.ifBlank { "Vecino" },
                color = PureWhite,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            if (reel.sector.isNotBlank()) {
                Text(reel.sector, color = PureWhite.copy(alpha = 0.8f), style = MaterialTheme.typography.labelSmall)
            }
            if (reel.caption.isNotBlank()) {
                Text(reel.caption, color = PureWhite, style = MaterialTheme.typography.bodySmall)
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(
                onClick = onToggleLike,
                modifier = Modifier.testTag("reel_like_button")
            ) {
                Icon(
                    if (likedByMe) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Me gusta",
                    tint = if (likedByMe) CoralSunset else PureWhite,
                    modifier = Modifier.size(30.dp)
                )
            }
            Text("$likeCount", color = PureWhite, style = MaterialTheme.typography.labelMedium)
            if (canDelete) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("reel_delete_button")
                ) {
                    Icon(Icons.Rounded.Delete, "Eliminar", tint = CoralSunset)
                }
            }
        }
    }
}

@Composable
private fun ReelComposer(
    uploadProgress: Float?,
    isUploading: Boolean,
    onGetVideoSizeBytes: (Uri) -> Long,
    onUploadReel: (Uri, String, String) -> Unit
) {
    var caption by remember { mutableStateOf("") }
    var sector by remember { mutableStateOf("Centro") }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    var pickedSize by remember { mutableLongStateOf(0L) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val size = onGetVideoSizeBytes(uri)
            if (size > MAX_REEL_FILE_SIZE_BYTES) {
                val mb = String.format(Locale.US, "%.1f", size / (1024.0 * 1024.0))
                errorMsg = "El video pesa $mb MB. Máximo 10 MB."
                pickedUri = null
                pickedSize = 0L
            } else {
                errorMsg = null
                pickedUri = uri
                pickedSize = size.coerceAtLeast(0L)
            }
        }
    }

    val sizeMbText = remember(pickedSize) {
        if (pickedSize > 0L) String.format(Locale.US, "%.1f MB / 10 MB", pickedSize / (1024.0 * 1024.0))
        else "Máx. 10 MB"
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Nuevo Reel",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedButton(
                onClick = {
                    videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                },
                enabled = !isUploading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("reel_pick_video_button")
            ) {
                Icon(Icons.Rounded.VideoLibrary, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (pickedUri != null) "Video listo · $sizeMbText" else "Elegir video (máx. 10 MB)")
            }

            errorMsg?.let {
                Text(it, color = CoralSunset, style = MaterialTheme.typography.bodySmall)
            }

            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it.take(300) },
                label = { Text("Descripción") },
                enabled = !isUploading,
                minLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reel_caption_input")
            )

            OutlinedTextField(
                value = sector,
                onValueChange = { sector = it.take(60) },
                label = { Text("Sector") },
                singleLine = true,
                enabled = !isUploading,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reel_sector_input")
            )

            if (isUploading) {
                val pct = ((uploadProgress ?: 0f) * 100f).toInt().coerceIn(0, 100)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LinearProgressIndicator(
                        progress = { (uploadProgress ?: 0f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = CoralSunset
                    )
                    Text(
                        "Subiendo $pct%...",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Button(
                onClick = {
                    val uri = pickedUri ?: run {
                        errorMsg = "Elige un video primero."
                        return@Button
                    }
                    errorMsg = null
                    onUploadReel(uri, caption, sector.ifBlank { "Centro" })
                },
                enabled = pickedUri != null && !isUploading,
                colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = PureWhite),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("reel_publish_button")
            ) {
                Text(if (isUploading) "Publicando..." else "Publicar")
            }
        }
    }
}
