package com.example.ui.screens

import android.content.res.Configuration
import android.os.Build
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.BackgroundStyle
import com.example.domain.model.BatteryState
import com.example.domain.model.ChargingSource
import com.example.domain.model.ClockDisplayStyle
import com.example.domain.model.ClockFont
import com.example.domain.model.HomeSheet
import com.example.ui.ClockUiState
import com.example.ui.components.BackgroundPickerSheet
import com.example.ui.components.BrightnessControlSheet
import com.example.ui.components.ClockBackgroundLayer
import com.example.ui.components.FeedbackIconButton
import com.example.ui.components.FeedbackPillButton
import com.example.ui.components.FeedbackStyle
import com.example.ui.components.MinimalDigitalClockContent
import com.example.ui.components.bouncyClickable
import com.example.ui.theme.AppShapes
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    uiState: ClockUiState,
    onEnterClock: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSheet: (HomeSheet) -> Unit,
    onDismissSheet: () -> Unit,
    onDisplayStyleSelected: (ClockDisplayStyle) -> Unit,
    onClockFontSelected: (ClockFont) -> Unit,
    onUseSystemBrightnessChange: (Boolean) -> Unit,
    onScreenBrightnessChange: (Float) -> Unit,
    onSoftwareDimmerChange: (Float) -> Unit,
    onSelectBackground: (BackgroundStyle) -> Unit,
    onBgDimOverlayChange: (Float) -> Unit,
    onImportCustomPhoto: (android.net.Uri) -> Unit,
    onClearCustomPhoto: () -> Unit
) {
    val hasOpenSheet = uiState.activeSheet != HomeSheet.None
    val bgBlurRadius by animateDpAsState(
        targetValue = if (hasOpenSheet && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 18.dp else 0.dp,
        animationSpec = tween(220),
        label = "home_bg_blur"
    )

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (bgBlurRadius > 0.dp) Modifier.blur(bgBlurRadius) else Modifier)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 104.dp)
                    .widthIn(max = if (isLandscape) 760.dp else 600.dp)
                    .align(Alignment.TopCenter),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Minimal top bar: short brand wordmark + settings button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    FeedbackIconButton(
                        icon = Icons.Rounded.Settings,
                        contentDescription = stringResource(R.string.action_settings),
                        onClick = onOpenSettings,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        border = BorderStroke(
                            0.5.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.testTag("btn_open_settings")
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Hero Live Mini-Clock Preview Card
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_clock_preview")
                        .bouncyClickable(
                            shape = AppShapes.Card,
                            style = FeedbackStyle.CARD,
                            onClickLabel = stringResource(R.string.cd_enter_clock),
                            onClick = onEnterClock
                        ),
                    shape = AppShapes.Card,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(
                        0.5.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                            .aspectRatio(if (isLandscape) 2.25f else 1.72f)
                            .clip(AppShapes.CardInner)
                    ) {
                        ClockBackgroundLayer(settings = uiState.settings)
                        MinimalDigitalClockContent(
                            settings = uiState.settings,
                            battery = uiState.battery,
                            isMiniPreview = true
                        )
                        if (uiState.settings.softwareDimmer > 0.02f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = uiState.settings.softwareDimmer * 0.65f))
                            )
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .size(30.dp)
                                .clip(AppShapes.Pill)
                                .background(Color.White.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Fullscreen,
                                contentDescription = stringResource(R.string.cd_enter_clock),
                                tint = Color(0xFFEDEBE6).copy(alpha = 0.85f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Minimal icon + short label status strip
                StatusChipStrip(
                    battery = uiState.battery,
                    isLandscape = isLandscape,
                    pixelShiftEnabled = uiState.settings.pixelShiftEnabled
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Display style selector moved onto HomeScreen (建筑几何 / 复古翻页 / 复古数码 / 极简指针)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.Card,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Style,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.label_display_style),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            ClockDisplayStyle.entries.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    pair.forEach { style ->
                                        val selected = uiState.settings.displayStyle == style
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("style_option_${style.key}")
                                                .bouncyClickable(
                                                    shape = AppShapes.CardInner,
                                                    style = FeedbackStyle.CARD,
                                                    onClick = { onDisplayStyleSelected(style) }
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
                                                    text = style.label,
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
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Clock font selector moved onto HomeScreen
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.Card,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TextFields,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.label_clock_font),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ClockFont.entries.forEach { font ->
                                val selected = uiState.settings.clockFont == font
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(68.dp)
                                        .testTag("font_option_${font.name.lowercase()}")
                                        .bouncyClickable(
                                            shape = AppShapes.CardInner,
                                            style = FeedbackStyle.CARD,
                                            onClick = { onClockFontSelected(font) }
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
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = "12:45",
                                            fontFamily = font.fontFamily(),
                                            fontWeight = FontWeight.Light,
                                            fontSize = 19.sp,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = font.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Quick Brightness & Background cards (Auto Trigger & Burn-In Protection live in Settings)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ControlGridCard(
                        icon = Icons.Rounded.Brightness6,
                        title = stringResource(R.string.card_brightness),
                        value = if (uiState.settings.useSystemBrightness) {
                            "自动"
                        } else {
                            "${(uiState.settings.screenBrightness * 100).roundToInt()}%"
                        },
                        highlighted = false,
                        testTag = "card_brightness",
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenSheet(HomeSheet.Brightness) }
                    )
                    ControlGridCard(
                        icon = Icons.Rounded.Wallpaper,
                        title = stringResource(R.string.card_background),
                        value = uiState.settings.backgroundStyle.label,
                        highlighted = false,
                        testTag = "card_background",
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenSheet(HomeSheet.Background) }
                    )
                }
            }

            // Floating bottom primary tonal pill button
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                FeedbackPillButton(
                    onClick = onEnterClock,
                    modifier = Modifier
                        .widthIn(min = 210.dp)
                        .testTag("btn_enter_clock"),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    defaultElevation = 4.dp,
                    pressedElevation = 1.dp,
                    contentPadding = PaddingValues(horizontal = 26.dp, vertical = 14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Fullscreen,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.action_enter_clock),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // Frosted Glass Bottom Sheets (over blurred background)
        BrightnessControlSheet(
            visible = uiState.activeSheet == HomeSheet.Brightness,
            settings = uiState.settings,
            onDismiss = onDismissSheet,
            onUseSystemBrightnessChange = onUseSystemBrightnessChange,
            onScreenBrightnessChange = onScreenBrightnessChange,
            onSoftwareDimmerChange = onSoftwareDimmerChange
        )

        BackgroundPickerSheet(
            visible = uiState.activeSheet == HomeSheet.Background,
            settings = uiState.settings,
            onDismiss = onDismissSheet,
            onSelectBackground = onSelectBackground,
            onDimOverlayChange = onBgDimOverlayChange,
            onImportCustomPhoto = onImportCustomPhoto,
            onClearCustomPhoto = onClearCustomPhoto
        )
    }
}

@Composable
private fun StatusChipStrip(
    battery: BatteryState,
    isLandscape: Boolean,
    pixelShiftEnabled: Boolean
) {
    val sourceLabel = when (battery.source) {
        ChargingSource.AC -> stringResource(R.string.source_ac)
        ChargingSource.USB -> stringResource(R.string.source_usb)
        ChargingSource.WIRELESS -> stringResource(R.string.source_wireless)
        ChargingSource.DOCK -> stringResource(R.string.source_dock)
        ChargingSource.NONE -> stringResource(R.string.status_discharging)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatusPill(
            icon = if (battery.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
            label = if (battery.isCharging) "${battery.percent}% · $sourceLabel" else "${battery.percent}%",
            active = battery.isCharging
        )
        StatusPill(
            icon = Icons.Rounded.ScreenRotation,
            label = if (isLandscape) stringResource(R.string.orientation_landscape)
            else stringResource(R.string.orientation_portrait),
            active = isLandscape
        )
        StatusPill(
            icon = Icons.Rounded.Shield,
            label = if (pixelShiftEnabled) "OLED" else "关闭",
            active = pixelShiftEnabled
        )
    }
}

@Composable
private fun StatusPill(
    icon: ImageVector,
    label: String,
    active: Boolean
) {
    val bg = if (active) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }
    val fg = if (active) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        shape = AppShapes.Chip,
        color = bg,
        contentColor = fg,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ControlGridCard(
    icon: ImageVector,
    title: String,
    value: String,
    highlighted: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bg = if (highlighted) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }
    val iconBg = if (highlighted) {
        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val contentColor = if (highlighted) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = modifier
            .height(104.dp)
            .testTag(testTag)
            .bouncyClickable(
                shape = AppShapes.Card,
                style = FeedbackStyle.CARD,
                onClick = onClick
            ),
        shape = AppShapes.Card,
        color = bg,
        contentColor = contentColor,
        border = BorderStroke(
            0.5.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (highlighted) 0.25f else 0.4f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(AppShapes.CardInner)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelMedium,
                    color = contentColor.copy(alpha = 0.68f),
                    maxLines = 1
                )
            }
        }
    }
}
