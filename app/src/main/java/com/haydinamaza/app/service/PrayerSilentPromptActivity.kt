package com.haydinamaza.app.service

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material3.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.haydinamaza.app.data.AppPreferencesRepository
import com.haydinamaza.app.model.AppPreferences
import com.haydinamaza.app.model.AppSoundQuickMode
import com.haydinamaza.app.ui.theme.HaydiNamazaTheme
import com.haydinamaza.app.ui.theme.LocalHaydiColors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SilentActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val minutes = intent.getIntExtra("minutes", 30)
        val appCtx = context.applicationContext
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                PrayerSilentHelper.applyTemporarySilent(appCtx, minutes)
            } finally {
                pending.finish()
            }
        }
    }
}

class SilentRestoreReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val appCtx = context.applicationContext
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                PrayerSilentHelper.restoreFromTemporarySilent(appCtx)
            } finally {
                pending.finish()
            }
        }
    }
}

object PrayerSilentHelper {
    private const val PREF_NAME = "haydi_temp_silent"
    private const val KEY_PREV_RINGER = "prev_ringer"
    private const val KEY_CHANGED_SYSTEM = "changed_system"

    fun createActionPendingIntent(context: Context, minutes: Int, reqCode: Int): PendingIntent {
        val intent = Intent(context, SilentActionReceiver::class.java).apply {
            putExtra("minutes", minutes)
        }
        return PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    suspend fun applyTemporarySilent(context: Context, minutes: Int) {
        val appCtx = context.applicationContext
        AlertSilenceManager.silenceAll(appCtx)
        AppPreferencesRepository(appCtx).setAppSoundQuickMode(AppSoundQuickMode.SILENT_ALL)

        // Yalnızca Mustakim uygulaması geçici olarak sessize alınır; telefonun sistem zil moduna dokunulmaz.

        val alarmManager = appCtx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val restorePi = PendingIntent.getBroadcast(
            appCtx,
            9950,
            Intent(appCtx, SilentRestoreReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val triggerAt = System.currentTimeMillis() + minutes * 60_000L
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, restorePi)
            } else {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, restorePi)
            }
        }
    }

    suspend fun restoreFromTemporarySilent(context: Context) {
        val appCtx = context.applicationContext
        AppPreferencesRepository(appCtx).setAppSoundQuickMode(AppSoundQuickMode.NORMAL)
        // Yalnızca uygulama sesi normale döndürülür.
    }
}

class PrayerSilentPromptActivity : ComponentActivity() {
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN ||
            keyCode == KeyEvent.KEYCODE_VOLUME_UP ||
            keyCode == KeyEvent.KEYCODE_POWER ||
            keyCode == KeyEvent.KEYCODE_BACK
        ) {
            AlertSilenceManager.silenceAll(this)
            finish()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }

        val prayerName = intent.getStringExtra("prayer_name") ?: "Namaz"
        val isReminder = intent.getBooleanExtra("is_reminder", false)
        val remMin = intent.getIntExtra("rem_min", 5)

        val repo = AppPreferencesRepository(applicationContext)

        setContent {
            val prefs by repo.preferencesFlow.collectAsState(initial = AppPreferences())
            HaydiNamazaTheme(
                themeMode = prefs.themeMode,
                fontScale = prefs.uiFontScale,
                highContrast = prefs.highContrastEnabled,
                accentColorHex = prefs.accentColorHex
            ) {
                val c = LocalHaydiColors.current
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.68f))
                        .clickable { AlertSilenceManager.silenceAll(this@PrayerSilentPromptActivity); finish() }
                        .padding(horizontal = 22.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(c.cardBg)
                            .border(1.5.dp, c.gold, RoundedCornerShape(24.dp))
                            .clickable(enabled = false) {}
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(c.gold.copy(alpha = 0.18f))
                                .border(1.2.dp, c.goldBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.NotificationsOff, contentDescription = null, tint = c.gold, modifier = Modifier.size(28.dp))
                        }

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = if (isReminder) "$prayerName Vaktine $remMin Dk Kaldı" else "$prayerName Vakti Girdi",
                            color = c.gold,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(6.dp))

                        Text(
                            text = "Uygulamayı geçici olarak sessize almak ister misiniz?",
                            color = c.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )

                        Spacer(Modifier.height(16.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    CoroutineScope(Dispatchers.IO).launch {
                                        PrayerSilentHelper.applyTemporarySilent(applicationContext, 30)
                                    }
                                    Toast.makeText(this@PrayerSilentPromptActivity, "30 dakika sessize alındı", Toast.LENGTH_SHORT).show()
                                    finish()
                                },
                                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("30 dk Sessiz", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, maxLines = 1, softWrap = false)
                            }

                            Button(
                                onClick = {
                                    CoroutineScope(Dispatchers.IO).launch {
                                        PrayerSilentHelper.applyTemporarySilent(applicationContext, 60)
                                    }
                                    Toast.makeText(this@PrayerSilentPromptActivity, "1 saat sessize alındı", Toast.LENGTH_SHORT).show()
                                    finish()
                                },
                                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981), contentColor = Color.White),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Filled.VolumeOff, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("1 Saat Sessiz", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, maxLines = 1, softWrap = false)
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        OutlinedButton(
                            onClick = {
                                AlertSilenceManager.silenceAll(applicationContext)
                                finish()
                            },
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 44.dp),
                            border = BorderStroke(1.dp, c.goldBorder),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = null, tint = c.textSecondary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Hayır, Sadece Uyarıyı Kapat", color = c.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }

                        Spacer(Modifier.height(6.dp))

                        TextButton(
                            onClick = {
                                AlertSilenceManager.setSilentPromptHidden(applicationContext, true)
                                AlertSilenceManager.silenceAll(applicationContext)
                                finish()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "Bu uyarıyı bana bir daha gösterme",
                                color = c.textSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}
