package com.amora.rpb.monitor

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build

data class DeviceSnapshot(
    val deviceName: String,
    val availableRamMb: Long,
    val totalRamMb: Long,
    val batteryPercent: Int?,
    val batteryTemperatureC: Float?
)

class DeviceMonitor(private val context: Context) {
    fun snapshot(): DeviceSnapshot {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memory = ActivityManager.MemoryInfo().also(activityManager::getMemoryInfo)
        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val level = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).takeIf { it in 0..100 }
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val rawTemp = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
        return DeviceSnapshot(
            deviceName = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}",
            availableRamMb = memory.availMem / (1024 * 1024),
            totalRamMb = memory.totalMem / (1024 * 1024),
            batteryPercent = level,
            batteryTemperatureC = if (rawTemp > 0) rawTemp / 10f else null
        )
    }
}
