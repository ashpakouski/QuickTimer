package com.shpak.quicktimer.ui.onboarding

import androidx.annotation.StringRes
import com.shpak.quicktimer.R

internal enum class OnboardingPage(
    @param:StringRes val titleId: Int,
    @param:StringRes val messageId: Int,
    val isPremium: Boolean = false
) {
    TILE(R.string.onboarding_tile_title, R.string.onboarding_tile_message),
    NOTIFICATION(R.string.onboarding_notification_title, R.string.onboarding_notification_message),
    // FLOATING_WINDOW(R.string.onboarding_floating_title, R.string.onboarding_floating_message, isPremium = true),
    // SOUNDS(R.string.onboarding_sounds_title, R.string.onboarding_sounds_message, isPremium = true)
}