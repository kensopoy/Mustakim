package com.haydinamaza.app.quranpro

import android.app.Application
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class QuranProUiState(
    val surahs: List<SurahMeta> = emptyList(),
    val isLoadingSurahs: Boolean = false,
    val activeSurah: CachedSurahBundle? = null,
    val isLoadingSurah: Boolean = false,
    val errorMsg: String? = null,
    val settings: QuranProSettings = QuranProSettings(),
    val lastRead: LastReadPos = LastReadPos(),
    val bookmarks: List<ProBookmark> = emptyList(),
    val markers: List<ReadingMarker> = emptyList(),
    val hatim: HatimPlan = HatimPlan(),
    val searchResults: List<AyahItem> = emptyList(),
    val isSearching: Boolean = false,
    val isPlaying: Boolean = false,
    val playingAyahNumberInSurah: Int? = null,
    val playbackSpeed: Float = 1.0f,
    val repeatStartAyah: Int? = null,
    val repeatEndAyah: Int? = null,
    val repeatCountTarget: Int = 1, // -1 = infinite
    val repeatRemaining: Int = 1
)

class QuranProViewModel(application: Application) : AndroidViewModel(application) {
    private val appCtx = application.applicationContext
    private val _uiState = MutableStateFlow(
        QuranProUiState(
            settings = QuranProStore.loadSettings(appCtx).let { s ->
                if (!s.themeMigratedToNavyV22) {
                    val migrated = s.copy(theme = QuranReadingTheme.NIGHT, themeMigratedToNavyV22 = true)
                    QuranProStore.saveSettings(appCtx, migrated)
                    migrated
                } else s
            },
            lastRead = QuranProStore.loadLastRead(appCtx),
            bookmarks = QuranProStore.loadBookmarks(appCtx),
            markers = QuranProStore.loadMarkers(appCtx),
            hatim = QuranProStore.loadHatim(appCtx)
        )
    )
    val uiState: StateFlow<QuranProUiState> = _uiState.asStateFlow()

    private val player: ExoPlayer = ExoPlayer.Builder(appCtx).build().apply {
        setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
                .build(),
            true
        )
        addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _uiState.update { it.copy(isPlaying = isPlaying) }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) {
                    handleAyahEnded()
                }
            }
        })
    }

    init {
        loadSurahList()
    }

    fun loadSurahList() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingSurahs = true, errorMsg = null) }
            val res = QuranProRepository.getSurahList(appCtx)
            res.onSuccess { list ->
                _uiState.update { it.copy(surahs = list, isLoadingSurahs = false) }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoadingSurahs = false, errorMsg = err.message ?: "Sure listesi alınamadı.") }
            }
        }
    }

    fun openSurah(surahNumber: Int, scrollToAyah: Int = 1) {
        viewModelScope.launch {
            val s = _uiState.value.settings
            _uiState.update { it.copy(isLoadingSurah = true, errorMsg = null) }
            val res = QuranProRepository.getSurah(appCtx, surahNumber, s.mealEdition, s.reciter)
            res.onSuccess { bundle ->
                val targetAyah = bundle.ayahs.firstOrNull { it.numberInSurah == scrollToAyah } ?: bundle.ayahs.firstOrNull()
                val newLast = LastReadPos(
                    surahNumber = bundle.meta.number,
                    surahName = bundle.meta.turkishName,
                    ayahNumber = targetAyah?.numberInSurah ?: 1,
                    page = targetAyah?.page ?: 1
                )
                QuranProStore.saveLastRead(appCtx, newLast)
                _uiState.update { it.copy(activeSurah = bundle, isLoadingSurah = false, lastRead = newLast) }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoadingSurah = false, errorMsg = err.message ?: "Sure yüklenemedi.") }
            }
        }
    }

    fun closeSurah() {
        stopAudio()
        _uiState.update { it.copy(activeSurah = null) }
    }

    fun updateLastRead(ayah: AyahItem) {
        val surah = _uiState.value.activeSurah ?: return
        val newLast = LastReadPos(surah.meta.number, surah.meta.turkishName, ayah.numberInSurah, ayah.page)
        QuranProStore.saveLastRead(appCtx, newLast)
        _uiState.update { it.copy(lastRead = newLast) }
    }

    fun playAyah(ayahNumberInSurah: Int) {
        val bundle = _uiState.value.activeSurah ?: return
        val ayah = bundle.ayahs.firstOrNull { it.numberInSurah == ayahNumberInSurah } ?: return
        if (ayah.audioUrl.isBlank()) return
        _uiState.update { it.copy(playingAyahNumberInSurah = ayahNumberInSurah) }
        updateLastRead(ayah)
        player.setMediaItem(MediaItem.fromUri(ayah.audioUrl))
        player.setPlaybackSpeed(_uiState.value.playbackSpeed)
        player.prepare()
        player.play()
    }

    fun togglePlayPause() {
        val cur = _uiState.value.playingAyahNumberInSurah
        if (cur == null) {
            val first = _uiState.value.activeSurah?.ayahs?.firstOrNull()?.numberInSurah ?: 1
            playAyah(first)
        } else if (player.isPlaying) {
            player.pause()
        } else {
            player.play()
        }
    }

    fun playNextAyah() {
        val bundle = _uiState.value.activeSurah ?: return
        val cur = _uiState.value.playingAyahNumberInSurah ?: 0
        val next = bundle.ayahs.firstOrNull { it.numberInSurah > cur }
        if (next != null) playAyah(next.numberInSurah) else stopAudio()
    }

    fun playPrevAyah() {
        val bundle = _uiState.value.activeSurah ?: return
        val cur = _uiState.value.playingAyahNumberInSurah ?: 1
        val prev = bundle.ayahs.lastOrNull { it.numberInSurah < cur }
        if (prev != null) playAyah(prev.numberInSurah)
    }

    fun setPlaybackSpeed(speed: Float) {
        _uiState.update { it.copy(playbackSpeed = speed) }
        player.setPlaybackSpeed(speed)
    }

    fun setMemorizeRepeat(startAyah: Int?, endAyah: Int?, repeatCount: Int) {
        _uiState.update {
            it.copy(
                repeatStartAyah = startAyah,
                repeatEndAyah = endAyah,
                repeatCountTarget = repeatCount,
                repeatRemaining = repeatCount
            )
        }
        if (startAyah != null) playAyah(startAyah)
    }

    private fun handleAyahEnded() {
        val st = _uiState.value
        val cur = st.playingAyahNumberInSurah ?: return
        val rStart = st.repeatStartAyah
        val rEnd = st.repeatEndAyah
        if (rStart != null && rEnd != null) {
            if (cur < rEnd) {
                playAyah(cur + 1)
                return
            } else {
                val rem = st.repeatRemaining
                if (rem == -1 || rem > 1) {
                    val nextRem = if (rem == -1) -1 else rem - 1
                    _uiState.update { it.copy(repeatRemaining = nextRem) }
                    playAyah(rStart)
                    return
                } else {
                    _uiState.update { it.copy(repeatStartAyah = null, repeatEndAyah = null, repeatCountTarget = 1, repeatRemaining = 1) }
                }
            }
        }
        playNextAyah()
    }

    fun stopAudio() {
        player.stop()
        _uiState.update { it.copy(isPlaying = false, playingAyahNumberInSurah = null) }
    }

    fun updateSettings(transform: (QuranProSettings) -> QuranProSettings) {
        val next = transform(_uiState.value.settings)
        val old = _uiState.value.settings
        QuranProStore.saveSettings(appCtx, next)
        _uiState.update { it.copy(settings = next) }
        val active = _uiState.value.activeSurah
        if (active != null && (next.mealEdition != old.mealEdition || next.reciter != old.reciter)) {
            openSurah(active.meta.number, _uiState.value.lastRead.ayahNumber)
        }
    }

    fun addOrUpdateBookmark(ayah: AyahItem, folder: String, note: String) {
        val surah = _uiState.value.activeSurah ?: return
        val id = "${surah.meta.number}_${ayah.numberInSurah}"
        val bm = ProBookmark(
            id = id,
            surahNumber = surah.meta.number,
            surahName = surah.meta.turkishName,
            ayahNumber = ayah.numberInSurah,
            page = ayah.page,
            arabicText = ayah.text,
            mealText = ayah.mealText,
            folder = folder,
            note = note
        )
        val list = (_uiState.value.bookmarks.filterNot { it.id == id } + bm).sortedByDescending { it.createdAtMs }
        QuranProStore.saveBookmarks(appCtx, list)
        _uiState.update { it.copy(bookmarks = list) }
    }

    fun removeBookmark(id: String) {
        val list = _uiState.value.bookmarks.filterNot { it.id == id }
        QuranProStore.saveBookmarks(appCtx, list)
        _uiState.update { it.copy(bookmarks = list) }
    }

    fun addOrUpdateMarker(title: String, ayah: AyahItem) {
        val surah = _uiState.value.activeSurah ?: return
        val id = title.lowercase(Locale("tr", "TR")).replace(" ", "_")
        val marker = ReadingMarker(id, title, surah.meta.number, surah.meta.turkishName, ayah.numberInSurah, ayah.page)
        val list = _uiState.value.markers.filterNot { it.id == id } + marker
        QuranProStore.saveMarkers(appCtx, list)
        _uiState.update { it.copy(markers = list) }
    }

    fun toggleHatimPage(page: Int) {
        val h = _uiState.value.hatim
        val set = h.readPages.toMutableSet()
        val added = if (page in set) { set.remove(page); false } else { set.add(page); true }
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val streak = if (h.lastReadDate.isBlank() || h.lastReadDate == todayStr) h.streakDays else h.streakDays + 1
        val todayCount = if (h.lastReadDate == todayStr) (h.todayPagesRead + if (added) 1 else 0) else 1
        val next = h.copy(
            readPages = set.sorted(),
            lastReadDate = todayStr,
            streakDays = streak,
            todayPagesRead = todayCount
        )
        QuranProStore.saveHatim(appCtx, next)
        _uiState.update { it.copy(hatim = next) }
    }

    fun toggleHatimJuz(juz: Int) {
        val h = _uiState.value.hatim
        val set = h.readJuzs.toMutableSet()
        if (juz in set) set.remove(juz) else set.add(juz)
        val next = h.copy(readJuzs = set.sorted())
        QuranProStore.saveHatim(appCtx, next)
        _uiState.update { it.copy(hatim = next) }
    }

    fun updateHatimGoal(title: String, dailyPages: Int) {
        val next = _uiState.value.hatim.copy(title = title, dailyTargetPages = dailyPages.coerceIn(1, 100))
        QuranProStore.saveHatim(appCtx, next)
        _uiState.update { it.copy(hatim = next) }
    }

    fun search(query: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSearching = true) }
            val hits = QuranProRepository.search(appCtx, query, _uiState.value.settings.mealEdition)
            _uiState.update { it.copy(searchResults = hits, isSearching = false) }
        }
    }

    fun shareVisualAyahCard(ayah: AyahItem, surahName: String, templateIdx: Int) {
        viewModelScope.launch {
            val uri = withContext(Dispatchers.IO) {
                val w = 1080
                val h = 1350
                val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bmp)
                val palettes = listOf(
                    intArrayOf(0xFF0B2E22.toInt(), 0xFF061A13.toInt(), 0xFFE9B83F.toInt()),
                    intArrayOf(0xFF0B1628.toInt(), 0xFF152642.toInt(), 0xFFE9B83F.toInt()),
                    intArrayOf(0xFFFBF8F1.toInt(), 0xFFF2EAD8.toInt(), 0xFF1B5E20.toInt()),
                    intArrayOf(0xFF2D1622.toInt(), 0xFF160B11.toInt(), 0xFFF5C85B.toInt())
                )
                val pal = palettes[templateIdx.coerceIn(0, palettes.lastIndex)]
                val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(0f, 0f, 0f, h.toFloat(), pal[0], pal[1], Shader.TileMode.CLAMP)
                }
                canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

                // Decorative Islamic border frame
                val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 6f
                    color = pal[2]
                }
                canvas.drawRoundRect(RectF(44f, 44f, w - 44f, h - 44f), 42f, 42f, borderPaint)
                borderPaint.strokeWidth = 2f
                canvas.drawRoundRect(RectF(62f, 62f, w - 62f, h - 62f), 32f, 32f, borderPaint)

                val isLight = templateIdx == 2
                val primaryColor = if (isLight) 0xFF1B2420.toInt() else 0xFFFFFFFF.toInt()
                val accentColor = pal[2]

                val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accentColor
                    textSize = 40f
                    isFakeBoldText = true
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText("$surahName Sûresi • ${ayah.numberInSurah}. Ayet", w / 2f, 145f, titlePaint)

                val arPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = primaryColor
                    textSize = 54f
                }
                val arLayout = StaticLayout.Builder.obtain(ayah.text, 0, ayah.text.length, arPaint, w - 180)
                    .setAlignment(Layout.Alignment.ALIGN_CENTER)
                    .setLineSpacing(16f, 1.15f)
                    .build()
                canvas.save()
                canvas.translate(90f, 220f)
                arLayout.draw(canvas)
                canvas.restore()

                val mealPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = primaryColor
                    textSize = 36f
                }
                val mealLayout = StaticLayout.Builder.obtain(ayah.mealText, 0, ayah.mealText.length, mealPaint, w - 180)
                    .setAlignment(Layout.Alignment.ALIGN_CENTER)
                    .setLineSpacing(12f, 1.1f)
                    .build()
                val mealTop = (260f + arLayout.height).coerceAtMost(820f)
                canvas.save()
                canvas.translate(90f, mealTop)
                mealLayout.draw(canvas)
                canvas.restore()

                val footPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accentColor
                    textSize = 28f
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText("Müstakim Kur'ân-ı Kerîm", w / 2f, h - 90f, footPaint)

                val outFile = File(appCtx.cacheDir, "ayet_kart_${System.currentTimeMillis()}.png")
                FileOutputStream(outFile).use { bmp.compress(Bitmap.CompressFormat.PNG, 95, it) }
                FileProvider.getUriForFile(appCtx, "${appCtx.packageName}.fileprovider", outFile)
            }
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            appCtx.startActivity(Intent.createChooser(intent, "Ayet Kartını Paylaş").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    override fun onCleared() {
        super.onCleared()
        player.release()
    }
}
