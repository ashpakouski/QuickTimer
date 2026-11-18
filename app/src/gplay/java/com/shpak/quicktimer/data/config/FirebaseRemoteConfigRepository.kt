package com.shpak.quicktimer.data.config

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.shpak.quicktimer.domain.config.RemoteConfigRepository

private const val KEY_REVIEW_PROMPT_MIN_COMPLETED_TIMER_COUNT =
    "review_prompt_min_completed_timer_count"

private const val RELEASE_FETCH_INTERVAL_SECONDS = 12 * 60 * 60L

class FirebaseRemoteConfigRepository : RemoteConfigRepository {
    private val remoteConfig = FirebaseRemoteConfig.getInstance() // .apply {
//        setConfigSettingsAsync(
//            remoteConfigSettings {
//                minimumFetchIntervalInSeconds = if (BuildConfig.DEBUG) {
//                    DEBUG_FETCH_INTERVAL_SECONDS
//                } else {
//                    RELEASE_FETCH_INTERVAL_SECONDS
//                }
//            }
//        )
//        setDefaultsAsync(
//            mapOf(
//                KEY_REVIEW_PROMPT_MIN_COMPLETED_TIMER_COUNT to RemoteConfigDefaults.REVIEW_REQUEST_MIN_COMPLETED_TIMER_COUNT
//            )
//        )
//    }

    override fun fetch() {
        remoteConfig.fetchAndActivate()
    }

    override fun getReviewPromptMinCompletedTimerCount(): Int? {
        return remoteConfig.getLong(KEY_REVIEW_PROMPT_MIN_COMPLETED_TIMER_COUNT)
            .takeUnless(0L::equals)
            ?.toInt()
    }
}