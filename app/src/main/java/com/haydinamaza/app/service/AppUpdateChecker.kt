package com.haydinamaza.app.service

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class AppUpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val notes: String
)

object AppUpdateChecker {
    private const val VERSION_JSON_URL =
        "https://raw.githubusercontent.com/kensopoy/namaztamam/main/version.json"

    suspend fun checkForUpdate(currentVersionCode: Int): AppUpdateInfo? = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL(VERSION_JSON_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 4000
                readTimeout = 4000
                requestMethod = "GET"
                setRequestProperty("Cache-Control", "no-cache")
            }
            try {
                if (conn.responseCode != 200) return@runCatching null
                val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                val json = JSONObject(body)
                val remoteCode = json.optInt("versionCode", 0)
                if (remoteCode <= currentVersionCode) return@runCatching null
                AppUpdateInfo(
                    versionCode = remoteCode,
                    versionName = json.optString("versionName", remoteCode.toString()),
                    apkUrl = json.optString(
                        "apkUrl",
                        "https://github.com/kensopoy/namaztamam/releases/latest/download/HaydiNamaza.apk"
                    ),
                    notes = json.optString("notes", "Yeni sürüm hazır.")
                )
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }
}
