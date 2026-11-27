package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ChameleonMood
import com.example.ui.theme.RusticPaletteMode
import com.example.ui.theme.RusticTextureMode
import com.example.ui.theme.RusticThemeSettings
import com.example.ui.theme.RusticTypographyProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.rusticThemeDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "rustic_theme_preferences"
)

/**
 * DataStore-backed local persistence for the user's selected Rustic palette,
 * textured backdrop style, vintage typography profile, and Chameleon mood.
 */
class ThemePreferencesRepository(private val context: Context) {

    private object Keys {
        val PALETTE_MODE = stringPreferencesKey("rustic_palette_mode")
        val TEXTURE_MODE = stringPreferencesKey("rustic_texture_mode")
        val TYPOGRAPHY_PROFILE = stringPreferencesKey("rustic_typography_profile")
        val CHAMELEON_MOOD = stringPreferencesKey("chameleon_mood")
    }

    val themeSettingsFlow: Flow<RusticThemeSettings> = context.rusticThemeDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            RusticThemeSettings(
                paletteMode = prefs[Keys.PALETTE_MODE]?.let { raw ->
                    RusticPaletteMode.entries.firstOrNull { it.name == raw }
                } ?: RusticPaletteMode.ESPRESSO_LEATHER,
                textureMode = prefs[Keys.TEXTURE_MODE]?.let { raw ->
                    RusticTextureMode.entries.firstOrNull { it.name == raw }
                } ?: RusticTextureMode.WOODGRAIN_AND_PARCHMENT,
                typographyProfile = prefs[Keys.TYPOGRAPHY_PROFILE]?.let { raw ->
                    RusticTypographyProfile.entries.firstOrNull { it.name == raw }
                } ?: RusticTypographyProfile.ANTIQUE_QUILL
            )
        }

    val chameleonMoodFlow: Flow<ChameleonMood> = context.rusticThemeDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            prefs[Keys.CHAMELEON_MOOD]?.let { raw ->
                ChameleonMood.entries.firstOrNull { it.name == raw }
            } ?: ChameleonMood.AUTO
        }

    suspend fun setPaletteMode(mode: RusticPaletteMode) {
        context.rusticThemeDataStore.edit { prefs ->
            prefs[Keys.PALETTE_MODE] = mode.name
        }
    }

    suspend fun setTextureMode(mode: RusticTextureMode) {
        context.rusticThemeDataStore.edit { prefs ->
            prefs[Keys.TEXTURE_MODE] = mode.name
        }
    }

    suspend fun setTypographyProfile(profile: RusticTypographyProfile) {
        context.rusticThemeDataStore.edit { prefs ->
            prefs[Keys.TYPOGRAPHY_PROFILE] = profile.name
        }
    }

    suspend fun setChameleonMood(mood: ChameleonMood) {
        context.rusticThemeDataStore.edit { prefs ->
            prefs[Keys.CHAMELEON_MOOD] = mood.name
        }
    }
}
