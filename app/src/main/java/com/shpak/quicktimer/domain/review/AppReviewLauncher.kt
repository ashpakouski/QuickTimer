package com.shpak.quicktimer.domain.review

import android.app.Activity

interface AppReviewLauncher {
    suspend fun launch(activity: Activity): Boolean
}