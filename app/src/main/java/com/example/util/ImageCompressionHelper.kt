package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max

object ImageCompressionHelper {
    private const val MAX_DIM_PX = 720
    private const val MAX_BYTES = 115_000
    private const val AVATAR_DIM_PX = 256
    private const val AVATAR_MAX_BYTES = 60_000

    suspend fun compressUriToDataUrl(context: Context, uri: Uri): Result<String> =
        compressWithLimits(context, uri, MAX_DIM_PX, MAX_BYTES, 175_000)

    suspend fun compressAvatarToDataUrl(context: Context, uri: Uri): Result<String> =
        compressWithLimits(context, uri, AVATAR_DIM_PX, AVATAR_MAX_BYTES, 120_000)

    private suspend fun compressWithLimits(
        context: Context,
        uri: Uri,
        maxDimPx: Int,
        targetMaxBytes: Int,
        hardMaxBytes: Int
    ): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val decoded = decodeBitmapSafely(context, uri, maxDimPx)
                    ?: return@withContext Result.failure(
                        IllegalArgumentException("No se pudo leer la imagen seleccionada")
                    )

                var current = scaleToMaxDim(decoded, maxDimPx)
                val out = ByteArrayOutputStream()

                // First pass: reduce JPEG quality until targetMaxBytes
                var quality = 82
                out.reset()
                current.compress(Bitmap.CompressFormat.JPEG, quality, out)
                while (out.size() > targetMaxBytes && quality > 30) {
                    out.reset()
                    quality -= 12
                    current.compress(Bitmap.CompressFormat.JPEG, quality, out)
                }

                // Second pass: if still over hardMaxBytes (very noisy photo), downscale dimensions cleanly
                var attempts = 0
                while (out.size() > hardMaxBytes && attempts < 3 && max(current.width, current.height) > 96) {
                    val nextW = (current.width * 0.72f).toInt().coerceAtLeast(64)
                    val nextH = (current.height * 0.72f).toInt().coerceAtLeast(64)
                    val shrunk = Bitmap.createScaledBitmap(current, nextW, nextH, true)
                    if (shrunk != current) current.recycle()
                    current = shrunk
                    out.reset()
                    current.compress(Bitmap.CompressFormat.JPEG, 60, out)
                    attempts++
                }
                current.recycle()

                if (out.size() > hardMaxBytes) {
                    return@withContext Result.failure(
                        IllegalStateException("La foto es muy pesada. Prueba con otra imagen.")
                    )
                }

                val b64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                Result.success("data:image/jpeg;base64,$b64")
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    private fun decodeBitmapSafely(context: Context, uri: Uri, maxDimPx: Int): Bitmap? {
        // 1. Try reading bounds with BitmapFactory (decodeStream with inJustDecodeBounds=true always returns null)
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
        }

        if (bounds.outWidth > 0 && bounds.outHeight > 0) {
            val maxSide = max(bounds.outWidth, bounds.outHeight)
            var sampleSize = 1
            while (maxSide / sampleSize > maxDimPx * 2) {
                sampleSize *= 2
            }
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val bmp = runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, opts)
                }
            }.getOrNull()
            if (bmp != null) return bmp
        }

        // 2. Fallback for HEIC / WebP / ContentProvider sources via ImageDecoder (API 28+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val decoded = runCatching {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    val w = info.size.width
                    val h = info.size.height
                    val longest = max(w, h)
                    if (longest > maxDimPx * 2 && w > 0 && h > 0) {
                        val factor = (maxDimPx * 2f) / longest.toFloat()
                        decoder.setTargetSize(
                            (w * factor).toInt().coerceAtLeast(1),
                            (h * factor).toInt().coerceAtLeast(1)
                        )
                    }
                }
            }.getOrNull()
            if (decoded != null) return decoded
        }

        // 3. Final direct BitmapFactory decode without bounds pre-check
        return runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        }.getOrNull()
    }

    private fun scaleToMaxDim(rawBitmap: Bitmap, maxDimPx: Int): Bitmap {
        val longest = max(rawBitmap.width, rawBitmap.height).coerceAtLeast(1)
        val scale = minOf(1f, maxDimPx.toFloat() / longest)
        if (scale >= 1f) return rawBitmap
        val targetW = (rawBitmap.width * scale).toInt().coerceAtLeast(1)
        val targetH = (rawBitmap.height * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(rawBitmap, targetW, targetH, true).also {
            if (it != rawBitmap) rawBitmap.recycle()
        }
    }
}
