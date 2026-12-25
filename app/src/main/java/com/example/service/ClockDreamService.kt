package com.example.service

import android.service.dreams.DreamService
import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.data.BatteryMonitor
import com.example.data.SettingsRepository
import com.example.domain.model.BatteryState
import com.example.domain.model.ClockSettings
import com.example.ui.components.ClockBackgroundLayer
import com.example.ui.components.MinimalDigitalClockContent
import com.example.ui.theme.QuietClockTheme
import com.example.ui.theme.ThemeMode

/**
 * Official Android Screen Saver (Daydream) service so users can trigger
 * QuietClock automatically across the OS whenever charging or docked.
 * Rotates content smoothly into landscape if the system hosts the dream in portrait.
 */
class ClockDreamService : DreamService(), LifecycleOwner, SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isInteractive = false
        isFullscreen = true
        isScreenBright = false

        val settingsRepo = SettingsRepository(applicationContext)
        val batteryMonitor = BatteryMonitor(applicationContext)

        val composeView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@ClockDreamService)
            setViewTreeSavedStateRegistryOwner(this@ClockDreamService)
            setContent {
                val settings by settingsRepo.settingsFlow.collectAsState(initial = ClockSettings())
                val battery by batteryMonitor.observeBatteryState().collectAsState(initial = BatteryState())
                var sawCharging by remember { mutableStateOf(false) }

                LaunchedEffect(battery.isCharging, settings.exitOnUnplug) {
                    if (battery.isCharging) {
                        sawCharging = true
                    } else if (sawCharging && settings.exitOnUnplug) {
                        this@ClockDreamService.finish()
                    }
                }

                LaunchedEffect(settings.useSystemBrightness, settings.screenBrightness) {
                    val lp = window?.attributes ?: return@LaunchedEffect
                    lp.screenBrightness = if (settings.useSystemBrightness) {
                        WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                    } else {
                        settings.screenBrightness.coerceIn(0.01f, 1.0f)
                    }
                    window?.attributes = lp
                }

                QuietClockTheme(themeMode = ThemeMode.DARK) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        ClockBackgroundLayer(settings = settings)

                        val shouldRotate = settings.forceLandscapeInClock && maxHeight > maxWidth
                        if (shouldRotate) {
                            Box(
                                modifier = Modifier
                                    .requiredSize(width = maxHeight, height = maxWidth)
                                    .graphicsLayer { rotationZ = 90f }
                                    .displayCutoutPadding(),
                                contentAlignment = Alignment.Center
                            ) {
                                MinimalDigitalClockContent(
                                    settings = settings,
                                    battery = battery,
                                    isMiniPreview = false
                                )
                            }
                        } else {
                            MinimalDigitalClockContent(
                                settings = settings,
                                battery = battery,
                                isMiniPreview = false,
                                modifier = Modifier.displayCutoutPadding()
                            )
                        }

                        if (settings.softwareDimmer > 0.005f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = settings.softwareDimmer))
                            )
                        }
                    }
                }
            }
        }
        setContentView(composeView)
    }

    override fun onDreamingStarted() {
        super.onDreamingStarted()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }

    override fun onDreamingStopped() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        super.onDreamingStopped()
    }

    override fun onDetachedFromWindow() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        super.onDetachedFromWindow()
    }
}
