package com.shpak.quicktimer.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.shpak.quicktimer.di.Hub
import com.shpak.quicktimer.domain.analytics.AnalyticsEvent
import com.shpak.quicktimer.domain.analytics.AnalyticsLogger
import com.shpak.quicktimer.ui.onboarding.OnboardingScreen
import com.shpak.quicktimer.ui.settings.SettingsScreen
import com.shpak.quicktimer.ui.settings.SettingsViewModel
import com.shpak.quicktimer.ui.timer.TimerScreen
import com.shpak.quicktimer.ui.timer.TimerViewModel
import kotlinx.serialization.Serializable

@Serializable
private data object OnboardingRoute

@Serializable
private data object TimerRoute

@Serializable
private data object SettingsRoute

@Composable
fun QuickTimerNavHost(
    isOnboardingCompleted: Boolean,
    onOnboardingFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    val startDestination = remember {
        if (isOnboardingCompleted) {
            TimerRoute
        } else {
            OnboardingRoute
        }
    }

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable<OnboardingRoute> {
            LogScreenView("onboarding")

            val analytics = remember { Hub.get<AnalyticsLogger>() }
            val finishOnboarding = {
                onOnboardingFinish()

                navController.navigate(TimerRoute) {
                    popUpTo<OnboardingRoute> {
                        inclusive = true
                    }
                }
            }

            OnboardingScreen(
                onPageView = { pageIndex ->
                    analytics.log(AnalyticsEvent.OnboardingPageView(pageIndex))
                },
                onSkip = { pageIndex ->
                    analytics.log(AnalyticsEvent.OnboardingSkip(pageIndex))
                    finishOnboarding()
                },
                onComplete = {
                    analytics.log(AnalyticsEvent.OnboardingComplete)
                    finishOnboarding()
                }
            )
        }

        composable<TimerRoute> {
            LogScreenView("timer")
            TimerScreen(
                viewModel = viewModel<TimerViewModel>(),
                onSettingsClick = { navController.navigate(SettingsRoute) }
            )
        }

        composable<SettingsRoute> {
            LogScreenView("settings")
            SettingsScreen(
                viewModel = viewModel<SettingsViewModel>(),
                onNavigateUp = navController::navigateUp
            )
        }
    }
}

@Composable
private fun LogScreenView(screenName: String) {
    LaunchedEffect(screenName) {
        Hub.get<AnalyticsLogger>().log(AnalyticsEvent.ScreenView(screenName))
    }
}