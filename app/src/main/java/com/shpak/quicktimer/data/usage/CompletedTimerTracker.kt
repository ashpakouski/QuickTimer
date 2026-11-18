package com.shpak.quicktimer.data.usage

import com.shpak.quicktimer.domain.usage.AppUsageRepository
import com.shpak.timer.core.TimerState
import com.shpak.timer.core.TimerStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

fun TimerStore.trackCompletedTimers(scope: CoroutineScope, appUsageRepository: AppUsageRepository): Job =
    scope.launch {
        var previous = state.value
        state.collect { current ->
            if (current is TimerState.Ringing && previous !is TimerState.Ringing) {
                appUsageRepository.incrementCompletedTimerCount()
            }
            previous = current
        }
    }