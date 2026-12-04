package com.haydinamaza.app.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.haydinamaza.app.data.AppPreferencesRepository
import com.haydinamaza.app.model.AppSoundQuickMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class RingerModeSyncReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != AudioManager.RINGER_MODE_CHANGED_ACTION) return
        val appCtx = context.applicationContext
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                syncFromSystemRinger(appCtx)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        suspend fun syncFromSystemRinger(context: Context) {
            val appCtx = context.applicationContext
            val am = appCtx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val targetMode = when (am.ringerMode) {
                AudioManager.RINGER_MODE_SILENT -> {
                    AlertSilenceManager.silenceAll(appCtx)
                    AppSoundQuickMode.SILENT_ALL
                }
                AudioManager.RINGER_MODE_VIBRATE -> {
                    AlertSilenceManager.silenceAll(appCtx)
                    AppSoundQuickMode.VIBRATE_ONLY
                }
                else -> AppSoundQuickMode.NORMAL
            }
            AppPreferencesRepository(appCtx).setAppSoundQuickMode(targetMode)
        }

        fun vibrateAlert(context: Context) {
            runCatching {
                val pattern = longArrayOf(0, 350, 200, 350)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                    vm.defaultVibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
                } else {
                    @Suppress("DEPRECATION")
                    val vib = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        vib.vibrate(VibrationEffect.createWaveform(pattern, -1))
                    } else {
                        @Suppress("DEPRECATION")
                        vib.vibrate(pattern, -1)
                    }
                }
            }
        }
    }
}
