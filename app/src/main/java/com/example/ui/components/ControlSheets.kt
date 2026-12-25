package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.domain.model.BackgroundStyle
import com.example.domain.model.ClockSettings
import com.example.domain.model.ShiftMode
import com.example.domain.model.ShiftRange
import com.example.ui.theme.AppShapes
import com.example.ui.theme.OledPureBlack
import java.io.File
import kotlin.math.roundToInt

@Composable
fun BrightnessControlSheet(
    visible: Boolean,
    settings: ClockSettings,
    darkGlass: Boolean = false,
    onDismiss: () -> Unit,
    onUseSystemBrightnessChange: (Boolean) -> Unit,
    onScreenBrightnessChange: (Float) -> Unit,
    onSoftwareDimmerChange: (Float) -> Unit
) {
    val labelColor = if (darkGlass) Color(0xFFEDEBE6) else MaterialTheme.colorScheme.onSurface
    val subColor = if (darkGlass) Color(0xFFA0A5AF) else MaterialTheme.colorScheme.onSurfaceVariant
    val activeTrack = if (darkGlass) Color(0xFFE3B781) else MaterialTheme.colorScheme.primary
    val inactiveTrack = if (darkGlass) Color.White.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainerHighest

    FrostedBottomSheet(
        visible = visible,
        icon = Icons.Rounded.Brightness6,
        title = stringResource(R.string.card_brightness),
        darkGlass = darkGlass,
        onDismiss = onDismiss
    ) {
        // System brightness toggle
        SheetToggleRow(
            title = stringResource(R.string.label_system_brightness),
            checked = settings.useSystemBrightness,
            darkGlass = darkGlass,
            testTag = "switch_system_brightness",
            onCheckedChange = onUseSystemBrightnessChange
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Hardware screen brightness slider
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.label_hardware_brightness),
                style = MaterialTheme.typography.bodyMedium,
                color = subColor
            )
            Text(
                text = if (settings.useSystemBrightness) "自动" else "${(settings.screenBrightness * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelMedium,
                color = labelColor
            )
        }
        Slider(
            value = settings.screenBrightness,
            onValueChange = onScreenBrightnessChange,
            valueRange = 0.01f..1.0f,
            enabled = !settings.useSystemBrightness,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("slider_hardware_brightness"),
            colors = SliderDefaults.colors(
                thumbColor = activeTrack,
                activeTrackColor = activeTrack,
                inactiveTrackColor = inactiveTrack
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Software OLED night dimmer overlay
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.NightlightRound,
                    contentDescription = null,
                    tint = subColor,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = stringResource(R.string.label_dim_overlay),
                    style = MaterialTheme.typography.bodyMedium,
                    color = subColor
                )
            }
            Text(
                text = "${(settings.softwareDimmer * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelMedium,
                color = labelColor
            )
        }
        Slider(
            value = settings.softwareDimmer,
            onValueChange = onSoftwareDimmerChange,
            valueRange = 0f..0.75f,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("slider_software_dimmer"),
            colors = SliderDefaults.colors(
                thumbColor = activeTrack,
                activeTrackColor = activeTrack,
                inactiveTrackColor = inactiveTrack
            )
        )

        Spacer(modifier = Modifier.height(12.dp))
        FeedbackPillButton(
            onClick = onDismiss,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("brightness_sheet_done"),
            containerColor = if (darkGlass) Color(0xFF2B313B) else MaterialTheme.colorScheme.primaryContainer,
            contentColor = if (darkGlass) Color(0xFFEDEBE6) else MaterialTheme.colorScheme.onPrimaryContainer,
            defaultElevation = 1.dp,
            pressedElevation = 0.dp
        ) {
            Text(text = stringResource(R.string.action_done))
        }
    }
}

@Composable
fun BackgroundPickerSheet(
    visible: Boolean,
    settings: ClockSettings,
    darkGlass: Boolean = false,
    onDismiss: () -> Unit,
    onSelectBackground: (BackgroundStyle) -> Unit,
    onDimOverlayChange: (Float) -> Unit,
    onImportCustomPhoto: (Uri) -> Unit,
    onClearCustomPhoto: () -> Unit
) {
    val context = LocalContext.current
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onImportCustomPhoto(uri)
        }
    }

    val labelColor = if (darkGlass) Color(0xFFEDEBE6) else MaterialTheme.colorScheme.onSurface
    val subColor = if (darkGlass) Color(0xFFA0A5AF) else MaterialTheme.colorScheme.onSurfaceVariant
    val activeTrack = if (darkGlass) Color(0xFFE3B781) else MaterialTheme.colorScheme.primary
    val inactiveTrack = if (darkGlass) Color.White.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainerHighest

    val presets = remember {
        listOf(
            BackgroundStyle.OLED_BLACK,
            BackgroundStyle.OBSIDIAN_CARBON,
            BackgroundStyle.AMBER_DUSK,
            BackgroundStyle.MIDNIGHT_HORIZON,
            BackgroundStyle.OBSIDIAN_SILK,
            BackgroundStyle.CUSTOM_PHOTO
        )
    }

    FrostedBottomSheet(
        visible = visible,
        icon = Icons.Rounded.Wallpaper,
        title = stringResource(R.string.card_background),
        darkGlass = darkGlass,
        onDismiss = onDismiss
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .fillMaxWidth()
                .height(196.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(presets) { style ->
                val selected = settings.backgroundStyle == style
                val hasCustom = settings.customBackgroundPath != null &&
                    File(settings.customBackgroundPath).exists()

                Box(
                    modifier = Modifier
                        .aspectRatio(1.45f)
                        .testTag("bg_option_${style.name.lowercase()}")
                        .bouncyClickable(
                            shape = AppShapes.CardInner,
                            style = FeedbackStyle.CARD,
                            onClick = {
                                if (style == BackgroundStyle.CUSTOM_PHOTO && !hasCustom) {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                } else {
                                    onSelectBackground(style)
                                }
                            }
                        )
                        .border(
                            width = if (selected) 2.dp else 0.75.dp,
                            color = if (selected) {
                                activeTrack
                            } else {
                                if (darkGlass) Color.White.copy(alpha = 0.16f)
                                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            },
                            shape = AppShapes.CardInner
                        )
                        .clip(AppShapes.CardInner)
                        .background(style.solidColor ?: OledPureBlack)
                ) {
                    if (style.drawableRes != null) {
                        Image(
                            painter = painterResource(id = style.drawableRes),
                            contentDescription = style.label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (style == BackgroundStyle.CUSTOM_PHOTO && hasCustom) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(File(settings.customBackgroundPath!!))
                                .setParameter("version", settings.customBackgroundVersion, memoryCacheKey = null)
                                .crossfade(true)
                                .build(),
                            contentDescription = style.label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (style == BackgroundStyle.CUSTOM_PHOTO) {
                        Icon(
                            imageVector = Icons.Rounded.AddPhotoAlternate,
                            contentDescription = stringResource(R.string.action_pick_photo),
                            tint = Color.White.copy(alpha = 0.72f),
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(24.dp)
                        )
                    }

                    // Bottom label scrim
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.45f))
                            .padding(vertical = 3.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = style.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFEDEBE6)
                        )
                    }

                    if (selected) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .size(20.dp)
                                .clip(AppShapes.Pill)
                                .background(activeTrack),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = if (darkGlass) Color(0xFF1A140E) else MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }

        // Background dim slider when image background is active
        if (settings.backgroundStyle != BackgroundStyle.OLED_BLACK &&
            settings.backgroundStyle != BackgroundStyle.OBSIDIAN_CARBON
        ) {
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "背景压暗",
                    style = MaterialTheme.typography.bodyMedium,
                    color = subColor
                )
                Text(
                    text = "${(settings.backgroundDimOverlay * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = labelColor
                )
            }
            Slider(
                value = settings.backgroundDimOverlay,
                onValueChange = onDimOverlayChange,
                valueRange = 0f..0.85f,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("slider_bg_dim"),
                colors = SliderDefaults.colors(
                    thumbColor = activeTrack,
                    activeTrackColor = activeTrack,
                    inactiveTrackColor = inactiveTrack
                )
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FeedbackPillButton(
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("btn_pick_custom_photo"),
                containerColor = if (darkGlass) Color(0xFF2B313B) else MaterialTheme.colorScheme.secondaryContainer,
                contentColor = if (darkGlass) Color(0xFFEDEBE6) else MaterialTheme.colorScheme.onSecondaryContainer,
                defaultElevation = 1.dp,
                pressedElevation = 0.dp,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AddPhotoAlternate,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Text(text = stringResource(R.string.action_pick_photo))
            }

            if (settings.customBackgroundPath != null) {
                FeedbackIconButton(
                    icon = Icons.Rounded.DeleteOutline,
                    contentDescription = stringResource(R.string.action_clear_photo),
                    onClick = onClearCustomPhoto,
                    containerColor = if (darkGlass) {
                        Color(0xFF3E2220)
                    } else {
                        MaterialTheme.colorScheme.errorContainer
                    },
                    contentColor = if (darkGlass) {
                        Color(0xFFF2CFCC)
                    } else {
                        MaterialTheme.colorScheme.onErrorContainer
                    },
                    modifier = Modifier.testTag("btn_clear_custom_photo")
                )
            }
        }
    }
}

@Composable
fun BurnInProtectionSheet(
    visible: Boolean,
    settings: ClockSettings,
    darkGlass: Boolean = false,
    onDismiss: () -> Unit,
    onPixelShiftChange: (Boolean) -> Unit,
    onLuminanceDriftChange: (Boolean) -> Unit,
    onShiftRangeChange: (ShiftRange) -> Unit,
    onShiftModeChange: (ShiftMode) -> Unit
) {
    val subColor = if (darkGlass) Color(0xFFA0A5AF) else MaterialTheme.colorScheme.onSurfaceVariant

    FrostedBottomSheet(
        visible = visible,
        icon = Icons.Rounded.Shield,
        title = stringResource(R.string.card_burn_in),
        darkGlass = darkGlass,
        onDismiss = onDismiss
    ) {
        SheetToggleRow(
            title = stringResource(R.string.label_pixel_shift),
            checked = settings.pixelShiftEnabled,
            darkGlass = darkGlass,
            testTag = "switch_pixel_shift",
            onCheckedChange = onPixelShiftChange
        )
        Spacer(modifier = Modifier.height(6.dp))
        SheetToggleRow(
            title = stringResource(R.string.label_luminance_drift),
            checked = settings.luminanceDriftEnabled,
            darkGlass = darkGlass,
            testTag = "switch_luminance_drift",
            onCheckedChange = onLuminanceDriftChange
        )

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = stringResource(R.string.label_shift_range),
            style = MaterialTheme.typography.bodyMedium,
            color = subColor,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ShiftRange.entries.forEach { range ->
                SheetOptionChip(
                    label = range.label,
                    selected = settings.shiftRange == range,
                    darkGlass = darkGlass,
                    testTag = "shift_range_${range.name.lowercase()}",
                    modifier = Modifier.weight(1f),
                    onClick = { onShiftRangeChange(range) }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = stringResource(R.string.label_shift_mode),
            style = MaterialTheme.typography.bodyMedium,
            color = subColor,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ShiftMode.entries.forEach { mode ->
                SheetOptionChip(
                    label = mode.label,
                    selected = settings.shiftMode == mode,
                    darkGlass = darkGlass,
                    testTag = "shift_mode_${mode.name.lowercase()}",
                    modifier = Modifier.weight(1f),
                    onClick = { onShiftModeChange(mode) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        FeedbackPillButton(
            onClick = onDismiss,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("burn_in_sheet_done"),
            containerColor = if (darkGlass) Color(0xFF2B313B) else MaterialTheme.colorScheme.primaryContainer,
            contentColor = if (darkGlass) Color(0xFFEDEBE6) else MaterialTheme.colorScheme.onPrimaryContainer,
            defaultElevation = 1.dp,
            pressedElevation = 0.dp
        ) {
            Text(text = stringResource(R.string.action_done))
        }
    }
}

@Composable
private fun SheetToggleRow(
    title: String,
    checked: Boolean,
    darkGlass: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    val textColor = if (darkGlass) Color(0xFFEDEBE6) else MaterialTheme.colorScheme.onSurface
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .bouncyClickable(
                shape = AppShapes.CardInner,
                style = FeedbackStyle.CARD,
                onClick = { onCheckedChange(!checked) }
            )
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = textColor
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = if (darkGlass) {
                SwitchDefaults.colors(
                    checkedThumbColor = Color(0xFF1A140E),
                    checkedTrackColor = Color(0xFFE3B781),
                    uncheckedThumbColor = Color(0xFFA0A5AF),
                    uncheckedTrackColor = Color(0xFF252A34)
                )
            } else {
                SwitchDefaults.colors()
            }
        )
    }
}

@Composable
private fun SheetOptionChip(
    label: String,
    selected: Boolean,
    darkGlass: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bg = when {
        selected && darkGlass -> Color(0xFF362A1D)
        selected -> MaterialTheme.colorScheme.primaryContainer
        darkGlass -> Color.White.copy(alpha = 0.06f)
        else -> MaterialTheme.colorScheme.surfaceContainerLow
    }
    val fg = when {
        selected && darkGlass -> Color(0xFFE3B781)
        selected -> MaterialTheme.colorScheme.onPrimaryContainer
        darkGlass -> Color(0xFFB5BAC4)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val border = if (selected) {
        BorderStroke(1.dp, if (darkGlass) Color(0xFFE3B781).copy(alpha = 0.55f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
    } else {
        BorderStroke(0.5.dp, if (darkGlass) Color.White.copy(alpha = 0.1f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
    }

    Surface(
        modifier = modifier
            .height(48.dp)
            .testTag(testTag)
            .bouncyClickable(
                shape = AppShapes.Pill,
                style = FeedbackStyle.SHEET_BUTTON,
                onClick = onClick
            ),
        shape = AppShapes.Pill,
        color = bg,
        contentColor = fg,
        border = border
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
