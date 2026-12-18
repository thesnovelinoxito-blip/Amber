package com.ember.launcher.perf

import android.content.Context
import android.os.Build
import android.os.PowerManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf

/** Observa la temperatura del dispositivo (Android 10+). */
object ThermalGuard {

    /** Devuelve [PowerManager].THERMAL_STATUS_*; en Android 9 siempre "ninguno" (0). */
    fun statusFlow(context: Context): Flow<Int> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return flowOf(0)
        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        return callbackFlow {
            trySend(pm.currentThermalStatus)
            val listener = PowerManager.OnThermalStatusChangedListener { status -> trySend(status) }
            pm.addThermalStatusListener(listener)
            awaitClose { pm.removeThermalStatusListener(listener) }
        }
    }

    fun isHot(status: Int): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && status >= PowerManager.THERMAL_STATUS_MODERATE

    fun describe(status: Int): String =
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) "Sin datos"
        else when (status) {
            PowerManager.THERMAL_STATUS_NONE -> "Fresco"
            PowerManager.THERMAL_STATUS_LIGHT -> "Templado"
            PowerManager.THERMAL_STATUS_MODERATE -> "Caliente"
            PowerManager.THERMAL_STATUS_SEVERE -> "Muy caliente"
            else -> "Crítico"
        }
}
