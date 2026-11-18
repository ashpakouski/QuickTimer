package com.shpak.quicktimer.domain.usage

interface AppUsageRepository {
    suspend fun getAppLaunchCount(): Int
    suspend fun incrementAppLaunchCount()
    suspend fun getCompletedTimerCount(): Int
    suspend fun incrementCompletedTimerCount()
    suspend fun isOldUser(): Boolean
    suspend fun declareFirstInstallVersionCodeIfNull()
    suspend fun getFirstInstallVersionCode(): Long
    suspend fun hasRequestedReview(): Boolean
    suspend fun setReviewRequested()
}