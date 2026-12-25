package com.example

import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.ClockViewModel
import com.example.ui.navigation.AppNavHost
import com.example.ui.navigation.AppRoutes
import com.example.ui.theme.QuietClockTheme
import com.example.ui.theme.resolveDarkTheme

class MainActivity : ComponentActivity() {

    private val viewModel: ClockViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        )

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val toastMessage by viewModel.lastToastMessage.collectAsStateWithLifecycle()
            var activeRoute by remember { mutableStateOf(AppRoutes.ROUTE_HOME) }

            // Allow clock route to display over the lockscreen & turn screen on
            LaunchedEffect(activeRoute) {
                applyLockScreenFlags(activeRoute == AppRoutes.ROUTE_CLOCK)
            }

            LaunchedEffect(toastMessage) {
                toastMessage?.let { msg ->
                    Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()
                    viewModel.consumeToastMessage()
                }
            }

            QuietClockTheme(themeMode = uiState.settings.themeMode) {
                val useDarkBars = activeRoute == AppRoutes.ROUTE_CLOCK ||
                    resolveDarkTheme(uiState.settings.themeMode)

                LaunchedEffect(useDarkBars) {
                    val style = if (useDarkBars) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    }
                    enableEdgeToEdge(
                        statusBarStyle = style,
                        navigationBarStyle = style
                    )
                }

                AppNavHost(
                    viewModel = viewModel,
                    uiState = uiState,
                    onRouteChanged = { activeRoute = it },
                    onReturnToDesktop = { moveTaskToBack(true) }
                )
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun applyLockScreenFlags(enable: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(enable)
            setTurnScreenOn(enable)
        } else {
            if (enable) {
                window.addFlags(
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                )
            } else {
                window.clearFlags(
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                )
            }
        }
    }
}
