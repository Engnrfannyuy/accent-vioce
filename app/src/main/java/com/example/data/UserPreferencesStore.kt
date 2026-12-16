package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "accent_voice_preferences"
)

class UserPreferencesStore(private val appContext: Context) {

    private object Keys {
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val EMAIL = stringPreferencesKey("email")
        val DEFAULT_ACCENT_ID = stringPreferencesKey("default_accent_id")
        val DEFAULT_VOICE_ID = stringPreferencesKey("default_voice_id")
        val AUTO_PLAY = booleanPreferencesKey("auto_play")
        val SAVE_HISTORY = booleanPreferencesKey("save_history")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val LANGUAGE = stringPreferencesKey("language")
        val PRO_UNLOCKED = booleanPreferencesKey("pro_unlocked")
        val API_BASE_URL = stringPreferencesKey("api_base_url")
    }

    val profileFlow: Flow<UserProfile> = appContext.userPreferencesDataStore.data.map { prefs ->
        UserProfile(
            displayName = prefs[Keys.DISPLAY_NAME] ?: "Engnr Fannyuy",
            email = prefs[Keys.EMAIL] ?: "engnrbenignfannyuy@gmail.com",
            defaultAccentId = prefs[Keys.DEFAULT_ACCENT_ID] ?: "",
            defaultVoiceId = prefs[Keys.DEFAULT_VOICE_ID] ?: "",
            autoPlay = prefs[Keys.AUTO_PLAY] ?: true,
            saveHistory = prefs[Keys.SAVE_HISTORY] ?: true,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: false,
            language = prefs[Keys.LANGUAGE] ?: "English",
            proUnlocked = prefs[Keys.PRO_UNLOCKED] ?: true,
            apiBaseUrl = prefs[Keys.API_BASE_URL] ?: ""
        )
    }

    suspend fun updateField(key: String, value: Any) {
        appContext.userPreferencesDataStore.edit { prefs ->
            when (key) {
                "displayName" -> prefs[Keys.DISPLAY_NAME] = value.toString()
                "email" -> prefs[Keys.EMAIL] = value.toString()
                "defaultAccentId" -> prefs[Keys.DEFAULT_ACCENT_ID] = value.toString()
                "defaultVoiceId" -> prefs[Keys.DEFAULT_VOICE_ID] = value.toString()
                "autoPlay" -> prefs[Keys.AUTO_PLAY] = value as? Boolean ?: true
                "saveHistory" -> prefs[Keys.SAVE_HISTORY] = value as? Boolean ?: true
                "notificationsEnabled" -> prefs[Keys.NOTIFICATIONS_ENABLED] = value as? Boolean ?: false
                "language" -> prefs[Keys.LANGUAGE] = value.toString()
                "proUnlocked" -> prefs[Keys.PRO_UNLOCKED] = value as? Boolean ?: true
                "apiBaseUrl" -> prefs[Keys.API_BASE_URL] = value.toString().trim()
            }
        }
    }
}
