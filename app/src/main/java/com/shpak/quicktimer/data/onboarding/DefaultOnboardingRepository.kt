package com.shpak.quicktimer.data.onboarding

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.shpak.quicktimer.domain.onboarding.OnboardingRepository
import kotlinx.coroutines.flow.first

private val Context.onboardingDataStore: DataStore<Preferences> by preferencesDataStore("onboarding_preferences")
private val KEY_IS_COMPLETED = booleanPreferencesKey("is_completed")

class DefaultOnboardingRepository(context: Context) : OnboardingRepository {
    private val dataStore = context.applicationContext.onboardingDataStore

    override suspend fun isCompleted(): Boolean = dataStore.data.first()[KEY_IS_COMPLETED] ?: false

    override suspend fun setCompleted() {
        dataStore.edit { preferences ->
            preferences[KEY_IS_COMPLETED] = true
        }
    }
}