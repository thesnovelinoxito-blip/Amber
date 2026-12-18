package com.ember.launcher.data

import android.content.Context
import com.ember.launcher.perf.Profile
import com.ember.launcher.perf.Renderer

/** Ajustes persistentes (SharedPreferences, suficiente para este launcher). */
class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("ember_settings", Context.MODE_PRIVATE)

    var profile: Profile?
        get() = prefs.getString("profile", null)?.let { runCatching { Profile.valueOf(it) }.getOrNull() }
        set(v) = prefs.edit().putString("profile", v?.name).apply()

    var renderer: Renderer?
        get() = prefs.getString("renderer", null)?.let { runCatching { Renderer.valueOf(it) }.getOrNull() }
        set(v) = prefs.edit().putString("renderer", v?.name).apply()

    /** 0 = automático. */
    var customHeapMb: Int
        get() = prefs.getInt("custom_heap_mb", 0)
        set(v) = prefs.edit().putInt("custom_heap_mb", v).apply()

    var selectedVersion: String?
        get() = prefs.getString("selected_version", null)
        set(v) = prefs.edit().putString("selected_version", v).apply()

    var autoThermalThrottle: Boolean
        get() = prefs.getBoolean("auto_thermal", true)
        set(v) = prefs.edit().putBoolean("auto_thermal", v).apply()
}
