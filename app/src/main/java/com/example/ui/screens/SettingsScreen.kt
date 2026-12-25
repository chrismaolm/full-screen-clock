package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MoreTime
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PowerOff
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ScreenLockLandscape
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.ClockSettings
import com.example.domain.model.ClockTint
import com.example.domain.model.ShiftMode
import com.example.domain.model.ShiftRange
import com.example.ui.components.FeedbackIconButton
import com.example.ui.components.FeedbackStyle
import com.example.ui.components.ThemeSegmentedPill
import com.example.ui.components.bouncyClickable
import com.example.ui.theme.AppShapes
import com.example.ui.theme.ThemeMode

@Composable
fun SettingsScreen(
    settings: ClockSettings,
    onBack: () -> Unit,
    onThemeModeSelected: (ThemeMode) -> Unit,
    onClockTintSelected: (ClockTint) -> Unit,
    onAutoTriggerChange: (Boolean) -> Unit,
    onLandscapeOnlyChange: (Boolean) -> Unit,
    onExitOnUnplugChange: (Boolean) -> Unit,
    onReturnToDesktopOnUnplugChange: (Boolean) -> Unit,
    onForceLandscapeChange: (Boolean) -> Unit,
    onKeepScreenOnChange: (Boolean) -> Unit,
    onPixelShiftChange: (Boolean) -> Unit,
    onLuminanceDriftChange: (Boolean) -> Unit,
    onShiftRangeChange: (ShiftRange) -> Unit,
    onShiftModeChange: (ShiftMode) -> Unit,
    onUse24HourChange: (Boolean) -> Unit,
    onShowBatteryChange: (Boolean) -> Unit,
    onBreathingColonChange: (Boolean) -> Unit,
    onWeatherStageChange: (Boolean) -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Minimal top header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FeedbackIconButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.action_back),
                onClick = onBack,
                modifier = Modifier.testTag("settings_back_button")
            )
            Text(
                text = stringResource(R.string.action_settings),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Appearance mode card
            SettingsGroupCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = stringResource(R.string.label_theme_mode),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                    ThemeSegmentedPill(
                        currentMode = settings.themeMode,
                        onModeSelected = onThemeModeSelected
                    )
                }
            }

            // Sleep-friendly clock numeral tint selector
            SettingsGroupCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WbTwilight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.label_clock_tint),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ClockTint.entries.forEach { tint ->
                            val selected = settings.clockTint == tint
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .testTag("tint_option_${tint.name.lowercase()}")
                                    .bouncyClickable(
                                        shape = AppShapes.CardInner,
                                        style = FeedbackStyle.ICON,
                                        onClick = { onClockTintSelected(tint) }
                                    )
                                    .padding(horizontal = 6.dp, vertical = 6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(AppShapes.Pill)
                                        .background(tint.color)
                                        .border(
                                            width = if (selected) 2.dp else 0.75.dp,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                            },
                                            shape = AppShapes.Pill
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = Color(0xFF1A1C20),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = tint.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Auto Trigger & Orientation toggles (moved from HomeScreen)
            SettingsGroupCard {
                SettingsSwitchRow(
                    icon = Icons.Rounded.Bolt,
                    title = stringResource(R.string.label_auto_charge),
                    checked = settings.autoTriggerOnCharge,
                    testTag = "setting_auto_charge",
                    onCheckedChange = onAutoTriggerChange
                )
                SettingsDivider()
                SettingsSwitchRow(
                    icon = Icons.Rounded.ScreenRotation,
                    title = stringResource(R.string.label_landscape_only),
                    checked = settings.landscapeOnlyTrigger,
                    testTag = "setting_landscape_only",
                    onCheckedChange = onLandscapeOnlyChange
                )
                SettingsDivider()
                SettingsSwitchRow(
                    icon = Icons.Rounded.PowerOff,
                    title = stringResource(R.string.label_exit_on_unplug),
                    checked = settings.exitOnUnplug,
                    testTag = "setting_exit_on_unplug",
                    onCheckedChange = onExitOnUnplugChange
                )
                SettingsDivider()
                SettingsSwitchRow(
                    icon = Icons.Rounded.Home,
                    title = stringResource(R.string.label_return_desktop),
                    checked = settings.returnToDesktopOnUnplug,
                    testTag = "setting_return_desktop",
                    onCheckedChange = onReturnToDesktopOnUnplugChange
                )
                SettingsDivider()
                SettingsSwitchRow(
                    icon = Icons.Rounded.ScreenLockLandscape,
                    title = stringResource(R.string.label_force_landscape),
                    checked = settings.forceLandscapeInClock,
                    testTag = "setting_force_landscape",
                    onCheckedChange = onForceLandscapeChange
                )
                SettingsDivider()
                SettingsSwitchRow(
                    icon = Icons.Rounded.Smartphone,
                    title = stringResource(R.string.label_keep_awake),
                    checked = settings.keepScreenOn,
                    testTag = "setting_keep_awake",
                    onCheckedChange = onKeepScreenOnChange
                )
            }

            // OLED Burn-In Protection section (moved from HomeScreen)
            SettingsGroupCard {
                SettingsSwitchRow(
                    icon = Icons.Rounded.Shield,
                    title = stringResource(R.string.label_pixel_shift),
                    checked = settings.pixelShiftEnabled,
                    testTag = "setting_pixel_shift",
                    onCheckedChange = onPixelShiftChange
                )
                SettingsDivider()
                SettingsSwitchRow(
                    icon = Icons.Rounded.BrightnessAuto,
                    title = stringResource(R.string.label_luminance_drift),
                    checked = settings.luminanceDriftEnabled,
                    testTag = "setting_luminance_drift",
                    onCheckedChange = onLuminanceDriftChange
                )
                SettingsDivider()
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Text(
                        text = stringResource(R.string.label_shift_range),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ShiftRange.entries.forEach { range ->
                            val selected = settings.shiftRange == range
                            SettingsOptionChip(
                                label = range.label,
                                selected = selected,
                                testTag = "setting_range_${range.name.lowercase()}",
                                modifier = Modifier.weight(1f),
                                onClick = { onShiftRangeChange(range) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.label_shift_mode),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ShiftMode.entries.forEach { mode ->
                            val selected = settings.shiftMode == mode
                            SettingsOptionChip(
                                label = mode.label,
                                selected = selected,
                                testTag = "setting_mode_${mode.name.lowercase()}",
                                modifier = Modifier.weight(1f),
                                onClick = { onShiftModeChange(mode) }
                            )
                        }
                    }
                }
            }

            // Display elements
            SettingsGroupCard {
                SettingsSwitchRow(
                    icon = Icons.Rounded.Schedule,
                    title = stringResource(R.string.label_24h),
                    checked = settings.use24Hour,
                    testTag = "setting_24h",
                    onCheckedChange = onUse24HourChange
                )
                SettingsDivider()
                SettingsSwitchRow(
                    icon = Icons.Rounded.BatteryChargingFull,
                    title = stringResource(R.string.label_battery),
                    checked = settings.showBattery,
                    testTag = "setting_battery",
                    onCheckedChange = onShowBatteryChange
                )
                SettingsDivider()
                SettingsSwitchRow(
                    icon = Icons.Rounded.MoreTime,
                    title = stringResource(R.string.label_breathing_colon),
                    checked = settings.breathingColon,
                    testTag = "setting_breathing_colon",
                    onCheckedChange = onBreathingColonChange
                )
                SettingsDivider()
                SettingsSwitchRow(
                    icon = Icons.Rounded.WbTwilight,
                    title = stringResource(R.string.label_weather_stage),
                    checked = settings.weatherStageEnabled,
                    testTag = "setting_weather_stage",
                    onCheckedChange = onWeatherStageChange
                )
            }

            // Official Android System Screen Saver (DreamService)
            SettingsGroupCard {
                val unavailableMsg = stringResource(R.string.hint_dream_unavailable)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("setting_open_dream")
                        .bouncyClickable(
                            shape = AppShapes.Card,
                            style = FeedbackStyle.CARD,
                            onClick = {
                                try {
                                    context.startActivity(Intent(Settings.ACTION_DREAM_SETTINGS))
                                } catch (_: Exception) {
                                    Toast.makeText(context, unavailableMsg, Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(R.string.label_system_screensaver),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = stringResource(R.string.dream_service_label),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsOptionChip(
    label: String,
    selected: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .testTag(testTag)
            .bouncyClickable(
                shape = AppShapes.CardInner,
                style = FeedbackStyle.CARD,
                onClick = onClick
            ),
        shape = AppShapes.CardInner,
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        border = BorderStroke(
            width = if (selected) 1.5.dp else 0.5.dp,
            color = if (selected) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
            }
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
        }
    }
}

@Composable
private fun SettingsGroupCard(
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.Card,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .bouncyClickable(
                shape = AppShapes.CardInner,
                style = FeedbackStyle.CARD,
                onClick = { onCheckedChange(!checked) }
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        thickness = 0.5.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
    )
}
