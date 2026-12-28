package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

data class PreparedReelVideo(
    val chunks: List<String>,
    val fileSizeBytes: Long,
    val durationSec: Int,
    val mimeType: String,
    val thumbnailDataUrl: String?
)

object ReelChunkManager {
    // 200 KB raw binary -> ~267 KB Base64 string (safely below Firestore's 1 MB doc limit)
    const val CHUNK_RAW_BYTES = 200 * 1024
    const val MAX_REEL_BYTES = 10L * 1024L * 1024L // 10 MB

    suspend fun prepareVideo(context: Context, uri: Uri): Result<PreparedReelVideo> =
        withContext(Dispatchers.IO) {
            runCatching {
                val resolver = context.contentResolver
                val mimeType = resolver.getType(uri)?.takeIf { it.startsWith("video/") } ?: "video/mp4"
                val rawBytes = resolver.openInputStream(uri)?.use { input ->
                    val out = ByteArrayOutputStream()
                    val buf = ByteArray(16 * 1024)
                    var total = 0L
                    while (true) {
                        val read = input.read(buf)
                        if (read <= 0) break
                        total += read
                        if (total > MAX_REEL_BYTES) {
                            throw IllegalArgumentException("Máximo 10 MB por video.")
                        }
                        out.write(buf, 0, read)
                    }
                    out.toByteArray()
                } ?: throw IllegalStateException("No se pudo leer el video.")

                if (rawBytes.isEmpty()) {
                    throw IllegalArgumentException("Video vacío.")
                }

                val chunks = mutableListOf<String>()
                var offset = 0
                while (offset < rawBytes.size) {
                    val end = minOf(offset + CHUNK_RAW_BYTES, rawBytes.size)
                    val encoded = Base64.encodeToString(rawBytes, offset, end - offset, Base64.NO_WRAP)
                    chunks += encoded
                    offset = end
                }
                if (chunks.size > 55) {
                    throw IllegalArgumentException("Máximo 10 MB por video.")
                }

                var durationSec = 0
                var thumbnailDataUrl: String? = null
                val retriever = MediaMetadataRetriever()
                try {
                    retriever.setDataSource(context, uri)
                    val durMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
                    durationSec = (durMs / 1000L).toInt().coerceIn(0, 180)
                    val frame = retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    if (frame != null) {
                        thumbnailDataUrl = encodeThumbnail(frame)
                        frame.recycle()
                    }
                } catch (_: Exception) {
                    // Metadata/thumbnail optional
                } finally {
                    runCatching { retriever.release() }
                }

                PreparedReelVideo(
                    chunks = chunks,
                    fileSizeBytes = rawBytes.size.toLong(),
                    durationSec = durationSec,
                    mimeType = mimeType.take(40),
                    thumbnailDataUrl = thumbnailDataUrl
                )
            }
        }

    private fun encodeThumbnail(bitmap: Bitmap): String? {
        val maxSide = 480
        val scale = minOf(1f, maxSide.toFloat() / maxOf(bitmap.width, bitmap.height).coerceAtLeast(1))
        val targetW = (bitmap.width * scale).toInt().coerceAtLeast(1)
        val targetH = (bitmap.height * scale).toInt().coerceAtLeast(1)
        val scaled = if (scale < 1f) Bitmap.createScaledBitmap(bitmap, targetW, targetH, true) else bitmap
        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 68, out)
        if (scaled !== bitmap) scaled.recycle()
        val dataUrl = "data:image/jpeg;base64," + Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        return dataUrl.takeIf { it.length <= 190_000 }
    }

    fun getCachedReelFile(context: Context, reelId: String): File {
        val dir = File(context.cacheDir, "reels")
        if (!dir.exists()) dir.mkdirs()
        return File(dir, "$reelId.mp4")
    }

    suspend fun writeChunksToCache(context: Context, reelId: String, orderedBase64Chunks: List<String>): File =
        withContext(Dispatchers.IO) {
            val target = getCachedReelFile(context, reelId)
            val tmp = File(target.parentFile, "$reelId.tmp")
            FileOutputStream(tmp).use { fos ->
                orderedBase64Chunks.forEach { b64 ->
                    fos.write(Base64.decode(b64, Base64.NO_WRAP))
                }
            }
            if (target.exists()) target.delete()
            tmp.renameTo(target)
            target
        }

    fun extractThumbnailSync(context: Context, uri: Uri): String? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            val frame = retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC) ?: return null
            val encoded = encodeThumbnail(frame)
            frame.recycle()
            encoded
        } catch (_: Exception) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }
}
