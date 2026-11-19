package com.shpak.quicktimer.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.shpak.quicktimer.core.designsystem.theme.QuickTimerTheme
import com.shpak.quicktimer.di.Hub
import com.shpak.quicktimer.domain.config.RemoteConfigRepository
import com.shpak.quicktimer.domain.usage.AppUsageRepository
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        splashScreen.setKeepOnScreenCondition {
            !viewModel.isReady.value
        }

        enableEdgeToEdge()

        if (savedInstanceState == null) {
            onAppLaunch()
        }

        setContent {
            val isOnboardingCompleted by viewModel.isOnboardingCompleted.collectAsStateWithLifecycle()
            val isDynamicColorEnabled by viewModel.isDynamicColorEnabled.collectAsStateWithLifecycle()

            QuickTimerTheme(
                dynamicColor = isDynamicColorEnabled == true
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    modifier = Modifier.fillMaxSize()
                ) {
                    isOnboardingCompleted?.let { isCompleted ->
                        QuickTimerNavHost(
                            isOnboardingCompleted = isCompleted,
                            onOnboardingFinish = viewModel::onOnboardingFinish
                        )
                    }
                }
            }
        }
    }

    private fun onAppLaunch() {
        Hub.get<RemoteConfigRepository>().fetch()
        lifecycleScope.launch {
            Hub.get<AppUsageRepository>().incrementAppLaunchCount()
        }
    }
}