package com.asxar.azam.telemetry

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.display.DisplayManager
import android.os.BatteryManager
import android.os.Build
import android.view.Choreographer
import android.view.Display

data class DeviceTelemetrySnapshot(
    val usedRamMb: Long,
    val totalRamMb: Long,
    val availRamMb: Long,
    val lowMemory: Boolean,
    val batteryPercent: Int,
    val batteryTempC: Float,
    val isCharging: Boolean,
    val displayRefreshHz: Int,
    val deviceModel: String,
    val androidVersion: String
)

object DeviceTelemetry {

    fun readSnapshot(context: Context): DeviceTelemetrySnapshot {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        activityManager?.getMemoryInfo(memInfo)

        val totalMb = memInfo.totalMem / (1024L * 1024L)
        val availMb = memInfo.availMem / (1024L * 1024L)
        val usedMb = (totalMb - availMb).coerceAtLeast(0L)

        val batteryIntent = context.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val pct = if (level >= 0 && scale > 0) (level * 100) / scale else 0
        val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val tempC = tempTenths / 10f
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val dm = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
        val refreshHz = dm?.getDisplay(Display.DEFAULT_DISPLAY)?.refreshRate?.toInt() ?: 60

        return DeviceTelemetrySnapshot(
            usedRamMb = usedMb,
            totalRamMb = totalMb,
            availRamMb = availMb,
            lowMemory = memInfo.lowMemory,
            batteryPercent = pct,
            batteryTempC = tempC,
            isCharging = charging,
            displayRefreshHz = refreshHz,
            deviceModel = "${Build.MANUFACTURER} ${Build.MODEL}",
            androidVersion = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
        )
    }
}

class LiveFpsTracker(
    private val onFpsMeasured: (Int) -> Unit
) : Choreographer.FrameCallback {

    private var active = false
    private var frameCount = 0
    private var lastWindowNs = 0L

    fun start() {
        if (active) return
        active = true
        frameCount = 0
        lastWindowNs = 0L
        Choreographer.getInstance().postFrameCallback(this)
    }

    fun stop() {
        active = false
        Choreographer.getInstance().removeFrameCallback(this)
    }

    override fun doFrame(frameTimeNanos: Long) {
        if (!active) return
        if (lastWindowNs == 0L) {
            lastWindowNs = frameTimeNanos
        }
        frameCount++
        val elapsedNs = frameTimeNanos - lastWindowNs
        if (elapsedNs >= 500_000_000L) {
            val fps = ((frameCount * 1_000_000_000.0) / elapsedNs).toInt().coerceIn(1, 240)
            onFpsMeasured(fps)
            frameCount = 0
            lastWindowNs = frameTimeNanos
        }
        Choreographer.getInstance().postFrameCallback(this)
    }
}
