package com.ember.launcher

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ember.launcher.data.McVersion
import com.ember.launcher.data.SettingsStore
import com.ember.launcher.data.VersionRepository
import com.ember.launcher.launch.GameLauncher
import com.ember.launcher.launch.LaunchRequest
import com.ember.launcher.launch.LaunchResult
import com.ember.launcher.launch.UnconnectedLauncher
import com.ember.launcher.perf.DeviceInfo
import com.ember.launcher.perf.JvmArgsBuilder
import com.ember.launcher.perf.OptionsPatcher
import com.ember.launcher.perf.Profile
import com.ember.launcher.perf.Recommender
import com.ember.launcher.perf.Renderer
import com.ember.launcher.perf.ThermalGuard
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val settings = SettingsStore(app)
    private val repo = VersionRepository(app)
    private val launcher: GameLauncher = UnconnectedLauncher() // ← sustituir por el núcleo real

    val device: DeviceInfo = DeviceInfo.read(app)

    var profile by mutableStateOf(settings.profile ?: Recommender.profileFor(device))
        private set
    var renderer by mutableStateOf(settings.renderer ?: Recommender.rendererFor(device))
        private set
    /** null = automático. */
    var customHeapMb by mutableStateOf(settings.customHeapMb.takeIf { it > 0 })
        private set
    var autoThermal by mutableStateOf(settings.autoThermalThrottle)
        private set
    var selectedVersion by mutableStateOf(settings.selectedVersion)
        private set

    var versions by mutableStateOf<List<McVersion>>(emptyList())
        private set
    var loadingVersions by mutableStateOf(false)
        private set
    var versionsError by mutableStateOf<String?>(null)
        private set
    var showSnapshots by mutableStateOf(false)

    var launching by mutableStateOf(false)
        private set
    var message by mutableStateOf<String?>(null)

    val thermalStatus: StateFlow<Int> = ThermalGuard.statusFlow(app)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    /** Perfil realmente aplicado: baja un escalón si el móvil está caliente y el auto-ajuste está activo. */
    fun effectiveProfile(thermal: Int): Profile =
        if (autoThermal && ThermalGuard.isHot(thermal)) profile.lower() else profile

    fun heapMb(thermal: Int = 0): Int =
        customHeapMb ?: JvmArgsBuilder.recommendedHeapMb(device, effectiveProfile(thermal))

    fun jvmArgs(thermal: Int = 0): List<String> =
        JvmArgsBuilder.build(device, effectiveProfile(thermal), customHeapMb)

    init { refreshVersions() }

    fun refreshVersions() {
        viewModelScope.launch {
            loadingVersions = true
            versionsError = null
            repo.load()
                .onSuccess { list ->
                    versions = list
                    if (selectedVersion == null) {
                        selectVersion(list.firstOrNull { it.isRelease }?.id)
                    }
                }
                .onFailure { versionsError = "No se pudo cargar la lista (¿sin conexión?)" }
            loadingVersions = false
        }
    }

    fun selectVersion(id: String?) { selectedVersion = id; settings.selectedVersion = id }
    fun selectProfile(p: Profile) { profile = p; settings.profile = p }
    fun selectRenderer(r: Renderer) { renderer = r; settings.renderer = r }
    fun setCustomHeap(mb: Int?) { customHeapMb = mb; settings.customHeapMb = mb ?: 0 }
    fun setAutoThermal(on: Boolean) { autoThermal = on; settings.autoThermalThrottle = on }

    fun play() {
        val version = selectedVersion ?: run { message = "Elige una versión primero"; return }
        if (launching) return
        viewModelScope.launch {
            launching = true
            val thermal = thermalStatus.value
            val gameDir = File(getApplication<Application>().getExternalFilesDir(null), "game")
            runCatching { OptionsPatcher.apply(File(gameDir, "options.txt"), effectiveProfile(thermal)) }
            val result = launcher.launch(LaunchRequest(version, jvmArgs(thermal), renderer, gameDir))
            message = when (result) {
                LaunchResult.Started -> "Iniciando $version…"
                is LaunchResult.Failed -> result.reason
            }
            launching = false
        }
    }
}
