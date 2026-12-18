package com.ember.launcher.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class McVersion(val id: String, val type: String, val releaseTime: String) {
    val isRelease get() = type == "release"
}

/** Descarga la lista oficial de versiones de Mojang y la guarda en caché para uso sin conexión. */
class VersionRepository(context: Context) {
    private val cache = File(context.filesDir, "version_manifest_v2.json")

    suspend fun load(): Result<List<McVersion>> = withContext(Dispatchers.IO) {
        runCatching { parse(download().also { cache.writeText(it) }) }
            .recoverCatching {
                if (cache.exists()) parse(cache.readText()) else throw it
            }
    }

    private fun download(): String {
        val conn = URL(MANIFEST_URL).openConnection() as HttpURLConnection
        conn.connectTimeout = 8_000
        conn.readTimeout = 8_000
        return try {
            conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun parse(json: String): List<McVersion> {
        val arr = JSONObject(json).getJSONArray("versions")
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            McVersion(o.getString("id"), o.getString("type"), o.getString("releaseTime"))
        }
    }

    private companion object {
        const val MANIFEST_URL = "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"
    }
}
