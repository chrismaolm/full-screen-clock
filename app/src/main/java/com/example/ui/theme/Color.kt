package com.example.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Pure, calm light palette — low noise, soft neutral surfaces
val LightBackground = Color(0xFFF6F6F4)
val LightSurface = Color(0xFFF6F6F4)
val LightSurfaceContainerLowest = Color(0xFFFFFFFF)
val LightSurfaceContainerLow = Color(0xFFF1F1EE)
val LightSurfaceContainer = Color(0xFFEBEBE7)
val LightSurfaceContainerHigh = Color(0xFFE5E5E0)
val LightSurfaceContainerHighest = Color(0xFFDFDFDA)

val LightPrimary = Color(0xFF2E3440)
val LightOnPrimary = Color(0xFFF7F7F5)
val LightPrimaryContainer = Color(0xFFE2E5EB)
val LightOnPrimaryContainer = Color(0xFF1F242D)

val LightSecondary = Color(0xFF5A5D63)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFEBEBE8)
val LightOnSecondaryContainer = Color(0xFF2B2D31)

val LightTertiary = Color(0xFF8C6A4A)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFF1E6D9)
val LightOnTertiaryContainer = Color(0xFF3E2B18)

val LightError = Color(0xFF9E4B45)
val LightOnError = Color(0xFFFFFFFF)
val LightErrorContainer = Color(0xFFF3DDD9)
val LightOnErrorContainer = Color(0xFF4F1D19)

val LightOnSurface = Color(0xFF1B1D21)
val LightOnSurfaceVariant = Color(0xFF5E626A)
val LightOutline = Color(0xFF8A8E96)
val LightOutlineVariant = Color(0xFFD0D2D6)

// Pure, deep dark palette — refined graphite levels, low eye strain
val DarkBackground = Color(0xFF0D0F12)
val DarkSurface = Color(0xFF0D0F12)
val DarkSurfaceContainerLowest = Color(0xFF07080A)
val DarkSurfaceContainerLow = Color(0xFF14171C)
val DarkSurfaceContainer = Color(0xFF1A1E24)
val DarkSurfaceContainerHigh = Color(0xFF22272F)
val DarkSurfaceContainerHighest = Color(0xFF2B313B)

val DarkPrimary = Color(0xFFDCE0E6)
val DarkOnPrimary = Color(0xFF14171C)
val DarkPrimaryContainer = Color(0xFF282E38)
val DarkOnPrimaryContainer = Color(0xFFEAECEF)

val DarkSecondary = Color(0xFFB5BAC4)
val DarkOnSecondary = Color(0xFF1A1E24)
val DarkSecondaryContainer = Color(0xFF21252D)
val DarkOnSecondaryContainer = Color(0xFFDCE0E6)

val DarkTertiary = Color(0xFFD8B58A)
val DarkOnTertiary = Color(0xFF2F200E)
val DarkTertiaryContainer = Color(0xFF362A1D)
val DarkOnTertiaryContainer = Color(0xFFF2DFC6)

val DarkError = Color(0xFFC97B74)
val DarkOnError = Color(0xFF3B1512)
val DarkErrorContainer = Color(0xFF3E2220)
val DarkOnErrorContainer = Color(0xFFF2CFCC)

val DarkOnSurface = Color(0xFFEDEBE6)
val DarkOnSurfaceVariant = Color(0xFF9EA3AD)
val DarkOutline = Color(0xFF5A606B)
val DarkOutlineVariant = Color(0xFF2D333D)

// True OLED Black & Ambient Clock Surface Tokens
val OledPureBlack = Color(0xFF000000)
val ObsidianCarbon = Color(0xFF0A0C0F)

// Low-saturation calm clock numeral tints (sleep-friendly)
val ClockTintPureWhite = Color(0xFFEEECE7)
val ClockTintWarmAmber = Color(0xFFE3B781)
val ClockTintSoftSage = Color(0xFFA9C5B2)
val ClockTintIceMist = Color(0xFFAEC3D6)
val ClockTintDuskRose = Color(0xFFD8B2B6)

val QuietLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceContainer,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant
)

val QuietDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceContainer,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant
)
