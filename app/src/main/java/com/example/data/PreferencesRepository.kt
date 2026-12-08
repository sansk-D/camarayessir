package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppPreferences
import com.example.model.BackgroundPreset
import com.example.model.RingLightPreset
import com.example.model.TimestampColorPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "neocam_y2k_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val BACKGROUND_PRESET = stringPreferencesKey("background_preset")
        val CUSTOM_BACKGROUND_PATH = stringPreferencesKey("custom_background_path")
        val RING_LIGHT_ENABLED = booleanPreferencesKey("ring_light_enabled")
        val RING_LIGHT_COLOR = longPreferencesKey("ring_light_color")
        val RING_LIGHT_INTENSITY = floatPreferencesKey("ring_light_intensity")
        val TIMESTAMP_ENABLED = booleanPreferencesKey("timestamp_enabled")
        val TIMESTAMP_COLOR = longPreferencesKey("timestamp_color")
        val WELCOME_NAME = stringPreferencesKey("welcome_name")
    }

    val preferencesFlow: Flow<AppPreferences> = context.dataStore.data.map { prefs ->
        AppPreferences(
            backgroundPreset = BackgroundPreset.fromId(
                prefs[Keys.BACKGROUND_PRESET] ?: BackgroundPreset.NEON_CITY.id
            ),
            customBackgroundPath = prefs[Keys.CUSTOM_BACKGROUND_PATH],
            ringLightEnabled = prefs[Keys.RING_LIGHT_ENABLED] ?: true,
            ringLightColorArgb = prefs[Keys.RING_LIGHT_COLOR] ?: RingLightPreset.NEON_GREEN.colorArgb,
            ringLightIntensity = prefs[Keys.RING_LIGHT_INTENSITY] ?: 0.78f,
            timestampEnabled = prefs[Keys.TIMESTAMP_ENABLED] ?: true,
            timestampColorArgb = prefs[Keys.TIMESTAMP_COLOR] ?: TimestampColorPreset.NEON_GREEN.colorArgb,
            welcomeName = prefs[Keys.WELCOME_NAME] ?: "pdaniel"
        )
    }

    suspend fun setBackgroundPreset(preset: BackgroundPreset) {
        context.dataStore.edit { it[Keys.BACKGROUND_PRESET] = preset.id }
    }

    suspend fun setCustomBackgroundPath(path: String) {
        context.dataStore.edit {
            it[Keys.CUSTOM_BACKGROUND_PATH] = path
            it[Keys.BACKGROUND_PRESET] = BackgroundPreset.CUSTOM_PHOTO.id
        }
    }

    suspend fun setRingLightEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.RING_LIGHT_ENABLED] = enabled }
    }

    suspend fun setRingLightColor(colorArgb: Long) {
        context.dataStore.edit { it[Keys.RING_LIGHT_COLOR] = colorArgb }
    }

    suspend fun setRingLightIntensity(intensity: Float) {
        context.dataStore.edit { it[Keys.RING_LIGHT_INTENSITY] = intensity.coerceIn(0.1f, 1.0f) }
    }

    suspend fun setTimestampEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.TIMESTAMP_ENABLED] = enabled }
    }

    suspend fun setTimestampColor(colorArgb: Long) {
        context.dataStore.edit { it[Keys.TIMESTAMP_COLOR] = colorArgb }
    }

    suspend fun setWelcomeName(name: String) {
        val cleaned = name.trim().ifEmpty { "pdaniel" }
        context.dataStore.edit { it[Keys.WELCOME_NAME] = cleaned }
    }
}
