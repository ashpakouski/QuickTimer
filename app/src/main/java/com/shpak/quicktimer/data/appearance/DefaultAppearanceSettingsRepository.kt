package com.shpak.quicktimer.data.appearance

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.shpak.quicktimer.domain.appearance.AppearanceSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

private val Context.appearanceDataStore: DataStore<Preferences> by preferencesDataStore("appearance_preferences")
private val KEY_IS_DYNAMIC_COLOR_ENABLED = booleanPreferencesKey("is_dynamic_color_enabled")

class DefaultAppearanceSettingsRepository(context: Context) : AppearanceSettingsRepository {
    private val dataStore = context.applicationContext.appearanceDataStore

    override val isDynamicColorEnabled: Flow<Boolean> = dataStore.data
        .map { preferences ->
            preferences[KEY_IS_DYNAMIC_COLOR_ENABLED] ?: false
        }
        .distinctUntilChanged()

    override suspend fun setDynamicColorEnabled(isEnabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_IS_DYNAMIC_COLOR_ENABLED] = isEnabled
        }
    }
}