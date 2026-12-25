package com.example.ui.navigation

import android.content.res.Configuration
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.ClockUiState
import com.example.ui.ClockViewModel
import com.example.ui.screens.ClockScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen

object AppRoutes {
    const val ROUTE_HOME = "home"
    const val ROUTE_CLOCK = "clock"
    const val ROUTE_SETTINGS = "settings"
}

@Composable
fun AppNavHost(
    viewModel: ClockViewModel,
    uiState: ClockUiState,
    onRouteChanged: (String) -> Unit,
    onReturnToDesktop: () -> Unit,
    navController: NavHostController = rememberNavController()
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppRoutes.ROUTE_HOME

    var previousCharging by remember { mutableStateOf<Boolean?>(null) }

    LaunchedEffect(currentRoute) {
        onRouteChanged(currentRoute)
    }

    // Edge-triggered charging & unplug automation:
    // - Charging detected (false -> true, or initial launch while charging) -> enter full-screen landscape clock
    // - Power disconnected (true -> false) while auto-entered -> exit clock back to normal screen / desktop
    LaunchedEffect(
        uiState.isSettingsLoaded,
        uiState.isBatteryLoaded,
        uiState.battery.isCharging,
        isLandscape,
        uiState.settings.autoTriggerOnCharge,
        uiState.settings.landscapeOnlyTrigger,
        uiState.settings.exitOnUnplug,
        uiState.settings.returnToDesktopOnUnplug,
        uiState.userDismissedAutoClock,
        uiState.enteredFromAutoCharge,
        currentRoute
    ) {
        if (!uiState.isSettingsLoaded || !uiState.isBatteryLoaded) return@LaunchedEffect

        val isCharging = uiState.battery.isCharging
        val wasCharging = previousCharging
        val orientationSatisfied = !uiState.settings.landscapeOnlyTrigger || isLandscape

        when {
            // Initial state already charging
            wasCharging == null -> {
                if (isCharging &&
                    uiState.settings.autoTriggerOnCharge &&
                    orientationSatisfied &&
                    !uiState.userDismissedAutoClock &&
                    currentRoute == AppRoutes.ROUTE_HOME
                ) {
                    viewModel.setEnteredFromAutoCharge(true)
                    navController.navigate(AppRoutes.ROUTE_CLOCK) {
                        launchSingleTop = true
                    }
                }
            }

            // Transition: unplugged -> charging
            !wasCharging && isCharging -> {
                viewModel.resetAutoClockDismissal()
                if (uiState.settings.autoTriggerOnCharge && orientationSatisfied && currentRoute != AppRoutes.ROUTE_CLOCK) {
                    viewModel.setEnteredFromAutoCharge(true)
                    navController.navigate(AppRoutes.ROUTE_CLOCK) {
                        launchSingleTop = true
                    }
                }
            }

            // Transition: charging -> unplugged
            wasCharging && !isCharging -> {
                viewModel.resetAutoClockDismissal()
                if (currentRoute == AppRoutes.ROUTE_CLOCK &&
                    uiState.enteredFromAutoCharge &&
                    uiState.settings.exitOnUnplug
                ) {
                    viewModel.setEnteredFromAutoCharge(false)
                    navController.popBackStack(AppRoutes.ROUTE_HOME, inclusive = false)
                    if (uiState.settings.returnToDesktopOnUnplug) {
                        onReturnToDesktop()
                    }
                }
            }

            // Already charging, user rotated into landscape with landscapeOnlyTrigger enabled
            isCharging &&
                uiState.settings.autoTriggerOnCharge &&
                orientationSatisfied &&
                !uiState.userDismissedAutoClock &&
                currentRoute == AppRoutes.ROUTE_HOME -> {
                viewModel.setEnteredFromAutoCharge(true)
                navController.navigate(AppRoutes.ROUTE_CLOCK) {
                    launchSingleTop = true
                }
            }
        }

        previousCharging = isCharging
    }

    NavHost(
        navController = navController,
        startDestination = AppRoutes.ROUTE_HOME,
        enterTransition = { fadeIn(tween(240)) },
        exitTransition = { fadeOut(tween(220)) },
        popEnterTransition = { fadeIn(tween(220)) },
        popExitTransition = { fadeOut(tween(200)) }
    ) {
        composable(AppRoutes.ROUTE_HOME) {
            HomeScreen(
                uiState = uiState,
                onEnterClock = {
                    viewModel.resetAutoClockDismissal()
                    viewModel.setEnteredFromAutoCharge(false)
                    navController.navigate(AppRoutes.ROUTE_CLOCK) {
                        launchSingleTop = true
                    }
                },
                onOpenSettings = {
                    navController.navigate(AppRoutes.ROUTE_SETTINGS) {
                        launchSingleTop = true
                    }
                },
                onOpenSheet = viewModel::openSheet,
                onDismissSheet = viewModel::dismissSheet,
                onDisplayStyleSelected = viewModel::setDisplayStyle,
                onClockFontSelected = viewModel::setClockFont,
                onUseSystemBrightnessChange = viewModel::setUseSystemBrightness,
                onScreenBrightnessChange = viewModel::setScreenBrightness,
                onSoftwareDimmerChange = viewModel::setSoftwareDimmer,
                onSelectBackground = viewModel::setBackgroundStyle,
                onBgDimOverlayChange = viewModel::setBackgroundDimOverlay,
                onImportCustomPhoto = viewModel::importCustomBackground,
                onClearCustomPhoto = viewModel::clearCustomBackground
            )
        }

        composable(AppRoutes.ROUTE_CLOCK) {
            ClockScreen(
                settings = uiState.settings,
                battery = uiState.battery,
                onExitClock = {
                    viewModel.markAutoClockDismissed()
                    navController.popBackStack(AppRoutes.ROUTE_HOME, inclusive = false)
                },
                onCycleDisplayStyle = viewModel::cycleDisplayStyle,
                onToggleForceLandscape = viewModel::setForceLandscapeInClock,
                onUseSystemBrightnessChange = viewModel::setUseSystemBrightness,
                onScreenBrightnessChange = viewModel::setScreenBrightness,
                onSoftwareDimmerChange = viewModel::setSoftwareDimmer,
                onSelectBackground = viewModel::setBackgroundStyle,
                onBgDimOverlayChange = viewModel::setBackgroundDimOverlay,
                onImportCustomPhoto = viewModel::importCustomBackground,
                onClearCustomPhoto = viewModel::clearCustomBackground,
                onPixelShiftChange = viewModel::setPixelShiftEnabled,
                onLuminanceDriftChange = viewModel::setLuminanceDriftEnabled,
                onShiftRangeChange = viewModel::setShiftRange,
                onShiftModeChange = viewModel::setShiftMode
            )
        }

        composable(AppRoutes.ROUTE_SETTINGS) {
            SettingsScreen(
                settings = uiState.settings,
                onBack = { navController.popBackStack() },
                onThemeModeSelected = viewModel::setThemeMode,
                onClockTintSelected = viewModel::setClockTint,
                onAutoTriggerChange = viewModel::setAutoTriggerOnCharge,
                onLandscapeOnlyChange = viewModel::setLandscapeOnlyTrigger,
                onExitOnUnplugChange = viewModel::setExitOnUnplug,
                onReturnToDesktopOnUnplugChange = viewModel::setReturnToDesktopOnUnplug,
                onForceLandscapeChange = viewModel::setForceLandscapeInClock,
                onKeepScreenOnChange = viewModel::setKeepScreenOn,
                onPixelShiftChange = viewModel::setPixelShiftEnabled,
                onLuminanceDriftChange = viewModel::setLuminanceDriftEnabled,
                onShiftRangeChange = viewModel::setShiftRange,
                onShiftModeChange = viewModel::setShiftMode,
                onUse24HourChange = viewModel::setUse24Hour,
                onShowBatteryChange = viewModel::setShowBattery,
                onBreathingColonChange = viewModel::setBreathingColon,
                onWeatherStageChange = viewModel::setWeatherStageEnabled
            )
        }
    }
}
