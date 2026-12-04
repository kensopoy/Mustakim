package com.haydinamaza.app.data.quranaudio

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.concurrent.TimeUnit

class QuranAudioRepository(
    context: Context,
    private val api: Mp3QuranApi = Mp3QuranApi.create()
) {
    private val appCtx = context.applicationContext
    private val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }
    private val cacheTtlMs = TimeUnit.HOURS.toMillis(24)

    private val recitersCacheFile = File(appCtx.filesDir, "mp3quran_reciters_cache.json")
    private val suwarCacheFile = File(appCtx.filesDir, "mp3quran_suwar_cache.json")

    suspend fun getReciters(forceRefresh: Boolean = false): Result<List<Reciter>> = withContext(Dispatchers.IO) {
        val cached = readCachedReciters()
        val cacheFresh = cached != null && !forceRefresh && (System.currentTimeMillis() - recitersCacheFile.lastModified() < cacheTtlMs)
        if (cacheFresh) return@withContext Result.success(cached!!)

        val remoteResult = fetchRecitersWithLangFallback()
        if (remoteResult.isSuccess) return@withContext remoteResult
        if (cached != null) return@withContext Result.success(cached)
        remoteResult
    }

    suspend fun refreshRecitersInBackground(): Result<List<Reciter>> = withContext(Dispatchers.IO) {
        fetchRecitersWithLangFallback()
    }

    suspend fun getSuwar(forceRefresh: Boolean = false): Result<List<SurahItem>> = withContext(Dispatchers.IO) {
        val cached = readCachedSuwar()
        val cacheFresh = cached != null && !forceRefresh && (System.currentTimeMillis() - suwarCacheFile.lastModified() < cacheTtlMs)
        if (cacheFresh) return@withContext Result.success(cached!!)

        val remoteResult = fetchSuwarWithLangFallback()
        if (remoteResult.isSuccess) return@withContext remoteResult
        if (cached != null) return@withContext Result.success(cached)
        remoteResult
    }

    suspend fun refreshSuwarInBackground(): Result<List<SurahItem>> = withContext(Dispatchers.IO) {
        fetchSuwarWithLangFallback()
    }

    fun buildAudioUrl(moshaf: Moshaf, sureNo: Int): String {
        val base = moshaf.server.trimEnd('/')
        val padded = sureNo.coerceIn(1, 114).toString().padStart(3, '0')
        return "$base/$padded.mp3"
    }

    fun availableSurahs(moshaf: Moshaf, allSuwar: List<SurahItem>): List<SurahItem> {
        val map = allSuwar.associateBy { it.id }
        return moshaf.surahIds.map { id ->
            map[id] ?: SurahItem(id = id, name = "$id. Sure")
        }
    }

    private suspend fun fetchRecitersWithLangFallback(): Result<List<Reciter>> = runCatching {
        for (lang in listOf("tr", "ar", "eng")) {
            val resp = runCatching { api.getReciters(lang) }.getOrNull()
            val list = resp?.reciters.orEmpty().filter { it.moshaf.isNotEmpty() }
            if (list.isNotEmpty()) {
                recitersCacheFile.writeText(json.encodeToString(RecitersResponse(list)))
                return@runCatching list.map { it.toDomain() }
            }
        }
        error("Kâri listesi alınamadı.")
    }

    private suspend fun fetchSuwarWithLangFallback(): Result<List<SurahItem>> = runCatching {
        for (lang in listOf("tr", "ar", "eng")) {
            val resp = runCatching { api.getSuwar(lang) }.getOrNull()
            val list = resp?.suwar.orEmpty()
            if (list.isNotEmpty()) {
                suwarCacheFile.writeText(json.encodeToString(SuwarResponse(list)))
                return@runCatching list.map { it.toDomain() }
            }
        }
        error("Sure listesi alınamadı.")
    }

    private fun readCachedReciters(): List<Reciter>? = runCatching {
        if (!recitersCacheFile.exists()) return null
        val parsed = json.decodeFromString<RecitersResponse>(recitersCacheFile.readText())
        parsed.reciters.takeIf { it.isNotEmpty() }?.map { it.toDomain() }
    }.getOrNull()

    private fun readCachedSuwar(): List<SurahItem>? = runCatching {
        if (!suwarCacheFile.exists()) return null
        val parsed = json.decodeFromString<SuwarResponse>(suwarCacheFile.readText())
        parsed.suwar.takeIf { it.isNotEmpty() }?.map { it.toDomain() }
    }.getOrNull()
}
