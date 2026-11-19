package com.shpak.quicktimer.ui.settings

import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shpak.quicktimer.di.Hub
import com.shpak.quicktimer.domain.alarm.AlarmSettingsRepository
import com.shpak.quicktimer.domain.alarm.AlarmSound
import com.shpak.quicktimer.domain.alarm.SoundPreviewPlayer
import com.shpak.quicktimer.domain.analytics.AnalyticsEvent
import com.shpak.quicktimer.domain.analytics.AnalyticsLogger
import com.shpak.quicktimer.domain.appearance.AppearanceSettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val alarmSettings: AlarmSettingsRepository = Hub.get<AlarmSettingsRepository>(),
    private val appearanceSettings: AppearanceSettingsRepository = Hub.get<AppearanceSettingsRepository>(),
    private val previewPlayer: SoundPreviewPlayer = Hub.get<SoundPreviewPlayer>(),
    private val analytics: AnalyticsLogger = Hub.get<AnalyticsLogger>()
) : ViewModel() {
    private val _previewingSound = MutableStateFlow<AlarmSound?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        alarmSettings.settings,
        appearanceSettings.isDynamicColorEnabled,
        _previewingSound
    ) { settings, isDynamicColorEnabled, previewingSound ->
        SettingsUiState(
            selectedSound = settings.sound,
            previewingSound = previewingSound,
            isDynamicColorAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
            isDynamicColorEnabled = isDynamicColorEnabled
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState()
    )

    fun onSoundSelect(sound: AlarmSound) {
        analytics.log(AnalyticsEvent.AlarmSoundSelect(sound))

        viewModelScope.launch {
            alarmSettings.setSound(sound)
        }
    }

    fun onDynamicColorToggle(isEnabled: Boolean) {
        analytics.log(AnalyticsEvent.DynamicColorToggle(isEnabled))

        viewModelScope.launch {
            appearanceSettings.setDynamicColorEnabled(isEnabled)
        }
    }

    fun onPreviewToggle(sound: AlarmSound) {
        val isSameSound = _previewingSound.value == sound
        stopPreview()

        if (isSameSound) {
            return
        }

        _previewingSound.value = sound
        analytics.log(AnalyticsEvent.AlarmSoundPreview(sound))

        previewPlayer.play(sound) {
            _previewingSound.value = null
        }
    }

    fun stopPreview() {
        previewPlayer.stop()
        _previewingSound.value = null
    }

    override fun onCleared() {
        stopPreview()
    }
}