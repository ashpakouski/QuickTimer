package com.shpak.quicktimer.data.review

import android.app.Activity
import android.content.Context
import com.google.android.play.core.review.ReviewManagerFactory
import com.shpak.quicktimer.domain.analytics.AnalyticsLogger
import com.shpak.quicktimer.domain.review.AppReviewLauncher
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.tasks.await

class PlayAppReviewLauncher(
    context: Context,
    private val analytics: AnalyticsLogger
) : AppReviewLauncher {
    private val reviewManager = ReviewManagerFactory.create(context.applicationContext)

    override suspend fun launch(activity: Activity): Boolean {
        return try {
            val reviewInfo = reviewManager.requestReviewFlow().await()
            reviewManager.launchReviewFlow(activity, reviewInfo).await()
            true
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            analytics.logException(exception)
            false
        }
    }
}