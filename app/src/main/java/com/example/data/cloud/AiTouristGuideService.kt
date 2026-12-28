package com.example.data.cloud

import android.util.Log
import com.example.data.local.WeatherCacheEntity
import com.example.util.AudioGuideLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "AiTouristGuideService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

data class AiGuideChatTurn(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val timestampMillis: Long = System.currentTimeMillis()
)

sealed interface AiGuideUiState {
    data object Idle : AiGuideUiState
    data object Loading : AiGuideUiState
    data class Streaming(val partialText: String) : AiGuideUiState
    data class Success(val text: String) : AiGuideUiState
    data class Error(val message: String) : AiGuideUiState
}

class AiTouristGuideService {

    private fun buildSystemInstruction(): Content = content {
        text(
            """
            You are "Guía Primogénita", an expert, warm, and practical local tourist guide for Cumaná (founded 1515, the oldest permanent European city on the American mainland) and Estado Sucre, Venezuela (including Parque Nacional Mochima, Península de Araya, Carúpano, Río Caribe, Aguas de Moisés, and Paria).
            Always answer in the user's requested language accurately and naturally.
            Provide concrete, realistic local advice covering:
            - Historic landmarks: Castillo San Antonio de la Eminencia, Basílica de Santa Inés, Casa Natal de Andrés Eloy Blanco, Catedral Metropolitana, Teatro Luis Mariano Rivera, Museo Gran Mariscal de Ayacucho, Río Manzanares, Castillo Santiago de Arroyo en Araya.
            - Beaches & Mochima: Playa San Luis, Playa Los Bordones, Embarcadero de Mochima, Playa Blanca, La Piscina, Playa Colorada, Playa Arapito (boat timings 7:30 a.m.-4:30 p.m., sunscreen, waterproof bags).
            - Gastronomy: empanada de cazón, pabellón oriental, chucho frito, sancocho de pescado, gofio cumanés, turrón de coco, cacao de Paria.
            - Practical tips: Pago Móvil, low-denomination USD cash, morning/late-afternoon sun hours, safety & local cordiality.
            Keep answers concise, engaging, and structured with clear short paragraphs or bullet points when planning itineraries.
            """.trimIndent()
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = buildSystemInstruction(),
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel: GenerativeModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel: GenerativeModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun sendGuideMessageStream(
        userMessage: String,
        historyTurns: List<AiGuideChatTurn>,
        language: AudioGuideLanguage,
        weather: WeatherCacheEntity,
        currentStopTitle: String,
        onPartialChunk: (String) -> Unit
    ): String {
        val chatHistory = historyTurns.takeLast(10).map { turn ->
            content(if (turn.isUser) "user" else "model") {
                text(turn.text)
            }
        }
        val contextPrefix = buildString {
            append("[Contexto en vivo · Idioma requerido: ${language.nativeLabel} (${language.displayName}, code=${language.code}). ")
            append("Clima actual en Cumaná: ${weather.tempC.toInt()}°C, ${weather.conditionLabel}, mar: ${weather.seaConditionLabel}, olas ${weather.waveHeightM} m, viento ${weather.windKmh.toInt()} km/h. ")
            if (currentStopTitle.isNotBlank()) {
                append("Parada activa del usuario: $currentStopTitle.")
            }
            append("]\n\n")
            append(userMessage.trim())
        }

        return runWithFallback { model ->
            val chat = model.startChat(history = chatHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(contextPrefix).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartialChunk(buffer.toString())
                }
            }
            buffer.toString()
        }
    }
}
