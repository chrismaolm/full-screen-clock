package com.example.ui.theme

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext

enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}

@Composable
fun resolveDarkTheme(themeMode: ThemeMode): Boolean {
    return when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
}

/**
 * Softens Android 12+ dynamic color tokens toward our pure neutral baseline
 * so buttons stay calm, low-saturation, and harmonious.
 */
private fun softenColorScheme(base: ColorScheme, target: ColorScheme): ColorScheme {
    fun mix(a: Color, b: Color, t: Float) = lerp(a, b, t)
    return base.copy(
        background = target.background,
        surface = target.surface,
        surfaceContainerLowest = target.surfaceContainerLowest,
        surfaceContainerLow = target.surfaceContainerLow,
        surfaceContainer = target.surfaceContainer,
        surfaceContainerHigh = target.surfaceContainerHigh,
        surfaceContainerHighest = target.surfaceContainerHighest,
        onBackground = target.onBackground,
        onSurface = target.onSurface,
        onSurfaceVariant = target.onSurfaceVariant,
        outline = target.outline,
        outlineVariant = target.outlineVariant,
        primary = mix(base.primary, target.primary, 0.55f),
        onPrimary = target.onPrimary,
        primaryContainer = mix(base.primaryContainer, target.primaryContainer, 0.65f),
        onPrimaryContainer = target.onPrimaryContainer,
        secondary = mix(base.secondary, target.secondary, 0.6f),
        secondaryContainer = mix(base.secondaryContainer, target.secondaryContainer, 0.7f),
        onSecondaryContainer = target.onSecondaryContainer,
        error = target.error,
        errorContainer = target.errorContainer,
        onErrorContainer = target.onErrorContainer
    )
}

@Composable
fun QuietClockTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val darkTheme = resolveDarkTheme(themeMode)
    val context = LocalContext.current

    val rawScheme = remember(darkTheme, dynamicColor, context) {
        val neutralTarget = if (darkTheme) QuietDarkColorScheme else QuietLightColorScheme
        if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val dynamic = if (darkTheme) {
                dynamicDarkColorScheme(context)
            } else {
                dynamicLightColorScheme(context)
            }
            softenColorScheme(dynamic, neutralTarget)
        } else {
            neutralTarget
        }
    }

    val animSpec = tween<Color>(durationMillis = 260)
    val animatedScheme = rawScheme.copy(
        background = animateColorAsState(rawScheme.background, animSpec, label = "bg").value,
        surface = animateColorAsState(rawScheme.surface, animSpec, label = "surface").value,
        surfaceContainerLow = animateColorAsState(rawScheme.surfaceContainerLow, animSpec, label = "scl").value,
        surfaceContainer = animateColorAsState(rawScheme.surfaceContainer, animSpec, label = "sc").value,
        surfaceContainerHigh = animateColorAsState(rawScheme.surfaceContainerHigh, animSpec, label = "sch").value,
        primaryContainer = animateColorAsState(rawScheme.primaryContainer, animSpec, label = "pc").value,
        onPrimaryContainer = animateColorAsState(rawScheme.onPrimaryContainer, animSpec, label = "opc").value,
        secondaryContainer = animateColorAsState(rawScheme.secondaryContainer, animSpec, label = "secC").value,
        onSurface = animateColorAsState(rawScheme.onSurface, animSpec, label = "onS").value,
        onSurfaceVariant = animateColorAsState(rawScheme.onSurfaceVariant, animSpec, label = "onSV").value
    )

    MaterialTheme(
        colorScheme = animatedScheme,
        typography = QuietClockTypography,
        shapes = QuietClockShapes,
        content = content
    )
}
