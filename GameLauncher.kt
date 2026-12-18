package com.ember.launcher.launch

import com.ember.launcher.perf.Renderer
import java.io.File

data class LaunchRequest(
    val versionId: String,
    val jvmArgs: List<String>,
    val renderer: Renderer,
    val gameDir: File,
)

sealed interface LaunchResult {
    data object Started : LaunchResult
    data class Failed(val reason: String) : LaunchResult
}

/**
 * Punto de integración con el núcleo que realmente ejecuta Minecraft
 * (runtime de Java, puente OpenGL, descarga de librerías/assets, entrada táctil).
 *
 * Ese núcleo NO se reescribe aquí: se toma de ZalithLauncher / PojavLauncher
 * (GPL-3.0). Ver README.md, sección "Integrar el núcleo".
 */
interface GameLauncher {
    suspend fun launch(request: LaunchRequest): LaunchResult
}

/** Implementación temporal hasta conectar el núcleo real. */
class UnconnectedLauncher : GameLauncher {
    override suspend fun launch(request: LaunchRequest): LaunchResult =
        LaunchResult.Failed(
            "Núcleo de juego no conectado todavía. Preparado: ${request.versionId}, " +
                "${request.renderer.label}, ${request.jvmArgs.first { it.startsWith("-Xmx") }}."
        )
}
