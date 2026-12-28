package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "pazl_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val HAPTICS = booleanPreferencesKey("haptics_enabled")
        val SOUND = booleanPreferencesKey("sound_enabled")
        val GHOST = booleanPreferencesKey("ghost_preview_default")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val UNLOCK_ALL = booleanPreferencesKey("unlock_all_preview")
        val COINS = intPreferencesKey("coins")
        val MUSIC_VOLUME = intPreferencesKey("music_volume_percent")
        val MUSIC_TRACK = stringPreferencesKey("selected_music_id")
    }

    val settings: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        AppSettings(
            hapticsEnabled = prefs[Keys.HAPTICS] ?: true,
            soundEnabled = prefs[Keys.SOUND] ?: true,
            ghostPreviewDefault = prefs[Keys.GHOST] ?: true,
            darkTheme = prefs[Keys.DARK_THEME] ?: false,
            unlockAllPreview = prefs[Keys.UNLOCK_ALL] ?: false,
            coins = prefs[Keys.COINS] ?: 120,
            musicVolumePercent = (prefs[Keys.MUSIC_VOLUME] ?: 50).coerceIn(0, 100),
            selectedMusicId = prefs[Keys.MUSIC_TRACK] ?: "auto",
        )
    }

    suspend fun setHaptics(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.HAPTICS] = enabled }
    }

    suspend fun setSound(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.SOUND] = enabled }
    }

    suspend fun setGhostPreview(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.GHOST] = enabled }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setUnlockAll(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.UNLOCK_ALL] = enabled }
    }

    suspend fun setMusicVolume(percent: Int) {
        context.settingsDataStore.edit { it[Keys.MUSIC_VOLUME] = percent.coerceIn(0, 100) }
    }

    suspend fun setSelectedMusicId(trackId: String) {
        context.settingsDataStore.edit { it[Keys.MUSIC_TRACK] = trackId }
    }

    suspend fun addCoins(delta: Int) {
        context.settingsDataStore.edit { prefs ->
            val current = prefs[Keys.COINS] ?: 120
            prefs[Keys.COINS] = (current + delta).coerceAtLeast(0)
        }
    }

    suspend fun spendCoins(amount: Int): Boolean {
        var success = false
        context.settingsDataStore.edit { prefs ->
            val current = prefs[Keys.COINS] ?: 120
            if (current >= amount) {
                prefs[Keys.COINS] = current - amount
                success = true
            }
        }
        return success
    }

    suspend fun resetCoins() {
        context.settingsDataStore.edit { it[Keys.COINS] = 120 }
    }
}
