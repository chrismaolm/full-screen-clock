package com.example.data

import android.content.Context
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.BackgroundStyle
import com.example.domain.model.ClockDisplayStyle
import com.example.domain.model.ClockFont
import com.example.domain.model.ClockSettings
import com.example.domain.model.ClockTint
import com.example.domain.model.ShiftMode
import com.example.domain.model.ShiftRange
import com.example.domain.model.WeatherType
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

private val Context.clockDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "quiet_clock_prefs"
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val AUTO_TRIGGER = booleanPreferencesKey("auto_trigger_on_charge")
        val LANDSCAPE_ONLY = booleanPreferencesKey("landscape_only_trigger")
        val EXIT_ON_UNPLUG = booleanPreferencesKey("exit_on_unplug")
        val RETURN_TO_DESKTOP = booleanPreferencesKey("return_to_desktop_on_unplug")
        val FORCE_LANDSCAPE = booleanPreferencesKey("force_landscape_in_clock")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val USE_24H = booleanPreferencesKey("use_24h")
        val SHOW_SECONDS = booleanPreferencesKey("show_seconds")
        val SHOW_DATE = booleanPreferencesKey("show_date")
        val SHOW_BATTERY = booleanPreferencesKey("show_battery")
        val BREATHING_COLON = booleanPreferencesKey("breathing_colon")
        val DISPLAY_STYLE = stringPreferencesKey("display_style")
        val CLOCK_FONT = stringPreferencesKey("clock_font")
        val CLOCK_TINT = stringPreferencesKey("clock_tint")
        val BG_STYLE = stringPreferencesKey("bg_style")
        val CUSTOM_BG_PATH = stringPreferencesKey("custom_bg_path")
        val CUSTOM_BG_VERSION = longPreferencesKey("custom_bg_version")
        val BG_DIM_OVERLAY = floatPreferencesKey("bg_dim_overlay")
        val USE_SYS_BRIGHTNESS = booleanPreferencesKey("use_sys_brightness")
        val SCREEN_BRIGHTNESS = floatPreferencesKey("screen_brightness")
        val SOFTWARE_DIMMER = floatPreferencesKey("software_dimmer")
        val PIXEL_SHIFT = booleanPreferencesKey("pixel_shift_enabled")
        val LUMINANCE_DRIFT = booleanPreferencesKey("luminance_drift_enabled")
        val SHIFT_RANGE = stringPreferencesKey("shift_range")
        val SHIFT_MODE = stringPreferencesKey("shift_mode")
        val WEATHER_STAGE_ENABLED = booleanPreferencesKey("weather_stage_enabled")
        val SELECTED_CITY_ID = stringPreferencesKey("selected_city_id")
        val SHOW_TOMORROW_WEATHER = booleanPreferencesKey("show_tomorrow_weather")
        val OVERRIDE_WEATHER_TYPE = stringPreferencesKey("override_weather_type")
    }

    val settingsFlow: Flow<ClockSettings> = context.clockDataStore.data.map { prefs ->
        ClockSettings(
            themeMode = prefs[Keys.THEME_MODE].toEnumOrDefault(ThemeMode.DARK),
            autoTriggerOnCharge = prefs[Keys.AUTO_TRIGGER] ?: true,
            landscapeOnlyTrigger = prefs[Keys.LANDSCAPE_ONLY] ?: false,
            exitOnUnplug = prefs[Keys.EXIT_ON_UNPLUG] ?: true,
            returnToDesktopOnUnplug = prefs[Keys.RETURN_TO_DESKTOP] ?: true,
            forceLandscapeInClock = prefs[Keys.FORCE_LANDSCAPE] ?: true,
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: true,
            use24Hour = prefs[Keys.USE_24H] ?: true,
            showSeconds = prefs[Keys.SHOW_SECONDS] ?: false,
            showDate = prefs[Keys.SHOW_DATE] ?: false,
            showBattery = prefs[Keys.SHOW_BATTERY] ?: true,
            breathingColon = prefs[Keys.BREATHING_COLON] ?: true,
            displayStyle = when (val raw = prefs[Keys.DISPLAY_STYLE]) {
                "MINIMAL", "BAUHAUS", "STACKED" -> ClockDisplayStyle.BAUHAUS
                "RETRO_FLIP", "FLIP" -> ClockDisplayStyle.FLIP
                "RETRO_SEGMENT", "SEGMENT" -> ClockDisplayStyle.SEGMENT
                "ANALOG" -> ClockDisplayStyle.ANALOG
                else -> raw.toEnumOrDefault(ClockDisplayStyle.BAUHAUS)
            },
            clockFont = prefs[Keys.CLOCK_FONT].toEnumOrDefault(ClockFont.OUTFIT),
            clockTint = prefs[Keys.CLOCK_TINT].toEnumOrDefault(ClockTint.WARM_AMBER),
            backgroundStyle = prefs[Keys.BG_STYLE].toEnumOrDefault(BackgroundStyle.OLED_BLACK),
            customBackgroundPath = prefs[Keys.CUSTOM_BG_PATH],
            customBackgroundVersion = prefs[Keys.CUSTOM_BG_VERSION] ?: 0L,
            backgroundDimOverlay = (prefs[Keys.BG_DIM_OVERLAY] ?: 0.25f).coerceIn(0f, 0.85f),
            useSystemBrightness = prefs[Keys.USE_SYS_BRIGHTNESS] ?: false,
            screenBrightness = (prefs[Keys.SCREEN_BRIGHTNESS] ?: 0.18f).coerceIn(0.01f, 1.0f),
            softwareDimmer = (prefs[Keys.SOFTWARE_DIMMER] ?: 0.15f).coerceIn(0f, 0.75f),
            pixelShiftEnabled = prefs[Keys.PIXEL_SHIFT] ?: true,
            luminanceDriftEnabled = prefs[Keys.LUMINANCE_DRIFT] ?: true,
            shiftRange = prefs[Keys.SHIFT_RANGE].toEnumOrDefault(ShiftRange.STANDARD),
            shiftMode = prefs[Keys.SHIFT_MODE].toEnumOrDefault(ShiftMode.CONTINUOUS),
            weatherStageEnabled = prefs[Keys.WEATHER_STAGE_ENABLED] ?: true,
            selectedCityId = prefs[Keys.SELECTED_CITY_ID] ?: "beijing",
            showTomorrowWeather = prefs[Keys.SHOW_TOMORROW_WEATHER] ?: false,
            overrideWeatherType = prefs[Keys.OVERRIDE_WEATHER_TYPE]?.let { name ->
                try { WeatherType.valueOf(name) } catch (_: IllegalArgumentException) { null }
            }
        )
    }

    suspend fun updateThemeMode(mode: ThemeMode) {
        context.clockDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun updateAutoTrigger(enabled: Boolean) {
        context.clockDataStore.edit { it[Keys.AUTO_TRIGGER] = enabled }
    }

    suspend fun updateLandscapeOnly(enabled: Boolean) {
        context.clockDataStore.edit { it[Keys.LANDSCAPE_ONLY] = enabled }
    }

    suspend fun updateExitOnUnplug(enabled: Boolean) {
        context.clockDataStore.edit { it[Keys.EXIT_ON_UNPLUG] = enabled }
    }

    suspend fun updateReturnToDesktopOnUnplug(enabled: Boolean) {
        context.clockDataStore.edit { it[Keys.RETURN_TO_DESKTOP] = enabled }
    }

    suspend fun updateForceLandscape(enabled: Boolean) {
        context.clockDataStore.edit { it[Keys.FORCE_LANDSCAPE] = enabled }
    }

    suspend fun updateKeepScreenOn(enabled: Boolean) {
        context.clockDataStore.edit { it[Keys.KEEP_SCREEN_ON] = enabled }
    }

    suspend fun updateUse24Hour(enabled: Boolean) {
        context.clockDataStore.edit { it[Keys.USE_24H] = enabled }
    }

    suspend fun updateShowSeconds(enabled: Boolean) {
        context.clockDataStore.edit { it[Keys.SHOW_SECONDS] = enabled }
    }

    suspend fun updateShowDate(enabled: Boolean) {
        context.clockDataStore.edit { it[Keys.SHOW_DATE] = enabled }
    }

    suspend fun updateShowBattery(enabled: Boolean) {
        context.clockDataStore.edit { it[Keys.SHOW_BATTERY] = enabled }
    }

    suspend fun updateBreathingColon(enabled: Boolean) {
        context.clockDataStore.edit { it[Keys.BREATHING_COLON] = enabled }
    }

    suspend fun updateDisplayStyle(style: ClockDisplayStyle) {
        context.clockDataStore.edit { it[Keys.DISPLAY_STYLE] = style.name }
    }

    suspend fun updateClockFont(font: ClockFont) {
        context.clockDataStore.edit { it[Keys.CLOCK_FONT] = font.name }
    }

    suspend fun updateClockTint(tint: ClockTint) {
        context.clockDataStore.edit { it[Keys.CLOCK_TINT] = tint.name }
    }

    suspend fun updateBackgroundStyle(style: BackgroundStyle) {
        context.clockDataStore.edit { it[Keys.BG_STYLE] = style.name }
    }

    suspend fun updateBackgroundDimOverlay(value: Float) {
        context.clockDataStore.edit { it[Keys.BG_DIM_OVERLAY] = value.coerceIn(0f, 0.85f) }
    }

    suspend fun updateUseSystemBrightness(enabled: Boolean) {
        context.clockDataStore.edit { it[Keys.USE_SYS_BRIGHTNESS] = enabled }
    }

    suspend fun updateScreenBrightness(value: Float) {
        context.clockDataStore.edit {
            it[Keys.USE_SYS_BRIGHTNESS] = false
            it[Keys.SCREEN_BRIGHTNESS] = value.coerceIn(0.01f, 1.0f)
        }
    }

    suspend fun updateSoftwareDimmer(value: Float) {
        context.clockDataStore.edit { it[Keys.SOFTWARE_DIMMER] = value.coerceIn(0f, 0.75f) }
    }

    suspend fun updatePixelShift(enabled: Boolean) {
        context.clockDataStore.edit { it[Keys.PIXEL_SHIFT] = enabled }
    }

    suspend fun updateLuminanceDrift(enabled: Boolean) {
        context.clockDataStore.edit { it[Keys.LUMINANCE_DRIFT] = enabled }
    }

    suspend fun updateShiftRange(range: ShiftRange) {
        context.clockDataStore.edit { it[Keys.SHIFT_RANGE] = range.name }
    }

    suspend fun updateShiftMode(mode: ShiftMode) {
        context.clockDataStore.edit { it[Keys.SHIFT_MODE] = mode.name }
    }

    suspend fun updateWeatherStageEnabled(enabled: Boolean) {
        context.clockDataStore.edit { it[Keys.WEATHER_STAGE_ENABLED] = enabled }
    }

    suspend fun updateSelectedCityId(cityId: String) {
        context.clockDataStore.edit {
            it[Keys.SELECTED_CITY_ID] = cityId
            it.remove(Keys.OVERRIDE_WEATHER_TYPE)
        }
    }

    suspend fun updateShowTomorrowWeather(tomorrow: Boolean) {
        context.clockDataStore.edit {
            it[Keys.SHOW_TOMORROW_WEATHER] = tomorrow
            it.remove(Keys.OVERRIDE_WEATHER_TYPE)
        }
    }

    suspend fun updateOverrideWeatherType(type: WeatherType?) {
        context.clockDataStore.edit {
            if (type == null) {
                it.remove(Keys.OVERRIDE_WEATHER_TYPE)
            } else {
                it[Keys.OVERRIDE_WEATHER_TYPE] = type.name
            }
        }
    }

    /**
     * Copies a zero-permission Photo Picker URI into internal app storage
     * so the custom clock background persists reliably across reboots.
     */
    suspend fun importCustomBackground(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val destFile = File(context.filesDir, "custom_clock_bg.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext false

            val now = System.currentTimeMillis()
            context.clockDataStore.edit { prefs ->
                prefs[Keys.CUSTOM_BG_PATH] = destFile.absolutePath
                prefs[Keys.CUSTOM_BG_VERSION] = now
                prefs[Keys.BG_STYLE] = BackgroundStyle.CUSTOM_PHOTO.name
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun clearCustomBackground() = withContext(Dispatchers.IO) {
        val destFile = File(context.filesDir, "custom_clock_bg.jpg")
        if (destFile.exists()) {
            destFile.delete()
        }
        context.clockDataStore.edit { prefs ->
            prefs.remove(Keys.CUSTOM_BG_PATH)
            prefs[Keys.CUSTOM_BG_VERSION] = 0L
            if (prefs[Keys.BG_STYLE] == BackgroundStyle.CUSTOM_PHOTO.name) {
                prefs[Keys.BG_STYLE] = BackgroundStyle.OLED_BLACK.name
            }
        }
    }
}

private inline fun <reified T : Enum<T>> String?.toEnumOrDefault(default: T): T {
    if (this == null) return default
    return try {
        enumValueOf<T>(this)
    } catch (_: IllegalArgumentException) {
        default
    }
}
