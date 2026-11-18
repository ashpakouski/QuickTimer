package com.shpak.quicktimer.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.shpak.quicktimer.core.designsystem.theme.QuickTimerTheme
import com.shpak.quicktimer.di.Hub
import com.shpak.quicktimer.domain.config.RemoteConfigRepository
import com.shpak.quicktimer.domain.usage.AppUsageRepository
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        if (savedInstanceState == null) {
            onAppLaunch()
        }

        setContent {
            QuickTimerTheme {
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    modifier = Modifier.fillMaxSize()
                ) {
                    QuickTimerNavHost()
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