package com.example.util

import android.content.Context
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class EmergencyContact(
    val id: String,
    val name: String,
    val phone: String
)

/**
 * Local client-only preferences for theme, language, accessibility, data-saver, blocks, and widget sync.
 */
object AppPreferences {
    private const val PREFS_NAME = "primogenita_ui_prefs"
    private const val KEY_THEME_MODE = "theme_mode"
    private const val KEY_DATA_SAVER = "data_saver_enabled"
    private const val KEY_ULTRA_LIGHT = "ultra_light_mode"
    private const val KEY_SENIOR_MODE = "senior_mode"
    private const val KEY_LANG_CHOSEN = "language_chosen"
    private const val KEY_APP_LANGUAGE = "app_language"
    private const val KEY_AUTO_AUDIO_GPS = "auto_audio_gps"
    private const val KEY_AUTO_ARCHIVE_SOLD = "auto_archive_sold"
    private const val KEY_WIDGET_SECTOR = "widget_favorite_sector"
    private const val KEY_EMERGENCY_CONTACTS = "emergency_contacts"
    private const val KEY_BLOCKED_USERS = "blocked_user_ids"
    private const val KEY_MUTED_TARGETS = "muted_target_ids"

    private val _themeMode = MutableStateFlow(ThemeMode.SYSTEM)
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _dataSaverEnabled = MutableStateFlow(false)
    val dataSaverEnabled: StateFlow<Boolean> = _dataSaverEnabled.asStateFlow()

    private val _ultraLightModeEnabled = MutableStateFlow(false)
    val ultraLightModeEnabled: StateFlow<Boolean> = _ultraLightModeEnabled.asStateFlow()

    private val _seniorModeEnabled = MutableStateFlow(false)
    val seniorModeEnabled: StateFlow<Boolean> = _seniorModeEnabled.asStateFlow()

    private val _hasChosenLanguage = MutableStateFlow(false)
    val hasChosenLanguage: StateFlow<Boolean> = _hasChosenLanguage.asStateFlow()

    private val _appLanguage = MutableStateFlow(AudioGuideLanguage.ES)
    val appLanguage: StateFlow<AudioGuideLanguage> = _appLanguage.asStateFlow()

    private val _autoAudioGpsEnabled = MutableStateFlow(false)
    val autoAudioGpsEnabled: StateFlow<Boolean> = _autoAudioGpsEnabled.asStateFlow()

    private val _autoArchiveSoldChats = MutableStateFlow(true)
    val autoArchiveSoldChats: StateFlow<Boolean> = _autoArchiveSoldChats.asStateFlow()

    private val _favoriteWidgetSector = MutableStateFlow("Centro")
    val favoriteWidgetSector: StateFlow<String> = _favoriteWidgetSector.asStateFlow()

    private val _emergencyContacts = MutableStateFlow<List<EmergencyContact>>(emptyList())
    val emergencyContacts: StateFlow<List<EmergencyContact>> = _emergencyContacts.asStateFlow()

    private val _blockedUserIds = MutableStateFlow<Set<String>>(emptySet())
    val blockedUserIds: StateFlow<Set<String>> = _blockedUserIds.asStateFlow()

    private val _mutedTargetIds = MutableStateFlow<Set<String>>(emptySet())
    val mutedTargetIds: StateFlow<Set<String>> = _mutedTargetIds.asStateFlow()

    fun init(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val rawMode = prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name) ?: ThemeMode.SYSTEM.name
        _themeMode.value = runCatching { ThemeMode.valueOf(rawMode) }.getOrDefault(ThemeMode.SYSTEM)
        _dataSaverEnabled.value = prefs.getBoolean(KEY_DATA_SAVER, false)
        _ultraLightModeEnabled.value = prefs.getBoolean(KEY_ULTRA_LIGHT, false)
        _seniorModeEnabled.value = prefs.getBoolean(KEY_SENIOR_MODE, false)
        _hasChosenLanguage.value = prefs.getBoolean(KEY_LANG_CHOSEN, false)
        _appLanguage.value = AudioGuideLanguage.fromCode(prefs.getString(KEY_APP_LANGUAGE, "es"))
        _autoAudioGpsEnabled.value = prefs.getBoolean(KEY_AUTO_AUDIO_GPS, false)
        _autoArchiveSoldChats.value = prefs.getBoolean(KEY_AUTO_ARCHIVE_SOLD, true)
        _favoriteWidgetSector.value = prefs.getString(KEY_WIDGET_SECTOR, "Centro") ?: "Centro"
        _emergencyContacts.value = parseContacts(prefs.getString(KEY_EMERGENCY_CONTACTS, "").orEmpty())
        _blockedUserIds.value = prefs.getStringSet(KEY_BLOCKED_USERS, emptySet())?.toSet() ?: emptySet()
        _mutedTargetIds.value = prefs.getStringSet(KEY_MUTED_TARGETS, emptySet())?.toSet() ?: emptySet()
    }

    fun setThemeMode(context: Context, mode: ThemeMode) {
        _themeMode.value = mode
        edit(context) { putString(KEY_THEME_MODE, mode.name) }
    }

    fun setDataSaverEnabled(context: Context, enabled: Boolean) {
        _dataSaverEnabled.value = enabled
        edit(context) { putBoolean(KEY_DATA_SAVER, enabled) }
    }

    fun setUltraLightModeEnabled(context: Context, enabled: Boolean) {
        _ultraLightModeEnabled.value = enabled
        if (enabled) {
            _dataSaverEnabled.value = true
            edit(context) {
                putBoolean(KEY_ULTRA_LIGHT, true)
                putBoolean(KEY_DATA_SAVER, true)
            }
        } else {
            edit(context) { putBoolean(KEY_ULTRA_LIGHT, false) }
        }
    }

    fun setSeniorModeEnabled(context: Context, enabled: Boolean) {
        _seniorModeEnabled.value = enabled
        edit(context) { putBoolean(KEY_SENIOR_MODE, enabled) }
    }

    fun setAppLanguage(context: Context, language: AudioGuideLanguage, markChosen: Boolean = true) {
        _appLanguage.value = language
        if (markChosen) _hasChosenLanguage.value = true
        edit(context) {
            putString(KEY_APP_LANGUAGE, language.code)
            if (markChosen) putBoolean(KEY_LANG_CHOSEN, true)
        }
    }

    fun setAutoAudioGpsEnabled(context: Context, enabled: Boolean) {
        _autoAudioGpsEnabled.value = enabled
        edit(context) { putBoolean(KEY_AUTO_AUDIO_GPS, enabled) }
    }

    fun setAutoArchiveSoldChats(context: Context, enabled: Boolean) {
        _autoArchiveSoldChats.value = enabled
        edit(context) { putBoolean(KEY_AUTO_ARCHIVE_SOLD, enabled) }
    }

    fun setFavoriteWidgetSector(context: Context, sector: String) {
        val clean = sector.trim().ifBlank { "Centro" }
        _favoriteWidgetSector.value = clean
        edit(context) { putString(KEY_WIDGET_SECTOR, clean) }
    }

    fun addEmergencyContact(context: Context, name: String, phone: String) {
        val cleanName = name.trim().replace("|", " ").replace(";", " ")
        val cleanPhone = phone.trim().replace("|", "").replace(";", "")
        if (cleanName.isBlank() || cleanPhone.length < 7) return
        val next = (_emergencyContacts.value + EmergencyContact("ec_${System.currentTimeMillis()}", cleanName, cleanPhone)).take(5)
        _emergencyContacts.value = next
        edit(context) { putString(KEY_EMERGENCY_CONTACTS, serializeContacts(next)) }
    }

    fun removeEmergencyContact(context: Context, id: String) {
        val next = _emergencyContacts.value.filterNot { it.id == id }
        _emergencyContacts.value = next
        edit(context) { putString(KEY_EMERGENCY_CONTACTS, serializeContacts(next)) }
    }

    fun toggleBlockedUser(context: Context, uid: String) {
        if (uid.isBlank()) return
        val current = _blockedUserIds.value.toMutableSet()
        if (!current.add(uid)) current.remove(uid)
        _blockedUserIds.value = current
        edit(context) { putStringSet(KEY_BLOCKED_USERS, current) }
    }

    fun toggleMutedTarget(context: Context, targetId: String) {
        if (targetId.isBlank()) return
        val current = _mutedTargetIds.value.toMutableSet()
        if (!current.add(targetId)) current.remove(targetId)
        _mutedTargetIds.value = current
        edit(context) { putStringSet(KEY_MUTED_TARGETS, current) }
    }

    private fun parseContacts(raw: String): List<EmergencyContact> {
        if (raw.isBlank()) return emptyList()
        return raw.split(";").mapNotNull { entry ->
            val parts = entry.split("|")
            if (parts.size == 3) EmergencyContact(parts[0], parts[1], parts[2]) else null
        }
    }

    private fun serializeContacts(list: List<EmergencyContact>): String =
        list.joinToString(";") { "${it.id}|${it.name}|${it.phone}" }

    private inline fun edit(context: Context, block: android.content.SharedPreferences.Editor.() -> Unit) {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .apply(block)
            .apply()
    }
}
