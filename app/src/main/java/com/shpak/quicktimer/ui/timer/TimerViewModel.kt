package com.shpak.quicktimer.ui.timer

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shpak.quicktimer.BuildConfig
import com.shpak.quicktimer.di.Hub
import com.shpak.quicktimer.domain.analytics.AnalyticsEvent
import com.shpak.quicktimer.domain.analytics.AnalyticsLogger
import com.shpak.quicktimer.domain.config.RemoteConfigRepository
import com.shpak.quicktimer.domain.notification.NotificationPermission
import com.shpak.quicktimer.domain.usage.AppUsageRepository
import com.shpak.timer.android.AndroidTimerClock
import com.shpak.timer.core.Countdown
import com.shpak.timer.core.DismissMode
import com.shpak.timer.core.TimerEvent
import com.shpak.timer.core.TimerSettings
import com.shpak.timer.core.TimerState
import com.shpak.timer.core.TimerStore
import com.shpak.timer.core.countdown
import com.shpak.timer.core.remainingMillisAt
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TimerViewModel(
    private val timerStore: TimerStore = Hub.get<TimerStore>(),
    private val notificationPermission: NotificationPermission = Hub.get<NotificationPermission>(),
    private val analytics: AnalyticsLogger = Hub.get<AnalyticsLogger>(),
    private val remoteConfig: RemoteConfigRepository = Hub.get<RemoteConfigRepository>(),
    private val appUsageRepository: AppUsageRepository = Hub.get()
    // private val appReviewPolicy: AppReviewPolicy = Hub.get<AppReviewPolicy>()
) : ViewModel() {
    private val _setup = MutableStateFlow(TimerSetup())
    private val _isNotificationRationaleVisible = MutableStateFlow(false)

    val event = MutableSharedFlow<Event>()

    val uiState: StateFlow<TimerUiState> = combine(
        timerStore.countdown(clock = AndroidTimerClock, tickMillis = 100L),
        _setup,
        _isNotificationRationaleVisible
    ) { countdown, setup, isNotificationRationaleVisible ->
        TimerUiState(
            countdown = countdown,
            setup = setup,
            isNotificationRationaleVisible = isNotificationRationaleVisible
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TimerUiState(countdown = currentCountdown())
    )

    private fun currentCountdown(): Countdown {
        val state = timerStore.state.value
        return Countdown(state, state.remainingMillisAt(AndroidTimerClock.nowMillis()))
    }

    fun onStart() {
        if (!notificationPermission.isGranted()) {
            showNotificationRationale()
            return
        }

        timerStore.dispatch(
            TimerEvent.Start(
                durationMillis = _setup.value.durationMillis,
                settings = TimerSettings(
                    dismissMode = DismissMode.MANUAL
                )
            )
        )
    }

    fun onEvent(event: TimerEvent) {
        if (event is TimerEvent.Resume && !notificationPermission.isGranted()) {
            showNotificationRationale()
            return
        }

        val isCompletedTimerDismiss = event is TimerEvent.Dismiss &&
                timerStore.state.value is TimerState.Ringing
        timerStore.dispatch(event)

        if (isCompletedTimerDismiss) {
            requestReviewIfEligible()
        }
    }

    private fun requestReviewIfEligible() {
        val minCompletedTimerCount = remoteConfig.getReviewPromptMinCompletedTimerCount() ?: return

        viewModelScope.launch {
            if (
                !BuildConfig.IS_FOSS &&
                !appUsageRepository.hasRequestedReview() &&
                appUsageRepository.getCompletedTimerCount() >= minCompletedTimerCount
            ) {
                event.emit(Event.RequestReview)
            }
        }
    }

    fun onReviewLaunched() {
        analytics.log(AnalyticsEvent.ReviewPromptRequest)
        viewModelScope.launch {
            appUsageRepository.setReviewRequested()
        }
    }

    private fun showNotificationRationale() {
        _isNotificationRationaleVisible.value = true
        analytics.log(AnalyticsEvent.NotificationRationaleShow)
    }

    fun onNotificationRationaleConfirm() {
        _isNotificationRationaleVisible.value = false
    }

    fun onNotificationRationaleDismiss() {
        _isNotificationRationaleVisible.value = false
    }

    fun onSetupChange(transform: (TimerSetup) -> TimerSetup) {
        _setup.update(transform)
    }

    sealed interface Event {
        object RequestReview : Event
    }
}