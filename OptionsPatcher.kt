package com.ember.launcher.perf

import java.io.File

/**
 * Ajusta el archivo options.txt de Minecraft según el perfil.
 * Solo cambia las claves que conoce; el resto queda intacto.
 */
object OptionsPatcher {

    fun apply(optionsFile: File, profile: Profile) {
        val wanted = linkedMapOf(
            "renderDistance" to profile.renderDistance.toString(),
            "simulationDistance" to profile.simulationDistance.toString(),
            "maxFps" to profile.maxFps.toString(),
            "particles" to profile.particles.toString(),
            "fancyGraphics" to profile.fancyGraphics.toString(),
            "entityDistanceScaling" to if (profile == Profile.BATTERY) "0.5" else "1.0",
        )

        val lines = if (optionsFile.exists()) optionsFile.readLines().toMutableList() else mutableListOf()
        val pending = wanted.toMutableMap()

        for (i in lines.indices) {
            val key = lines[i].substringBefore(':', missingDelimiterValue = "")
            val value = pending.remove(key) ?: continue
            lines[i] = "$key:$value"
        }
        pending.forEach { (k, v) -> lines += "$k:$v" }

        optionsFile.parentFile?.mkdirs()
        optionsFile.writeText(lines.joinToString("\n") + "\n")
    }
}
