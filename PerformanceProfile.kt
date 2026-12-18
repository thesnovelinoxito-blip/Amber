package com.ember.launcher.perf

/** Perfil de rendimiento: define memoria, distancias y opciones gráficas del juego. */
enum class Profile(
    val label: String,
    val description: String,
    /** Fracción de la RAM total que se le da al heap de Java. */
    val ramFraction: Float,
    val renderDistance: Int,
    val simulationDistance: Int,
    val maxFps: Int,
    val fancyGraphics: Boolean,
    /** 0 = todas, 1 = reducidas, 2 = mínimas */
    val particles: Int,
) {
    BATTERY(
        label = "Ahorro",
        description = "Menos calor y batería. Distancias cortas, 30 FPS.",
        ramFraction = 0.30f,
        renderDistance = 4,
        simulationDistance = 5,
        maxFps = 30,
        fancyGraphics = false,
        particles = 2,
    ),
    BALANCED(
        label = "Equilibrado",
        description = "Buen punto medio para casi cualquier móvil.",
        ramFraction = 0.38f,
        renderDistance = 6,
        simulationDistance = 6,
        maxFps = 60,
        fancyGraphics = false,
        particles = 1,
    ),
    PERFORMANCE(
        label = "Rendimiento",
        description = "Más distancia y fluidez. Recomendado con 6 GB o más.",
        ramFraction = 0.45f,
        renderDistance = 8,
        simulationDistance = 8,
        maxFps = 90,
        fancyGraphics = false,
        particles = 1,
    ),
    ULTRA(
        label = "Máximo",
        description = "Para móviles potentes con buena refrigeración.",
        ramFraction = 0.50f,
        renderDistance = 12,
        simulationDistance = 10,
        maxFps = 120,
        fancyGraphics = true,
        particles = 0,
    );

    /** Devuelve el perfil inmediatamente más bajo (para bajar carga si hay calor). */
    fun lower(): Profile = entries.getOrElse(ordinal - 1) { this }
}

/** Motor gráfico (traducción OpenGL) que usará el juego. */
enum class Renderer(val label: String, val description: String) {
    GL4ES("GL4ES", "Compatible con casi todo. Buen rendimiento en gama media."),
    ANGLE("ANGLE (Vulkan)", "OpenGL ES sobre Vulkan. Suele ir mejor en Android 10+."),
    ZINK("Zink (Vulkan)", "OpenGL completo sobre Vulkan. Para versiones y shaders exigentes."),
}

object Recommender {
    /** Perfil sugerido según la RAM y los núcleos del dispositivo. */
    fun profileFor(device: DeviceInfo): Profile = when {
        device.totalRamMb < 3500 -> Profile.BATTERY
        device.totalRamMb < 5500 -> Profile.BALANCED
        device.totalRamMb < 9500 -> Profile.PERFORMANCE
        else -> if (device.cores >= 8) Profile.ULTRA else Profile.PERFORMANCE
    }

    /** Renderer sugerido según la versión de Android. */
    fun rendererFor(device: DeviceInfo): Renderer = when {
        device.apiLevel >= 29 && device.totalRamMb >= 5500 -> Renderer.ANGLE
        else -> Renderer.GL4ES
    }
}
