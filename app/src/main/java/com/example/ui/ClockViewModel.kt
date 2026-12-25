package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BatteryMonitor
import com.example.data.SettingsRepository
import com.example.domain.model.BackgroundStyle
import com.example.domain.model.BatteryState
import com.example.domain.model.ClockDisplayStyle
import com.example.domain.model.ClockFont
import com.example.domain.model.ClockSettings
import com.example.domain.model.ClockTint
import com.example.domain.model.HomeSheet
import com.example.domain.model.ShiftMode
import com.example.domain.model.ShiftRange
import com.example.domain.model.WeatherType
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ClockUiState(
    val settings: ClockSettings = ClockSettings(),
    val battery: BatteryState = BatteryState(),
    val isSettingsLoaded: Boolean = false,
    val isBatteryLoaded: Boolean = false,
    val activeSheet: HomeSheet = HomeSheet.None,
    val userDismissedAutoClock: Boolean = false,
    val enteredFromAutoCharge: Boolean = false
)

class ClockViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application.applicationContext)
    private val batteryMonitor = BatteryMonitor(application.applicationContext)

    private val _activeSheet = MutableStateFlow<HomeSheet>(HomeSheet.None)
    private val _userDismissedAutoClock = MutableStateFlow(false)
    private val _enteredFromAutoCharge = MutableStateFlow(false)
    private val _isBatteryLoaded = MutableStateFlow(false)

    val settingsFlow = settingsRepository.settingsFlow
    val batteryFlow = batteryMonitor.observeBatteryState().onEach {
        _isBatteryLoaded.value = true
    }

    val uiState: StateFlow<ClockUiState> = combine(
        settingsFlow,
        batteryFlow,
        _activeSheet,
        _userDismissedAutoClock,
        _enteredFromAutoCharge
    ) { settings, battery, sheet, dismissed, fromAutoCharge ->
        ClockUiState(
            settings = settings,
            battery = battery,
            isSettingsLoaded = true,
            isBatteryLoaded = _isBatteryLoaded.value,
            activeSheet = sheet,
            userDismissedAutoClock = dismissed,
            enteredFromAutoCharge = fromAutoCharge
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = ClockUiState()
    )

    private val _lastToastMessage = MutableStateFlow<String?>(null)
    val lastToastMessage: StateFlow<String?> = _lastToastMessage.asStateFlow()

    fun consumeToastMessage() {
        _lastToastMessage.value = null
    }

    fun openSheet(sheet: HomeSheet) {
        _activeSheet.value = sheet
    }

    fun dismissSheet() {
        _activeSheet.value = HomeSheet.None
    }

    fun markAutoClockDismissed() {
        _userDismissedAutoClock.value = true
        _enteredFromAutoCharge.value = false
    }

    fun resetAutoClockDismissal() {
        _userDismissedAutoClock.value = false
    }

    fun setEnteredFromAutoCharge(fromAuto: Boolean) {
        _enteredFromAutoCharge.value = fromAuto
    }

    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch {
        settingsRepository.updateThemeMode(mode)
    }

    fun setAutoTriggerOnCharge(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.updateAutoTrigger(enabled)
        if (enabled) _userDismissedAutoClock.value = false
    }

    fun setLandscapeOnlyTrigger(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.updateLandscapeOnly(enabled)
    }

    fun setExitOnUnplug(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.updateExitOnUnplug(enabled)
    }

    fun setReturnToDesktopOnUnplug(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.updateReturnToDesktopOnUnplug(enabled)
    }

    fun setForceLandscapeInClock(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.updateForceLandscape(enabled)
    }

    fun setKeepScreenOn(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.updateKeepScreenOn(enabled)
    }

    fun setUse24Hour(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.updateUse24Hour(enabled)
    }

    fun setShowSeconds(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.updateShowSeconds(enabled)
    }

    fun setShowDate(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.updateShowDate(enabled)
    }

    fun setShowBattery(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.updateShowBattery(enabled)
    }

    fun setBreathingColon(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.updateBreathingColon(enabled)
    }

    fun setDisplayStyle(style: ClockDisplayStyle) = viewModelScope.launch {
        settingsRepository.updateDisplayStyle(style)
    }

    fun cycleDisplayStyle() = viewModelScope.launch {
        val entries = ClockDisplayStyle.entries
        val current = uiState.value.settings.displayStyle
        val next = entries[(entries.indexOf(current) + 1) % entries.size]
        settingsRepository.updateDisplayStyle(next)
    }

    fun setClockFont(font: ClockFont) = viewModelScope.launch {
        settingsRepository.updateClockFont(font)
    }

    fun setClockTint(tint: ClockTint) = viewModelScope.launch {
        settingsRepository.updateClockTint(tint)
    }

    fun setBackgroundStyle(style: BackgroundStyle) = viewModelScope.launch {
        settingsRepository.updateBackgroundStyle(style)
    }

    fun setBackgroundDimOverlay(value: Float) = viewModelScope.launch {
        settingsRepository.updateBackgroundDimOverlay(value)
    }

    fun setUseSystemBrightness(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.updateUseSystemBrightness(enabled)
    }

    fun setScreenBrightness(value: Float) = viewModelScope.launch {
        settingsRepository.updateScreenBrightness(value)
    }

    fun setSoftwareDimmer(value: Float) = viewModelScope.launch {
        settingsRepository.updateSoftwareDimmer(value)
    }

    fun setPixelShiftEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.updatePixelShift(enabled)
    }

    fun setLuminanceDriftEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.updateLuminanceDrift(enabled)
    }

    fun setShiftRange(range: ShiftRange) = viewModelScope.launch {
        settingsRepository.updateShiftRange(range)
    }

    fun setShiftMode(mode: ShiftMode) = viewModelScope.launch {
        settingsRepository.updateShiftMode(mode)
    }

    fun setWeatherStageEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.updateWeatherStageEnabled(enabled)
    }

    fun setSelectedCityId(cityId: String) = viewModelScope.launch {
        settingsRepository.updateSelectedCityId(cityId)
    }

    fun setShowTomorrowWeather(tomorrow: Boolean) = viewModelScope.launch {
        settingsRepository.updateShowTomorrowWeather(tomorrow)
    }

    fun setOverrideWeatherType(type: WeatherType?) = viewModelScope.launch {
        settingsRepository.updateOverrideWeatherType(type)
    }

    fun importCustomBackground(uri: Uri) = viewModelScope.launch {
        val ok = settingsRepository.importCustomBackground(uri)
        if (!ok) {
            _lastToastMessage.value = "图片读取失败"
        }
    }

    fun clearCustomBackground() = viewModelScope.launch {
        settingsRepository.clearCustomBackground()
    }
}
