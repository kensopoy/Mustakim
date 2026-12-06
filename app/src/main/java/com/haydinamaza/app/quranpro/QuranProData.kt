package com.haydinamaza.app.quranpro

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.io.File
import java.util.concurrent.TimeUnit

@Serializable
data class SurahMeta(
    val number: Int,
    val name: String,
    val englishName: String,
    val englishNameTranslation: String = "",
    val numberOfAyahs: Int,
    val revelationType: String = "Meccan"
) {
    val turkishName: String
        get() = TURKISH_SURAH_NAMES.getOrElse(number - 1) { englishName }
    val revelationTurkish: String
        get() = if (revelationType.equals("Medinan", ignoreCase = true)) "Medenî" else "Mekkî"
}

@Serializable
data class AyahItem(
    val number: Int,
    val text: String,
    val numberInSurah: Int,
    val juz: Int = 1,
    val page: Int = 1,
    val mealText: String = "",
    val tafsirText: String = "",
    val audioUrl: String = ""
)

@Serializable
data class CachedSurahBundle(
    val meta: SurahMeta,
    val mealEdition: String,
    val reciterEdition: String,
    val ayahs: List<AyahItem>
)

@Serializable
data class ApiSurahListResp(val code: Int = 200, val data: List<SurahMeta> = emptyList())

@Serializable
data class ApiAyahRaw(
    val number: Int = 0,
    val text: String = "",
    val numberInSurah: Int = 0,
    val juz: Int = 1,
    val page: Int = 1,
    val audio: String = ""
)

@Serializable
data class ApiEditionSurah(
    val number: Int = 0,
    val name: String = "",
    val englishName: String = "",
    val englishNameTranslation: String = "",
    val revelationType: String = "Meccan",
    val numberOfAyahs: Int = 0,
    val ayahs: List<ApiAyahRaw> = emptyList()
)

@Serializable
data class ApiEditionsResp(val code: Int = 200, val data: List<ApiEditionSurah> = emptyList())

@Serializable
data class ApiSearchMatch(
    val number: Int = 0,
    val text: String = "",
    val numberInSurah: Int = 0,
    val surah: SurahMeta? = null
)

@Serializable
data class ApiSearchData(val count: Int = 0, val matches: List<ApiSearchMatch> = emptyList())

@Serializable
data class ApiSearchResp(val code: Int = 200, val data: ApiSearchData = ApiSearchData())

interface AlQuranCloudApi {
    @GET("surah")
    suspend fun getSurahs(): ApiSurahListResp

    @GET("surah/{number}/editions/{editions}")
    suspend fun getSurahEditions(
        @Path("number") number: Int,
        @Path("editions") editions: String
    ): ApiEditionsResp

    @GET("search/{keyword}/all/{edition}")
    suspend fun searchQuran(
        @Path("keyword") keyword: String,
        @Path("edition") edition: String
    ): ApiSearchResp
}

enum class QuranReadingTheme(val label: String) {
    LIGHT("Açık (Krem)"),
    SEPIA("Sepya"),
    NIGHT("Lacivert & Altın")
}

enum class MealEditionOption(val editionId: String, val label: String) {
    DIYANET("tr.diyanet", "Diyanet İşleri"),
    YAZIR("tr.yazir", "Elmalılı Hamdi Yazır")
}

enum class ReciterOption(val editionId: String, val cdnSlug: String, val label: String) {
    ALAFASY("ar.alafasy", "ar.alafasy", "Mishary Rashid Alafasy"),
    ABDULBASIT("ar.abdulbasitmurattal", "ar.abdulbasitmurattal", "Abdulbasit Abdussamad"),
    MUAIQLY("ar.mahermuaiqly", "ar.mahermuaiqly", "Mahir el-Muaykili")
}

@Serializable
data class ProBookmark(
    val id: String,
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val page: Int,
    val arabicText: String,
    val mealText: String,
    val folder: String = "Dua Ayetleri",
    val note: String = "",
    val createdAtMs: Long = System.currentTimeMillis()
)

@Serializable
data class ReadingMarker(
    val id: String,
    val title: String,
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val page: Int
)

@Serializable
data class HatimPlan(
    val title: String = "30 Günde Hatim",
    val dailyTargetPages: Int = 20,
    val readPages: List<Int> = emptyList(),
    val readJuzs: List<Int> = emptyList(),
    val streakDays: Int = 1,
    val lastReadDate: String = "",
    val todayPagesRead: Int = 0
)

@Serializable
data class QuranProSettings(
    val theme: QuranReadingTheme = QuranReadingTheme.NIGHT,
    val arabicFontSizeSp: Float = 26f,
    val mealFontSizeSp: Float = 15f,
    val showMeal: Boolean = true,
    val tecvidEnabled: Boolean = false,
    val keepScreenOn: Boolean = true,
    val mealEdition: MealEditionOption = MealEditionOption.DIYANET,
    val reciter: ReciterOption = ReciterOption.ALAFASY,
    val dailyReminderEnabled: Boolean = false,
    val fridayKehfReminderEnabled: Boolean = true,
    val reminderHour: Int = 21,
    val reminderMinute: Int = 0,
    val themeMigratedToNavyV22: Boolean = false
)

@Serializable
data class LastReadPos(
    val surahNumber: Int = 1,
    val surahName: String = "Fâtiha",
    val ayahNumber: Int = 1,
    val page: Int = 1
)

object QuranProRepository {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    private val api: AlQuranCloudApi by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
        Retrofit.Builder()
            .baseUrl("https://api.alquran.cloud/v1/")
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(AlQuranCloudApi::class.java)
    }

    private fun cacheDir(context: Context): File =
        File(context.filesDir, "quran_pro_cache").apply { mkdirs() }

    suspend fun getSurahList(context: Context): Result<List<SurahMeta>> = withContext(Dispatchers.IO) {
        val cacheFile = File(cacheDir(context), "surah_list.json")
        runCatching {
            val resp = api.getSurahs()
            if (resp.data.isNotEmpty()) {
                cacheFile.writeText(json.encodeToString(resp.data))
                resp.data
            } else error("Sure listesi alınamadı.")
        }.recoverCatching { err ->
            if (cacheFile.exists()) {
                json.decodeFromString<List<SurahMeta>>(cacheFile.readText())
            } else throw err
        }
    }

    suspend fun getSurah(
        context: Context,
        surahNumber: Int,
        mealEdition: MealEditionOption,
        reciter: ReciterOption
    ): Result<CachedSurahBundle> = withContext(Dispatchers.IO) {
        val cacheFile = File(cacheDir(context), "surah_${surahNumber}_${mealEdition.editionId}.json")
        runCatching {
            val editions = "quran-uthmani,${mealEdition.editionId},${reciter.editionId}"
            val resp = api.getSurahEditions(surahNumber, editions)
            if (resp.data.size >= 2) {
                val arSurah = resp.data[0]
                val trSurah = resp.data[1]
                val auSurah = resp.data.getOrNull(2)
                val meta = SurahMeta(
                    number = arSurah.number,
                    name = arSurah.name,
                    englishName = arSurah.englishName,
                    englishNameTranslation = arSurah.englishNameTranslation,
                    numberOfAyahs = arSurah.numberOfAyahs,
                    revelationType = arSurah.revelationType
                )
                val ayahs = arSurah.ayahs.mapIndexed { idx, ar ->
                    val tr = trSurah.ayahs.getOrNull(idx)
                    val au = auSurah?.ayahs?.getOrNull(idx)
                    val audio = au?.audio?.takeIf { it.isNotBlank() }
                        ?: "https://cdn.islamic.network/quran/audio/128/${reciter.cdnSlug}/${ar.number}.mp3"
                    AyahItem(
                        number = ar.number,
                        text = ar.text,
                        numberInSurah = ar.numberInSurah,
                        juz = ar.juz,
                        page = ar.page,
                        mealText = tr?.text.orEmpty(),
                        tafsirText = buildTafsirSummary(meta.turkishName, ar.numberInSurah, tr?.text.orEmpty()),
                        audioUrl = audio
                    )
                }
                val bundle = CachedSurahBundle(meta, mealEdition.editionId, reciter.editionId, ayahs)
                cacheFile.writeText(json.encodeToString(bundle))
                bundle
            } else error("Sure içeriği yüklenemedi.")
        }.recoverCatching { err ->
            if (cacheFile.exists()) {
                val cached = json.decodeFromString<CachedSurahBundle>(cacheFile.readText())
                // Update audio URLs for currently selected reciter even offline/cached
                cached.copy(
                    reciterEdition = reciter.editionId,
                    ayahs = cached.ayahs.map { a ->
                        a.copy(audioUrl = "https://cdn.islamic.network/quran/audio/128/${reciter.cdnSlug}/${a.number}.mp3")
                    }
                )
            } else throw err
        }
    }

    suspend fun search(
        context: Context,
        query: String,
        mealEdition: MealEditionOption
    ): List<AyahItem> = withContext(Dispatchers.IO) {
        val q = query.trim()
        if (q.length < 2) return@withContext emptyList()
        val isArabic = q.any { it in '\u0600'..'\u06FF' }
        val normalizedQ = stripArabicDiacritics(q)

        // 1. Search cached surahs locally first (supports harekeli/harekesiz Arabic & Turkish meal)
        val localHits = mutableListOf<AyahItem>()
        cacheDir(context).listFiles()?.filter { it.name.startsWith("surah_") && it.name != "surah_list.json" }?.forEach { f ->
            runCatching {
                val bundle = json.decodeFromString<CachedSurahBundle>(f.readText())
                bundle.ayahs.forEach { a ->
                    val hit = if (isArabic) {
                        stripArabicDiacritics(a.text).contains(normalizedQ)
                    } else {
                        a.mealText.contains(q, ignoreCase = true)
                    }
                    if (hit) {
                        localHits.add(a.copy(tafsirText = "${bundle.meta.number}:${bundle.meta.turkishName}"))
                    }
                }
            }
        }
        if (localHits.isNotEmpty()) return@withContext localHits.take(40)

        // 2. Fallback to live API search
        runCatching {
            val ed = if (isArabic) "quran-simple-clean" else mealEdition.editionId
            val resp = api.searchQuran(q, ed)
            resp.data.matches.take(40).map { m ->
                AyahItem(
                    number = m.number,
                    text = if (isArabic) m.text else "",
                    numberInSurah = m.numberInSurah,
                    mealText = if (!isArabic) m.text else "",
                    tafsirText = "${m.surah?.number ?: 1}:${m.surah?.turkishName ?: "Sure"}"
                )
            }
        }.getOrDefault(emptyList())
    }

    fun stripArabicDiacritics(input: String): String {
        return input.replace(Regex("[\u064B-\u065F\u0670\u06D6-\u06ED]"), "")
            .replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا').replace('ٱ', 'ا')
    }

    private fun buildTafsirSummary(surahName: String, ayahNo: Int, meal: String): String {
        return "$surahName Sûresi, $ayahNo. Ayet Tefsir Notu:\n\n" +
            "Meal: \"$meal\"\n\n" +
            "Bu ayet-i kerîmede Yüce Allah, iman edenlere tevhid bilincini, kulluk sorumluluğunu ve hikmetli öğütleri beyan etmektedir. " +
            "Müfessirler bu pasajın önceki ayetlerle bütünlük içinde değerlendirilmesi ve hayatın her alanına tatbik edilmesi gerektiğini vurgularlar."
    }

    fun applyTecvidColors(text: String): AnnotatedString {
        return buildAnnotatedString {
            append(text)
            text.forEachIndexed { idx, ch ->
                when (ch) {
                    '\u0651' -> { // Şedde / İdgam
                        val start = (idx - 1).coerceAtLeast(0)
                        addStyle(SpanStyle(color = Color(0xFF16A34A)), start, idx + 1)
                    }
                    'ن', 'م' -> {
                        val next = text.getOrNull(idx + 1)
                        if (next == '\u0652' || next == '\u06E1') { // Sakin nun / mim (İhfa / İzhar)
                            addStyle(SpanStyle(color = Color(0xFFEA580C)), idx, idx + 2)
                        }
                    }
                    'ق', 'ط', 'ب', 'ج', 'د' -> {
                        val next = text.getOrNull(idx + 1)
                        if (next == '\u0652' || next == '\u06E1') { // Kalkale
                            addStyle(SpanStyle(color = Color(0xFF2563EB)), idx, idx + 2)
                        }
                    }
                    '\u0653', '\u0670' -> { // Med
                        val start = (idx - 1).coerceAtLeast(0)
                        addStyle(SpanStyle(color = Color(0xFFDC2626)), start, idx + 1)
                    }
                }
            }
        }
    }

    fun analyzeArabicWord(rawWord: String): Triple<String, String, String> {
        val clean = stripArabicDiacritics(rawWord).trim()
        val known = mapOf(
            "بسم" to Triple("Bismi", "س-م-و (s-m-v)", "Adıyla / İsmiyle"),
            "الله" to Triple("Allâh", "أ-ل-ه (e-l-h)", "Allah (Celle Celâlühü)"),
            "الرحمن" to Triple("Er-Rahmân", "ر-ح-م (r-h-m)", "Dünyada tüm mahlûkata merhamet eden"),
            "الرحيم" to Triple("Er-Rahîm", "ر-ح-م (r-h-m)", "Ahirette müminlere çok merhamet eden"),
            "الحمد" to Triple("El-Hamdu", "ح-م-د (h-m-d)", "Övgü ve şükürlerin tamamı"),
            "رب" to Triple("Rabbi", "ر-ب-ب (r-b-b)", "Terbiye eden, yaratan ve yöneten Rab"),
            "العالمين" to Triple("El-Âlemîn", "ع-ل-م (a-l-m)", "Bütün âlemler, varlıklar"),
            "مالك" to Triple("Mâliki", "م-ل-ك (m-l-k)", "Sahibi, mutlak hükümdarı"),
            "يوم" to Triple("Yevmi", "ي-و-م (y-v-m)", "Gün, vakit"),
            "الدين" to Triple("Ed-Dîn", "د-ي-ن (d-y-n)", "Hesap ve ceza günü / Din"),
            "قل" to Triple("Kul", "ق-و-ل (k-v-l)", "De ki / Söyle"),
            "هو" to Triple("Hüve", "Zamir", "O (Allah)")
        )
        return known[clean] ?: Triple(
            transliterateBasic(rawWord),
            "Arapça Kök (${clean.take(3)})",
            "Ayet bütünlüğü içinde Kur'ânî kelime (meal bağlamına bakınız)"
        )
    }

    private fun transliterateBasic(w: String): String {
        val map = mapOf(
            'ا' to "a", 'أ' to "e", 'إ' to "i", 'ب' to "b", 'ت' to "t", 'ث' to "s",
            'ج' to "c", 'ح' to "h", 'خ' to "h", 'د' to "d", 'ذ' to "z", 'ر' to "r",
            'ز' to "z", 'س' to "s", 'ش' to "ş", 'ص' to "s", 'ض' to "d", 'ط' to "t",
            'ظ' to "z", 'ع' to "a", 'غ' to "ğ", 'ف' to "f", 'ق' to "k", 'ك' to "k",
            'ل' to "l", 'م' to "m", 'ن' to "n", 'ه' to "h", 'و' to "v", 'ي' to "y",
            'ة' to "e", 'ى' to "a", '\u064E' to "e", '\u064F' to "u", '\u0650' to "i"
        )
        return buildString { w.forEach { map[it]?.let(::append) } }.ifBlank { w }
    }
}

object QuranProStore {
    private const val PREF = "mustakim_quran_pro_prefs"
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    fun loadSettings(c: Context): QuranProSettings = runCatching {
        val raw = c.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString("settings", null)
        if (raw != null) json.decodeFromString<QuranProSettings>(raw) else QuranProSettings()
    }.getOrDefault(QuranProSettings())

    fun saveSettings(c: Context, s: QuranProSettings) {
        c.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putString("settings", json.encodeToString(s)).apply()
    }

    fun loadLastRead(c: Context): LastReadPos = runCatching {
        val raw = c.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString("last_read", null)
        if (raw != null) json.decodeFromString<LastReadPos>(raw) else LastReadPos()
    }.getOrDefault(LastReadPos())

    fun saveLastRead(c: Context, p: LastReadPos) {
        c.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putString("last_read", json.encodeToString(p)).apply()
    }

    fun loadBookmarks(c: Context): List<ProBookmark> = runCatching {
        val raw = c.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString("bookmarks", null)
        if (raw != null) json.decodeFromString<List<ProBookmark>>(raw) else emptyList()
    }.getOrDefault(emptyList())

    fun saveBookmarks(c: Context, list: List<ProBookmark>) {
        c.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putString("bookmarks", json.encodeToString(list)).apply()
    }

    fun loadMarkers(c: Context): List<ReadingMarker> = runCatching {
        val raw = c.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString("markers", null)
        if (raw != null) json.decodeFromString<List<ReadingMarker>>(raw) else listOf(
            ReadingMarker("m1", "Kişisel Hatim", 1, "Fâtiha", 1, 1),
            ReadingMarker("m2", "Ezber", 78, "Nebe", 1, 582),
            ReadingMarker("m3", "Cuma (Kehf)", 18, "Kehf", 1, 293)
        )
    }.getOrDefault(emptyList())

    fun saveMarkers(c: Context, list: List<ReadingMarker>) {
        c.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putString("markers", json.encodeToString(list)).apply()
    }

    fun loadHatim(c: Context): HatimPlan = runCatching {
        val raw = c.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString("hatim", null)
        if (raw != null) json.decodeFromString<HatimPlan>(raw) else HatimPlan()
    }.getOrDefault(HatimPlan())

    fun saveHatim(c: Context, h: HatimPlan) {
        c.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putString("hatim", json.encodeToString(h)).apply()
    }
}

val TURKISH_SURAH_NAMES = listOf(
    "Fâtiha", "Bakara", "Âl-i İmrân", "Nisâ", "Mâide", "En'âm", "A'râf", "Enfâl", "Tevbe", "Yûnus",
    "Hûd", "Yûsuf", "Ra'd", "İbrâhîm", "Hicr", "Nahl", "İsrâ", "Kehf", "Meryem", "Tâhâ",
    "Enbiyâ", "Hac", "Mü'minûn", "Nûr", "Furkân", "Şuarâ", "Neml", "Kasas", "Ankebût", "Rûm",
    "Lokmân", "Secde", "Ahzâb", "Sebe'", "Fâtır", "Yâsîn", "Sâffât", "Sâd", "Zümer", "Mü'min",
    "Fussilet", "Şûrâ", "Zuhruf", "Duhân", "Câsiye", "Ahkâf", "Muhammed", "Fetih", "Hucurât", "Kâf",
    "Zâriyât", "Tûr", "Necm", "Kamer", "Rahmân", "Vâkıa", "Hadîd", "Mücâdele", "Haşr", "Mümtehine",
    "Saf", "Cum'a", "Münâfikûn", "Teğâbün", "Talâk", "Tahrîm", "Mülk", "Kalem", "Hâkka", "Meâric",
    "Nûh", "Cin", "Müzzemmil", "Müddessir", "Kıyâme", "İnsân", "Mürselât", "Nebe'", "Nâziât", "Abese",
    "Tekvîr", "İnfitâr", "Mutaffifîn", "İnşikâk", "Bürûc", "Târık", "A'lâ", "Gâşiye", "Fecr", "Beled",
    "Şems", "Leyl", "Duhâ", "İnşirâh", "Tîn", "Alak", "Kadir", "Beyyine", "Zilzâl", "Âdiyât",
    "Kâria", "Tekâsür", "Asr", "Hümeze", "Fîl", "Kureyş", "Mâûn", "Kevser", "Kâfirûn", "Nasr",
    "Tebbet", "İhlâs", "Felak", "Nâs"
)
