package com.shpak.quicktimer.data.usage

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.shpak.quicktimer.domain.usage.AppUsageRepository
import kotlinx.coroutines.flow.first

private const val FIRST_TRACKED_VERSION_CODE = 17L

private val Context.appUsageDataStore: DataStore<Preferences> by preferencesDataStore("usage_preferences")
private val KEY_APP_LAUNCH_COUNT = intPreferencesKey("app_launch_count")
private val KEY_COMPLETED_TIMER_COUNT = intPreferencesKey("completed_timer_count")
private val KEY_FIRST_VERSION_CODE = longPreferencesKey("first_version_code")
private val KEY_HAS_REQUESTED_REVIEW = booleanPreferencesKey("has_requested_review")

class DefaultAppUsageRepository(context: Context) : AppUsageRepository {
    private val dataStore = context.applicationContext.appUsageDataStore
    private val packageManager = context.packageManager
    private val packageName = context.packageName

    override suspend fun getAppLaunchCount(): Int {
        return dataStore.data.first()[KEY_APP_LAUNCH_COUNT] ?: 0
    }

    override suspend fun incrementAppLaunchCount() {
        dataStore.edit { preferences ->
            preferences[KEY_APP_LAUNCH_COUNT] = (preferences[KEY_APP_LAUNCH_COUNT] ?: 0) + 1
        }
    }

    override suspend fun getCompletedTimerCount(): Int {
        return dataStore.data.first()[KEY_COMPLETED_TIMER_COUNT] ?: 0
    }

    override suspend fun incrementCompletedTimerCount() {
        dataStore.edit { preferences ->
            preferences[KEY_COMPLETED_TIMER_COUNT] = (preferences[KEY_COMPLETED_TIMER_COUNT] ?: 0) + 1
        }
    }

    override suspend fun isOldUser(): Boolean {
        return getFirstInstallVersionCode() < FIRST_TRACKED_VERSION_CODE
    }

    override suspend fun declareFirstInstallVersionCodeIfNull() {
        getFirstInstallVersionCode()
    }

    override suspend fun getFirstInstallVersionCode(): Long {
        return dataStore.edit { preferences ->
            if (preferences[KEY_FIRST_VERSION_CODE] == null) {
                preferences[KEY_FIRST_VERSION_CODE] = resolveFirstVersionCode()
            }
        }[KEY_FIRST_VERSION_CODE] ?: 0L
    }

    override suspend fun hasRequestedReview(): Boolean {
        return dataStore.data.first()[KEY_HAS_REQUESTED_REVIEW] ?: false
    }

    override suspend fun setReviewRequested() {
        dataStore.edit { preferences ->
            preferences[KEY_HAS_REQUESTED_REVIEW] = true
        }
    }

    private fun resolveFirstVersionCode(): Long {
        val packageInfo = try {
            packageManager.getPackageInfo(packageName, 0)
        } catch (_: PackageManager.NameNotFoundException) {
            return 0L
        }
        val isUpdatedInstall = packageInfo.firstInstallTime != packageInfo.lastUpdateTime
        return if (isUpdatedInstall) {
            FIRST_TRACKED_VERSION_CODE - 1
        } else {
            packageInfo.versionCodeCompat()
        }
    }

    private fun PackageInfo.versionCodeCompat(): Long {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            longVersionCode
        } else {
            @Suppress("DEPRECATION")
            versionCode.toLong()
        }
    }
}