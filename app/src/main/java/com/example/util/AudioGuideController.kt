package com.example.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

/**
 * Top 20 international & regional visitor languages for Venezuela & Estado Sucre.
 */
enum class AudioGuideLanguage(
    val code: String,
    val displayName: String,
    val nativeLabel: String,
    val flagEmoji: String,
    val localeCandidates: List<Locale>
) {
    ES(
        code = "es",
        displayName = "Español",
        nativeLabel = "Español",
        flagEmoji = "🇻🇪",
        localeCandidates = listOf(Locale("es", "VE"), Locale("es", "US"), Locale("es", "ES"), Locale("es"))
    ),
    EN(
        code = "en",
        displayName = "Inglés",
        nativeLabel = "English",
        flagEmoji = "🇺🇸",
        localeCandidates = listOf(Locale.US, Locale.UK, Locale("en"))
    ),
    PT(
        code = "pt",
        displayName = "Portugués",
        nativeLabel = "Português",
        flagEmoji = "🇧🇷",
        localeCandidates = listOf(Locale("pt", "BR"), Locale("pt", "PT"), Locale("pt"))
    ),
    FR(
        code = "fr",
        displayName = "Francés",
        nativeLabel = "Français",
        flagEmoji = "🇫🇷",
        localeCandidates = listOf(Locale.FRANCE, Locale.FRENCH, Locale("fr"))
    ),
    IT(
        code = "it",
        displayName = "Italiano",
        nativeLabel = "Italiano",
        flagEmoji = "🇮🇹",
        localeCandidates = listOf(Locale.ITALY, Locale.ITALIAN, Locale("it"))
    ),
    DE(
        code = "de",
        displayName = "Alemán",
        nativeLabel = "Deutsch",
        flagEmoji = "🇩🇪",
        localeCandidates = listOf(Locale.GERMANY, Locale.GERMAN, Locale("de"))
    ),
    RU(
        code = "ru",
        displayName = "Ruso",
        nativeLabel = "Русский",
        flagEmoji = "🇷🇺",
        localeCandidates = listOf(Locale("ru", "RU"), Locale("ru"))
    ),
    ZH(
        code = "zh",
        displayName = "Chino",
        nativeLabel = "中文",
        flagEmoji = "🇨🇳",
        localeCandidates = listOf(Locale.SIMPLIFIED_CHINESE, Locale("zh", "CN"), Locale("zh"))
    ),
    AR(
        code = "ar",
        displayName = "Árabe",
        nativeLabel = "العربية",
        flagEmoji = "🇸🇦",
        localeCandidates = listOf(Locale("ar", "SA"), Locale("ar", "EG"), Locale("ar"))
    ),
    NL(
        code = "nl",
        displayName = "Neerlandés",
        nativeLabel = "Nederlands",
        flagEmoji = "🇳🇱",
        localeCandidates = listOf(Locale("nl", "NL"), Locale("nl"))
    ),
    PL(
        code = "pl",
        displayName = "Polaco",
        nativeLabel = "Polski",
        flagEmoji = "🇵🇱",
        localeCandidates = listOf(Locale("pl", "PL"), Locale("pl"))
    ),
    TR(
        code = "tr",
        displayName = "Turco",
        nativeLabel = "Türkçe",
        flagEmoji = "🇹🇷",
        localeCandidates = listOf(Locale("tr", "TR"), Locale("tr"))
    ),
    JA(
        code = "ja",
        displayName = "Japonés",
        nativeLabel = "日本語",
        flagEmoji = "🇯🇵",
        localeCandidates = listOf(Locale.JAPAN, Locale.JAPANESE, Locale("ja"))
    ),
    KO(
        code = "ko",
        displayName = "Coreano",
        nativeLabel = "한국어",
        flagEmoji = "🇰🇷",
        localeCandidates = listOf(Locale.KOREA, Locale.KOREAN, Locale("ko"))
    ),
    SV(
        code = "sv",
        displayName = "Sueco",
        nativeLabel = "Svenska",
        flagEmoji = "🇸🇪",
        localeCandidates = listOf(Locale("sv", "SE"), Locale("sv"))
    ),
    EL(
        code = "el",
        displayName = "Griego",
        nativeLabel = "Ελληνικά",
        flagEmoji = "🇬🇷",
        localeCandidates = listOf(Locale("el", "GR"), Locale("el"))
    ),
    RO(
        code = "ro",
        displayName = "Rumano",
        nativeLabel = "Română",
        flagEmoji = "🇷🇴",
        localeCandidates = listOf(Locale("ro", "RO"), Locale("ro"))
    ),
    CS(
        code = "cs",
        displayName = "Checo",
        nativeLabel = "Čeština",
        flagEmoji = "🇨🇿",
        localeCandidates = listOf(Locale("cs", "CZ"), Locale("cs"))
    ),
    HE(
        code = "he",
        displayName = "Hebreo",
        nativeLabel = "עברית",
        flagEmoji = "🇮🇱",
        localeCandidates = listOf(Locale("iw", "IL"), Locale("he", "IL"), Locale("he"))
    ),
    UK(
        code = "uk",
        displayName = "Ucraniano",
        nativeLabel = "Українська",
        flagEmoji = "🇺🇦",
        localeCandidates = listOf(Locale("uk", "UA"), Locale("uk"))
    );

    companion object {
        fun fromCode(code: String?): AudioGuideLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ES
    }
}

class AudioGuideController(context: Context) {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var initialized = false
    private var currentLanguage = AudioGuideLanguage.ES

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _speakingSpotId = MutableStateFlow<String?>(null)
    val speakingSpotId: StateFlow<String?> = _speakingSpotId.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        try {
            tts = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val engine = tts ?: return@TextToSpeech
                    applyLanguageToEngine(engine, currentLanguage)
                    engine.setSpeechRate(0.95f)
                    engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            _isSpeaking.value = true
                            _speakingSpotId.value = utteranceId
                        }

                        override fun onDone(utteranceId: String?) {
                            _isSpeaking.value = false
                            _speakingSpotId.value = null
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            _isSpeaking.value = false
                            _speakingSpotId.value = null
                            _error.value = "No se pudo reproducir la audioguía"
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            _isSpeaking.value = false
                            _speakingSpotId.value = null
                            _error.value = "No se pudo reproducir la audioguía"
                        }
                    })
                    initialized = true
                    _isReady.value = true
                } else {
                    _error.value = "Motor de audioguía no disponible"
                }
            }
        } catch (_: Exception) {
            _error.value = "No se pudo iniciar la audioguía"
        }
    }

    private fun applyLanguageToEngine(engine: TextToSpeech, language: AudioGuideLanguage): Boolean {
        _error.value = null
        for (loc in language.localeCandidates) {
            val res = runCatching { engine.setLanguage(loc) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
            if (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED) {
                return true
            }
        }
        _error.value = "Voz en ${language.displayName} no instalada en este dispositivo; puedes leer el guion traducido o usar el Guía IA."
        return false
    }

    fun setLanguage(language: AudioGuideLanguage) {
        currentLanguage = language
        val wasSpeaking = _isSpeaking.value
        if (wasSpeaking) stop()
        val engine = tts
        if (initialized && engine != null) {
            applyLanguageToEngine(engine, language)
        }
    }

    fun speak(
        spotId: String,
        title: String,
        script: String,
        language: AudioGuideLanguage = currentLanguage
    ) {
        currentLanguage = language
        _error.value = null
        val engine = tts
        if (!initialized || engine == null) {
            _error.value = "Inicializando audioguía..."
            return
        }
        val voiceSupported = applyLanguageToEngine(engine, language)
        if (!voiceSupported) {
            _isSpeaking.value = false
            _speakingSpotId.value = null
            return
        }
        val text = "$title. $script"
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, spotId)
        _isSpeaking.value = true
        _speakingSpotId.value = spotId
    }

    fun stop() {
        try {
            tts?.stop()
        } catch (_: Exception) {
            // Safe cleanup
        }
        _isSpeaking.value = false
        _speakingSpotId.value = null
    }

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
            // Safe shutdown
        }
        tts = null
        initialized = false
        _isReady.value = false
        _isSpeaking.value = false
        _speakingSpotId.value = null
    }
}
