package com.shpak.quicktimer.domain.appearance

import kotlinx.coroutines.flow.Flow

interface AppearanceSettingsRepository {
    val isDynamicColorEnabled: Flow<Boolean>
    suspend fun setDynamicColorEnabled(isEnabled: Boolean)
}