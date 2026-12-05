package com.haydinamaza.app.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.haydinamaza.app.data.quranaudio.Moshaf
import com.haydinamaza.app.data.quranaudio.Reciter
import com.haydinamaza.app.ui.components.BrandTitleHeader
import com.haydinamaza.app.ui.components.GoldCard
import com.haydinamaza.app.ui.components.ScreenBackground
import com.haydinamaza.app.ui.theme.LocalHaydiColors
import com.haydinamaza.app.viewmodel.QuranAudioViewModel
import java.util.Locale

private fun formatMillis(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val h = totalSec / 3600L
    val m = (totalSec % 3600L) / 60L
    val s = totalSec % 60L
    return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, s)
    else String.format(Locale.US, "%02d:%02d", m, s)
}

@Composable
fun QuranAudioTestScreen(
    onBack: () -> Unit,
    vm: QuranAudioViewModel = viewModel()
) {
    val c = LocalHaydiColors.current
    val state by vm.uiState.collectAsState()

    var selectedReciter by remember { mutableStateOf<Reciter?>(null) }
    var selectedMoshaf by remember { mutableStateOf<Moshaf?>(null) }
    var reciterQuery by remember { mutableStateOf("") }
    var selectedLetter by remember { mutableStateOf("Tümü") }
    var surahQuery by remember { mutableStateOf("") }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {}

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    BackHandler(enabled = selectedReciter != null) {
        selectedReciter = null
        selectedMoshaf = null
    }

    ScreenBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            BrandTitleHeader(
                title = selectedReciter?.name ?: "Kur'an-ı Kerim Dinle",
                showBack = true,
                onBack = {
                    if (selectedReciter != null) {
                        selectedReciter = null
                        selectedMoshaf = null
                    } else onBack()
                }
            )

            Box(modifier = Modifier.weight(1f)) {
                if (state.isLoading && state.reciters.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = c.gold)
                    }
                } else if (selectedReciter == null) {
                    val letters = remember(state.reciters) {
                        listOf("Tümü") + state.reciters.mapNotNull { it.letter.takeIf { l -> l.isNotBlank() } }.distinct().sorted()
                    }
                    val filteredReciters = remember(state.reciters, reciterQuery, selectedLetter) {
                        val q = reciterQuery.trim().lowercase(Locale("tr", "TR"))
                        state.reciters.filter { r ->
                            (selectedLetter == "Tümü" || r.letter == selectedLetter) &&
                                (q.isEmpty() || r.name.lowercase(Locale("tr", "TR")).contains(q))
                        }
                    }

                    Column(modifier = Modifier.fillMaxSize()) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                            OutlinedTextField(
                                value = reciterQuery,
                                onValueChange = { reciterQuery = it },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                placeholder = { Text("Kâri ara (${state.reciters.size} kâri)...", color = c.textSecondary, fontSize = 13.sp) },
                                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = c.gold) },
                                trailingIcon = {
                                    if (reciterQuery.isNotEmpty()) {
                                        IconButton(onClick = { reciterQuery = "" }) {
                                            Icon(Icons.Filled.Close, contentDescription = null, tint = c.textSecondary)
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(14.dp)
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                letters.forEach { l ->
                                    val act = selectedLetter == l
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (act) c.gold else c.cardBg)
                                            .border(1.dp, if (act) c.gold else c.goldBorder, RoundedCornerShape(10.dp))
                                            .clickable { selectedLetter = l }
                                            .padding(horizontal = 10.dp, vertical = 5.dp)
                                    ) {
                                        Text(l, color = if (act) c.onGold else c.textPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(filteredReciters, key = { it.id }) { reciter ->
                                val shape = RoundedCornerShape(14.dp)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(shape)
                                        .background(c.cardBg)
                                        .border(1.dp, c.goldBorder.copy(alpha = 0.5f), shape)
                                        .clickable {
                                            selectedReciter = reciter
                                            selectedMoshaf = reciter.moshafs.firstOrNull()
                                            surahQuery = ""
                                        }
                                        .padding(horizontal = 12.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(c.gold.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.RecordVoiceOver, contentDescription = null, tint = c.gold, modifier = Modifier.size(20.dp))
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(reciter.name, color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                                        Text(
                                            text = "${reciter.moshafs.size} Kıraat • ${reciter.moshafs.firstOrNull()?.surahIds?.size ?: 0} Sure",
                                            color = c.textSecondary,
                                            fontSize = 11.5.sp
                                        )
                                    }
                                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = c.gold)
                                }
                            }
                        }
                    }
                } else {
                    val reciter = selectedReciter!!
                    val moshaf = selectedMoshaf ?: reciter.moshafs.first()
                    val suwarMap = remember(state.suwar) { state.suwar.associateBy { it.id } }
                    val surahs = remember(moshaf, suwarMap, surahQuery) {
                        val q = surahQuery.trim().lowercase(Locale("tr", "TR"))
                        moshaf.surahIds.map { id ->
                            id to (suwarMap[id]?.name ?: "$id. Sure")
                        }.filter { (id, name) ->
                            q.isEmpty() || name.lowercase(Locale("tr", "TR")).contains(q) || id.toString() == q
                        }
                    }

                    Column(modifier = Modifier.fillMaxSize()) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                            if (reciter.moshafs.size > 1) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    reciter.moshafs.forEach { m ->
                                        val act = m.id == moshaf.id
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (act) c.gold else c.cardBg)
                                                .border(1.dp, if (act) c.gold else c.goldBorder, RoundedCornerShape(10.dp))
                                                .clickable { selectedMoshaf = m }
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text(m.name, color = if (act) c.onGold else c.textPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                            }
                            OutlinedTextField(
                                value = surahQuery,
                                onValueChange = { surahQuery = it },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                placeholder = { Text("Sure ara...", color = c.textSecondary, fontSize = 13.sp) },
                                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = c.gold) },
                                shape = RoundedCornerShape(14.dp)
                            )
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            items(surahs, key = { it.first }) { (id, name) ->
                                val isCurrent = state.currentSure.startsWith("$id.") && state.currentReciter == reciter.name
                                val shape = RoundedCornerShape(13.dp)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(shape)
                                        .background(if (isCurrent) c.gold.copy(alpha = 0.16f) else c.cardBg)
                                        .border(1.dp, if (isCurrent) c.gold else c.goldBorder.copy(alpha = 0.4f), shape)
                                        .clickable { vm.playSurah(reciter, moshaf, id) }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(c.gold.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("$id", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Text(name, color = c.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                    val dlKey = "${moshaf.id}_$id"
                                    val isDl = dlKey in state.downloadedKeys
                                    val isDlNow = state.downloadingKey == dlKey
                                    IconButton(onClick = { vm.downloadSurah(moshaf, id) }, modifier = Modifier.size(32.dp)) {
                                        if (isDlNow) {
                                            CircularProgressIndicator(color = c.gold, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                        } else {
                                            Icon(
                                                imageVector = if (isDl) Icons.Filled.DownloadDone else Icons.Filled.Download,
                                                contentDescription = "İndir",
                                                tint = if (isDl) Color(0xFF10B981) else c.textSecondary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = if (isCurrent && state.isPlaying) Icons.Filled.PauseCircle else Icons.Filled.PlayCircle,
                                        contentDescription = null,
                                        tint = c.gold,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Sabit Alt Oynatıcı Çubuğu
            if (state.currentSure.isNotBlank() || state.isBuffering || state.error != null) {
                Surface(color = c.cardBg, tonalElevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, c.goldBorder)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(state.currentSure, color = c.gold, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(state.currentReciter, color = c.textSecondary, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            val curKey = state.activeMoshaf?.let { "${it.id}_${state.activeSureNo}" } ?: ""
                            val curDownloaded = curKey in state.downloadedKeys
                            val curDownloading = state.downloadingKey == curKey && curKey.isNotBlank()
                            if (state.activeMoshaf != null && state.activeSureNo > 0) {
                                IconButton(onClick = { vm.downloadCurrentSurah() }, modifier = Modifier.size(30.dp)) {
                                    if (curDownloading) {
                                        CircularProgressIndicator(color = c.gold, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    } else {
                                        Icon(
                                            imageVector = if (curDownloaded) Icons.Filled.DownloadDone else Icons.Filled.Download,
                                            contentDescription = "İndir",
                                            tint = if (curDownloaded) Color(0xFF10B981) else c.gold,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "${formatMillis(state.positionMs)} / ${formatMillis(state.durationMs)}",
                                color = c.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                        if (state.isBuffering) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), color = c.gold)
                        }
                        state.error?.let { err ->
                            Text(err, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                        }
                        val dur = state.durationMs.coerceAtLeast(1L).toFloat()
                        Slider(
                            value = state.positionMs.toFloat().coerceIn(0f, dur),
                            onValueChange = { vm.seekTo(it.toLong()) },
                            valueRange = 0f..dur,
                            modifier = Modifier.height(26.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { vm.skipPrevious() }, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Filled.SkipPrevious, contentDescription = "Önceki", tint = c.gold)
                            }
                            IconButton(onClick = { vm.seekBack10s() }, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Filled.Replay10, contentDescription = "-10 sn", tint = c.textPrimary)
                            }
                            IconButton(onClick = { vm.togglePlayPause() }, modifier = Modifier.size(40.dp)) {
                                Icon(
                                    imageVector = if (state.isPlaying) Icons.Filled.PauseCircle else Icons.Filled.PlayCircle,
                                    contentDescription = "Oynat/Duraklat",
                                    tint = c.gold,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                            IconButton(onClick = { vm.seekForward10s() }, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Filled.Forward10, contentDescription = "+10 sn", tint = c.textPrimary)
                            }
                            IconButton(onClick = { vm.skipNext() }, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Filled.SkipNext, contentDescription = "Sonraki", tint = c.gold)
                            }
                            OutlinedButton(
                                onClick = {
                                    val speeds = listOf(1.0f, 1.25f, 1.5f, 2.0f)
                                    val next = speeds[(speeds.indexOf(state.playbackSpeed) + 1) % speeds.size]
                                    vm.setPlaybackSpeed(next)
                                },
                                border = BorderStroke(1.dp, c.goldBorder),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("${state.playbackSpeed}x", color = c.gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
