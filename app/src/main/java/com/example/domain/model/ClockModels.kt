package com.example.domain.model

import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.ClockTintDuskRose
import com.example.ui.theme.ClockTintIceMist
import com.example.ui.theme.ClockTintPureWhite
import com.example.ui.theme.ClockTintSoftSage
import com.example.ui.theme.ClockTintWarmAmber
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianCarbon
import com.example.ui.theme.OledPureBlack
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.ThemeMode

enum class ClockDisplayStyle(val key: String, val label: String) {
    BAUHAUS("bauhaus", "建筑几何"),
    FLIP("flip", "复古翻页"),
    SEGMENT("segment", "复古数码"),
    ANALOG("analog", "极简指针")
}

enum class ClockFont(val label: String) {
    OUTFIT("现代"),
    INTER("极简"),
    MONO("等宽");

    fun fontFamily() = when (this) {
        OUTFIT -> OutfitFontFamily
        INTER -> InterFontFamily
        MONO -> JetBrainsMonoFontFamily
    }
}

enum class ClockTint(val label: String, val color: Color) {
    PURE_WHITE("纯净", ClockTintPureWhite),
    WARM_AMBER("琥珀", ClockTintWarmAmber),
    SOFT_SAGE("雾绿", ClockTintSoftSage),
    ICE_MIST("冰蓝", ClockTintIceMist),
    DUSK_ROSE("暮粉", ClockTintDuskRose)
}

enum class BackgroundStyle(
    val label: String,
    val drawableRes: Int? = null,
    val solidColor: Color? = null
) {
    OLED_BLACK("纯黑", solidColor = OledPureBlack),
    OBSIDIAN_CARBON("碳灰", solidColor = ObsidianCarbon),
    AMBER_DUSK("暮光", drawableRes = R.drawable.img_bg_amber_dusk),
    MIDNIGHT_HORIZON("夜阑", drawableRes = R.drawable.img_bg_midnight_horizon),
    OBSIDIAN_SILK("暗纹", drawableRes = R.drawable.img_bg_obsidian_silk),
    CUSTOM_PHOTO("自选")
}

enum class ShiftRange(val label: String, val maxXdp: Float, val maxYdp: Float) {
    SUBTLE("微幅", 10f, 7f),
    STANDARD("标准", 18f, 12f),
    WIDE("广域", 28f, 18f)
}

enum class ShiftMode(val label: String, val intervalMs: Long) {
    CONTINUOUS("平滑", 0L),
    INTERVAL_30S("30秒", 30_000L),
    INTERVAL_60S("60秒", 60_000L)
}

enum class ChargingSource {
    NONE, AC, USB, WIRELESS, DOCK
}

data class BatteryState(
    val isCharging: Boolean = false,
    val isFull: Boolean = false,
    val percent: Int = 100,
    val source: ChargingSource = ChargingSource.NONE
)

data class ClockSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val autoTriggerOnCharge: Boolean = true,
    val landscapeOnlyTrigger: Boolean = false,
    val exitOnUnplug: Boolean = true,
    val returnToDesktopOnUnplug: Boolean = true,
    val forceLandscapeInClock: Boolean = true,
    val keepScreenOn: Boolean = true,
    val use24Hour: Boolean = true,
    val showSeconds: Boolean = false,
    val showDate: Boolean = false,
    val showBattery: Boolean = true,
    val breathingColon: Boolean = true,
    val displayStyle: ClockDisplayStyle = ClockDisplayStyle.BAUHAUS,
    val clockFont: ClockFont = ClockFont.OUTFIT,
    val clockTint: ClockTint = ClockTint.WARM_AMBER,
    val backgroundStyle: BackgroundStyle = BackgroundStyle.OLED_BLACK,
    val customBackgroundPath: String? = null,
    val customBackgroundVersion: Long = 0L,
    val backgroundDimOverlay: Float = 0.25f,
    val useSystemBrightness: Boolean = false,
    val screenBrightness: Float = 0.18f,
    val softwareDimmer: Float = 0.15f,
    val pixelShiftEnabled: Boolean = true,
    val luminanceDriftEnabled: Boolean = true,
    val shiftRange: ShiftRange = ShiftRange.STANDARD,
    val shiftMode: ShiftMode = ShiftMode.CONTINUOUS,
    val weatherStageEnabled: Boolean = true,
    val selectedCityId: String = "beijing",
    val showTomorrowWeather: Boolean = false,
    val overrideWeatherType: WeatherType? = null
)

sealed interface HomeSheet {
    data object None : HomeSheet
    data object Brightness : HomeSheet
    data object Background : HomeSheet
    data object BurnIn : HomeSheet
}
