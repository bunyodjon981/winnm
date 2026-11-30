package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "jonli_fon_prefs")

data class UserSettingsState(
    val selectedWallpaperId: Int = 13,
    val clickEffect: ClickEffectType = ClickEffectType.RIPPLE_WAVE,
    val snowIntensity: Float = 0.85f,
    val snowSpeed: Float = 1.45f,
    val favoriteIds: Set<Int> = setOf(13, 14, 113, 213)
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val SELECTED_WALLPAPER_ID = intPreferencesKey("selected_wallpaper_id")
        val CLICK_EFFECT = stringPreferencesKey("click_effect")
        val SNOW_INTENSITY = floatPreferencesKey("snow_intensity")
        val SNOW_SPEED = floatPreferencesKey("snow_speed")
        val FAVORITES = stringSetPreferencesKey("favorites")
    }

    val settingsFlow: Flow<UserSettingsState> = context.dataStore.data.map { prefs ->
        val wallpaperId = prefs[Keys.SELECTED_WALLPAPER_ID] ?: 13
        val clickEffectName = prefs[Keys.CLICK_EFFECT] ?: ClickEffectType.RIPPLE_WAVE.name
        val clickEffect = runCatching { ClickEffectType.valueOf(clickEffectName) }
            .getOrDefault(ClickEffectType.RIPPLE_WAVE)
        val snowIntensity = prefs[Keys.SNOW_INTENSITY] ?: 0.85f
        val snowSpeed = prefs[Keys.SNOW_SPEED] ?: 1.45f
        val favorites = prefs[Keys.FAVORITES]
            ?.mapNotNull { it.toIntOrNull() }
            ?.toSet()
            ?: setOf(13, 14, 113, 213)

        UserSettingsState(
            selectedWallpaperId = wallpaperId,
            clickEffect = clickEffect,
            snowIntensity = snowIntensity,
            snowSpeed = snowSpeed,
            favoriteIds = favorites
        )
    }

    suspend fun setSelectedWallpaper(id: Int) {
        context.dataStore.edit { it[Keys.SELECTED_WALLPAPER_ID] = id }
    }

    suspend fun setClickEffect(effect: ClickEffectType) {
        context.dataStore.edit { it[Keys.CLICK_EFFECT] = effect.name }
    }

    suspend fun setSnowIntensity(intensity: Float) {
        context.dataStore.edit { it[Keys.SNOW_INTENSITY] = intensity.coerceIn(0.25f, 1.5f) }
    }

    suspend fun setSnowSpeed(speed: Float) {
        context.dataStore.edit { it[Keys.SNOW_SPEED] = speed.coerceIn(0.5f, 2.4f) }
    }

    suspend fun toggleFavorite(id: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITES]?.toMutableSet() ?: mutableSetOf("13", "14", "113", "213")
            val key = id.toString()
            if (!current.add(key)) {
                current.remove(key)
            }
            prefs[Keys.FAVORITES] = current
        }
    }

    suspend fun clearAllPreferences() {
        context.dataStore.edit { it.clear() }
    }
}
