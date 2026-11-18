package com.shpak.quicktimer.data.review

import android.app.Activity
import android.content.Context
import com.google.android.play.core.review.ReviewManagerFactory
import com.google.android.play.core.ktx.launchReview
import com.google.android.play.core.ktx.requestReview
import com.shpak.quicktimer.domain.analytics.AnalyticsLogger
import com.shpak.quicktimer.domain.review.AppReviewLauncher
import kotlin.coroutines.cancellation.CancellationException

class PlayAppReviewLauncher(
    context: Context,
    private val analytics: AnalyticsLogger
) : AppReviewLauncher {
    private val reviewManager = ReviewManagerFactory.create(context.applicationContext)

    override suspend fun launch(activity: Activity): Boolean {
        return try {
            val reviewInfo = reviewManager.requestReview()
            reviewManager.launchReview(activity, reviewInfo)
            true
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            analytics.logException(exception)
            false
        }
    }
}