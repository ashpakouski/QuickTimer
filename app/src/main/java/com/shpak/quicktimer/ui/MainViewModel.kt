package com.shpak.quicktimer.ui

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shpak.quicktimer.di.Hub
import com.shpak.quicktimer.domain.analytics.AnalyticsEvent
import com.shpak.quicktimer.domain.analytics.AnalyticsLogger
import com.shpak.quicktimer.domain.appearance.AppearanceSettingsRepository
import com.shpak.quicktimer.domain.onboarding.OnboardingRepository
import com.shpak.quicktimer.domain.usage.AppUsageRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    private val onboardingRepository: OnboardingRepository = Hub.get<OnboardingRepository>(),
    private val appUsage: AppUsageRepository = Hub.get<AppUsageRepository>(),
    private val analytics: AnalyticsLogger = Hub.get<AnalyticsLogger>(),
    private val elapsedRealtime: () -> Long = SystemClock::elapsedRealtime,
    appearanceSettings: AppearanceSettingsRepository = Hub.get<AppearanceSettingsRepository>()
) : ViewModel() {
    private val _isOnboardingCompleted = MutableStateFlow<Boolean?>(null)
    val isOnboardingCompleted: StateFlow<Boolean?> = _isOnboardingCompleted.asStateFlow()

    val isDynamicColorEnabled: StateFlow<Boolean?> = appearanceSettings.isDynamicColorEnabled.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = null
    )

    /** `true` once every value the first frame depends on is loaded. The splash screen stays until then. */
    val isReady: StateFlow<Boolean> = combine(
        isOnboardingCompleted,
        isDynamicColorEnabled
    ) { isCompleted, isDynamicColor ->
        isCompleted != null && isDynamicColor != null
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = false
    )

    init {
        viewModelScope.launch {
            _isOnboardingCompleted.value = onboardingRepository.isCompleted() || appUsage.isOldUser()
        }

        logSplash()
    }

    private fun logSplash() {
        val splashStartMillis = elapsedRealtime()
        analytics.log(AnalyticsEvent.SplashShow)

        viewModelScope.launch {
            isReady.first { isLoaded -> isLoaded }
            val isCompleted = isOnboardingCompleted.filterNotNull().first()

            analytics.log(
                AnalyticsEvent.SplashDismiss(
                    destination = if (isCompleted) "timer" else "onboarding",
                    durationMillis = elapsedRealtime() - splashStartMillis
                )
            )
        }
    }

    fun onOnboardingFinish() {
        viewModelScope.launch {
            onboardingRepository.setCompleted()
        }
    }
}