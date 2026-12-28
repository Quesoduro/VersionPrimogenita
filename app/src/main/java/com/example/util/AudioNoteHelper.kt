package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.util.Base64
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

data class RecordedAudioNote(
    val dataUrl: String,
    val durationSec: Int
)

/**
 * Records short AAC/MP4 voice notes compressed for Firestore (<150 KB base64)
 * and plays them back asynchronously with proper AudioAttributes so receivers
 * can reliably hear every voice note.
 */
object AudioNoteHelper {
    const val MAX_DURATION_SEC = 12
    private const val MAX_DATA_URL_LEN = 180_000
    private const val DATA_PREFIX = "data:audio/mp4;base64,"
    private val ANY_AUDIO_PREFIX_REGEX = Regex("^data:audio/[^;]+;base64,", RegexOption.IGNORE_CASE)

    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var recordStartMs: Long = 0L

    private var player: MediaPlayer? = null
    private var activePlayFile: File? = null

    private val _playingMessageId = MutableStateFlow<String?>(null)
    val playingMessageId: StateFlow<String?> = _playingMessageId.asStateFlow()

    private val _playbackError = MutableStateFlow<String?>(null)
    val playbackError: StateFlow<String?> = _playbackError.asStateFlow()

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    fun startRecording(context: Context): Result<Unit> = runCatching {
        stopRecordingAndDiscard()
        stopPlayback()
        val file = File(context.cacheDir, "chat_voice_${System.currentTimeMillis()}.m4a")
        val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }
        mr.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setAudioChannels(1)
            setAudioSamplingRate(16000)
            setAudioEncodingBitRate(24000)
            setMaxDuration(MAX_DURATION_SEC * 1000)
            setOutputFile(file.absolutePath)
            prepare()
            start()
        }
        recorder = mr
        outputFile = file
        recordStartMs = System.currentTimeMillis()
        _isRecording.value = true
    }.onFailure {
        stopRecordingAndDiscard()
    }

    fun stopRecordingAndEncode(): Result<RecordedAudioNote> = runCatching {
        val mr = recorder ?: throw IllegalStateException("No hay grabación activa")
        val file = outputFile ?: throw IllegalStateException("Archivo de audio no disponible")
        val durationSec = (((System.currentTimeMillis() - recordStartMs) / 1000L).toInt())
            .coerceIn(1, MAX_DURATION_SEC)
        try {
            mr.stop()
        } finally {
            mr.release()
            recorder = null
            _isRecording.value = false
        }
        val bytes = file.readBytes()
        file.delete()
        outputFile = null
        if (bytes.isEmpty()) throw IllegalStateException("El audio está vacío")
        val encoded = DATA_PREFIX + Base64.encodeToString(bytes, Base64.NO_WRAP)
        if (encoded.length > MAX_DATA_URL_LEN) {
            throw IllegalStateException("El audio es demasiado largo (máx. $MAX_DURATION_SEC s)")
        }
        RecordedAudioNote(dataUrl = encoded, durationSec = durationSec)
    }.onFailure {
        stopRecordingAndDiscard()
    }

    fun stopRecordingAndDiscard() {
        try {
            recorder?.stop()
        } catch (_: Exception) {
        }
        try {
            recorder?.release()
        } catch (_: Exception) {
        }
        recorder = null
        outputFile?.delete()
        outputFile = null
        _isRecording.value = false
    }

    fun togglePlayback(
        context: Context,
        messageId: String,
        dataUrl: String,
        onError: ((String) -> Unit)? = null
    ): Result<Unit> = runCatching {
        _playbackError.value = null
        if (_playingMessageId.value == messageId) {
            stopPlayback()
            return@runCatching
        }
        stopPlayback()
        val trimmed = dataUrl.trim()
        val ext = when {
            trimmed.startsWith("data:audio/3gpp", ignoreCase = true) -> "3gp"
            trimmed.startsWith("data:audio/ogg", ignoreCase = true) -> "ogg"
            trimmed.startsWith("data:audio/mpeg", ignoreCase = true) -> "mp3"
            trimmed.startsWith("data:audio/wav", ignoreCase = true) -> "wav"
            else -> "m4a"
        }
        val base64Payload = trimmed
            .replace(ANY_AUDIO_PREFIX_REGEX, "")
            .replace("\\s".toRegex(), "")
        if (base64Payload.isBlank()) {
            throw IllegalArgumentException("El audio recibido está vacío")
        }
        val bytes = Base64.decode(base64Payload, Base64.DEFAULT)
        if (bytes.isEmpty()) {
            throw IllegalArgumentException("No se pudieron decodificar los datos del audio")
        }
        val tempFile = File(context.cacheDir, "play_voice_${System.currentTimeMillis()}_${messageId.hashCode()}.$ext")
        tempFile.writeBytes(bytes)
        activePlayFile = tempFile

        val mp = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            setVolume(1.0f, 1.0f)
            setDataSource(tempFile.absolutePath)
            setOnPreparedListener { mediaPlayer ->
                try {
                    mediaPlayer.start()
                } catch (e: Exception) {
                    val msg = "No se pudo iniciar la reproducción"
                    _playbackError.value = msg
                    onError?.invoke(msg)
                    stopPlayback()
                }
            }
            setOnCompletionListener {
                stopPlayback()
            }
            setOnErrorListener { _, what, extra ->
                val msg = "Error de reproducción ($what/$extra)"
                _playbackError.value = msg
                onError?.invoke(msg)
                stopPlayback()
                true
            }
            prepareAsync()
        }
        player = mp
        _playingMessageId.value = messageId
    }.onFailure { err ->
        val msg = err.localizedMessage ?: "No se pudo reproducir el audio"
        _playbackError.value = msg
        onError?.invoke(msg)
        stopPlayback()
    }

    fun stopPlayback() {
        try {
            if (player?.isPlaying == true) {
                player?.stop()
            }
        } catch (_: Exception) {
        }
        try {
            player?.reset()
        } catch (_: Exception) {
        }
        try {
            player?.release()
        } catch (_: Exception) {
        }
        player = null
        activePlayFile?.delete()
        activePlayFile = null
        _playingMessageId.value = null
    }
}
