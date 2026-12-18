package com.ember.launcher.perf

import kotlin.math.roundToInt

/** Genera los argumentos de la JVM calibrados para el dispositivo y el perfil. */
object JvmArgsBuilder {

    const val MIN_HEAP_MB = 768
    private const val MAX_HEAP_CAP_MB = 6144
    /** RAM que dejamos libre para Android y el resto de procesos. */
    private const val SYSTEM_RESERVE_MB = 1536

    /** Máximo de heap que permitimos configurar a mano en este dispositivo. */
    fun maxAllowedHeapMb(device: DeviceInfo): Int =
        (device.totalRamMb - SYSTEM_RESERVE_MB).coerceIn(MIN_HEAP_MB, MAX_HEAP_CAP_MB).roundDown(128)

    fun recommendedHeapMb(device: DeviceInfo, profile: Profile): Int {
        val wanted = (device.totalRamMb * profile.ramFraction).roundToInt().roundDown(128)
        return wanted.coerceIn(MIN_HEAP_MB, maxAllowedHeapMb(device))
    }

    fun build(device: DeviceInfo, profile: Profile, customHeapMb: Int? = null): List<String> {
        val maxMb = (customHeapMb ?: recommendedHeapMb(device, profile))
            .coerceIn(MIN_HEAP_MB, maxAllowedHeapMb(device))
        val minMb = (maxMb / 2).coerceAtLeast(256)

        val args = mutableListOf("-Xms${minMb}M", "-Xmx${maxMb}M")

        val useG1 = device.totalRamMb >= 4096 && device.cores > 4
        if (useG1) {
            args += listOf(
                "-XX:+UseG1GC",
                "-XX:MaxGCPauseMillis=40",
                "-XX:G1HeapRegionSize=4M",
                "-XX:ParallelGCThreads=${(device.cores / 2).coerceIn(2, 4)}",
            )
            if (device.totalRamMb >= 6144) args += "-XX:+UseStringDeduplication"
        } else {
            // Con poca RAM o pocos núcleos, el GC serial es el que menos consume.
            args += "-XX:+UseSerialGC"
        }

        args += listOf(
            "-XX:+DisableExplicitGC",
            "-XX:-UsePerfData",
            "-Dsun.rmi.dgc.server.gcInterval=2147483646",
        )
        return args
    }

    private fun Int.roundDown(step: Int) = (this / step) * step
}
