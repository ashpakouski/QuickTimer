package com.shpak.quicktimer.domain.config

interface RemoteConfigRepository {
    fun fetch()
    fun getReviewPromptMinCompletedTimerCount(): Int?
}

object RemoteConfigDefaults {
    const val REVIEW_REQUEST_MIN_COMPLETED_TIMER_COUNT = Integer.MAX_VALUE
}