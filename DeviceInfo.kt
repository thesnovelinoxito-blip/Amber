package com.ember.launcher.perf

import android.app.ActivityManager
import android.content.Context
import android.os.Build

/** Datos del dispositivo que usamos para calibrar el rendimiento. */
data class DeviceInfo(
    val totalRamMb: Int,
    val cores: Int,
    val apiLevel: Int,
    val model: String,
) {
    companion object {
        fun read(context: Context): DeviceInfo {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val info = ActivityManager.MemoryInfo()
            am.getMemoryInfo(info)
            return DeviceInfo(
                totalRamMb = (info.totalMem / (1024 * 1024)).toInt(),
                cores = Runtime.getRuntime().availableProcessors(),
                apiLevel = Build.VERSION.SDK_INT,
                model = "${Build.MANUFACTURER} ${Build.MODEL}",
            )
        }
    }
}
