package com.haydinamaza.app.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.haydinamaza.app.ui.components.BrandTitleHeader
import com.haydinamaza.app.ui.components.GoldCard
import com.haydinamaza.app.ui.components.ScreenBackground
import com.haydinamaza.app.ui.theme.LocalHaydiColors
import com.haydinamaza.app.viewmodel.QuranAudioViewModel

@Composable
fun QuranAudioTestScreen(
    onBack: () -> Unit,
    vm: QuranAudioViewModel = viewModel()
) {
    val c = LocalHaydiColors.current
    val state by vm.uiState.collectAsState()

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {}

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    ScreenBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            BrandTitleHeader(title = "Kur'an Dinle (Motor Testi)", showBack = true, onBack = onBack)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GoldCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Kâri Sayısı: ${state.reciters.size} • Sure: ${state.suwar.size}", color = c.textSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { vm.playFirstReciterFirstSurah() },
                        enabled = !state.isLoading && state.reciters.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold)
                    ) {
                        Text("İlk Kâri • 1. Sureyi Çal", fontWeight = FontWeight.Bold)
                    }
                }

                GoldCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = state.currentSure.ifBlank { "Hazır" },
                        color = c.gold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = state.currentReciter.ifBlank { "Bir sure seçin" },
                        color = c.textSecondary,
                        fontSize = 13.sp
                    )

                    if (state.isBuffering) {
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = c.gold)
                    }

                    state.error?.let { err ->
                        Spacer(Modifier.height(6.dp))
                        Text(err, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }

                    Spacer(Modifier.height(8.dp))
                    val dur = state.durationMs.coerceAtLeast(1L).toFloat()
                    Slider(
                        value = state.positionMs.toFloat().coerceIn(0f, dur),
                        onValueChange = { vm.seekTo(it.toLong()) },
                        valueRange = 0f..dur
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { vm.skipPrevious() }) {
                            Icon(Icons.Filled.SkipPrevious, contentDescription = "Önceki", tint = c.gold)
                        }
                        IconButton(onClick = { vm.seekBack10s() }) {
                            Icon(Icons.Filled.Replay10, contentDescription = "-10 sn", tint = c.textPrimary)
                        }
                        IconButton(onClick = { vm.togglePlayPause() }) {
                            Icon(
                                imageVector = if (state.isPlaying) Icons.Filled.PauseCircle else Icons.Filled.PlayCircle,
                                contentDescription = "Oynat/Duraklat",
                                tint = c.gold,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                        IconButton(onClick = { vm.seekForward10s() }) {
                            Icon(Icons.Filled.Forward10, contentDescription = "+10 sn", tint = c.textPrimary)
                        }
                        IconButton(onClick = { vm.skipNext() }) {
                            Icon(Icons.Filled.SkipNext, contentDescription = "Sonraki", tint = c.gold)
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(1.0f, 1.25f, 1.5f, 2.0f).forEach { spd ->
                            OutlinedButton(
                                onClick = { vm.setPlaybackSpeed(spd) },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(vertical = 4.dp)
                            ) {
                                Text("${spd}x", fontSize = 11.5.sp, fontWeight = if (state.playbackSpeed == spd) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    }
                }
            }
        }
    }
}
