package com.example.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.core.content.ContextCompat
import com.example.domain.model.BatteryState
import com.example.domain.model.ChargingSource
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Observes real device battery & charging state via Android system broadcasts.
 * Handles ACTION_POWER_CONNECTED / ACTION_POWER_DISCONNECTED immediately without
 * waiting on lagging sticky ACTION_BATTERY_CHANGED updates.
 */
class BatteryMonitor(private val context: Context) {

    fun observeBatteryState(): Flow<BatteryState> = callbackFlow {
        var latestState = BatteryState()

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                val action = intent?.action
                val batteryIntent = if (action == Intent.ACTION_BATTERY_CHANGED) {
                    intent
                } else {
                    context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                }
                val parsed = if (batteryIntent != null) parseBatteryIntent(batteryIntent) else latestState

                val nextState = when (action) {
                    Intent.ACTION_POWER_CONNECTED -> parsed.copy(
                        isCharging = true,
                        source = if (parsed.source == ChargingSource.NONE) ChargingSource.AC else parsed.source
                    )
                    Intent.ACTION_POWER_DISCONNECTED -> parsed.copy(
                        isCharging = false,
                        isFull = false,
                        source = ChargingSource.NONE
                    )
                    else -> parsed
                }
                latestState = nextState
                trySend(nextState)
            }
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
        }

        val stickyIntent = ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        latestState = parseBatteryIntent(stickyIntent)
        trySend(latestState)

        awaitClose {
            try {
                context.unregisterReceiver(receiver)
            } catch (_: IllegalArgumentException) {
                // Already unregistered
            }
        }
    }.distinctUntilChanged()

    private fun parseBatteryIntent(intent: Intent?): BatteryState {
        if (intent == null) return BatteryState()
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val isFull = status == BatteryManager.BATTERY_STATUS_FULL

        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val percent = if (level >= 0 && scale > 0) {
            ((level * 100f) / scale).toInt().coerceIn(0, 100)
        } else {
            0
        }

        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
        val source = when (plugged) {
            BatteryManager.BATTERY_PLUGGED_AC -> ChargingSource.AC
            BatteryManager.BATTERY_PLUGGED_USB -> ChargingSource.USB
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> ChargingSource.WIRELESS
            BatteryManager.BATTERY_PLUGGED_DOCK -> ChargingSource.DOCK
            else -> ChargingSource.NONE
        }

        return BatteryState(
            isCharging = isCharging || source != ChargingSource.NONE,
            isFull = isFull,
            percent = percent,
            source = source
        )
    }
}
