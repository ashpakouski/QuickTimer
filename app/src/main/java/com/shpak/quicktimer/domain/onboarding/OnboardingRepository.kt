package com.shpak.quicktimer.domain.onboarding

interface OnboardingRepository {
    suspend fun isCompleted(): Boolean
    suspend fun setCompleted()
}