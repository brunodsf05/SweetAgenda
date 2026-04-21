package dev.brunodsf05.sweetagenda.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemePolarity {
    AUTO, LIGHT, DARK
}

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class ThemeRepository(private val context: Context) {
    private val themeKey = stringPreferencesKey("theme_polarity")

    val themePolarity: Flow<ThemePolarity> = context.dataStore.data
        .map { preferences ->
            val polarityName = preferences[themeKey] ?: ThemePolarity.AUTO.name
            ThemePolarity.valueOf(polarityName)
        }

    suspend fun setThemePolarity(polarity: ThemePolarity) {
        context.dataStore.edit { preferences ->
            preferences[themeKey] = polarity.name
        }
    }
}
