package com.haydinamaza.app.service

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.database.ContentObserver
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.lang.ref.WeakReference

class AlertSilenceReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        AlertSilenceManager.silenceAll(context.applicationContext)
    }
}

object AlertSilenceManager {
    private val _isPlayingFlow = MutableStateFlow(false)
    val isPlayingFlow: StateFlow<Boolean> = _isPlayingFlow

    @Volatile
    var isSilenced: Boolean = false
        private set

    private var activeAdhanPlayer: WeakReference<AdhanAudioPlayer>? = null
    private var activeMediaPlayer: WeakReference<MediaPlayer>? = null
    private var activeAnnouncer: WeakReference<VoiceCountdownAnnouncer>? = null
    private var activeNotificationId: Int? = null

    private var screenReceiver: BroadcastReceiver? = null
    private var volumeObserver: ContentObserver? = null
    private var appContextRef: Context? = null

    private var lastMusicVol = -1
    private var lastRingVol = -1
    private var lastAlarmVol = -1
    private var lastNotifVol = -1

    fun createSilencePendingIntent(context: Context, requestCode: Int = 9901): PendingIntent {
        val intent = Intent(context, AlertSilenceReceiver::class.java)
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    @Synchronized
    fun beginSession(
        context: Context,
        notificationId: Int? = null,
        adhanPlayer: AdhanAudioPlayer? = null,
        mediaPlayer: MediaPlayer? = null,
        announcer: VoiceCountdownAnnouncer? = null
    ) {
        val appCtx = context.applicationContext
        appContextRef = appCtx
        isSilenced = false
        _isPlayingFlow.value = true
        activeNotificationId = notificationId
        if (adhanPlayer != null) activeAdhanPlayer = WeakReference(adhanPlayer)
        if (mediaPlayer != null) activeMediaPlayer = WeakReference(mediaPlayer)
        if (announcer != null) activeAnnouncer = WeakReference(announcer)

        registerHardwareListeners(appCtx)
    }

    @Synchronized
    fun endSession() {
        _isPlayingFlow.value = false
        activeAdhanPlayer = null
        activeMediaPlayer = null
        activeAnnouncer = null
        unregisterHardwareListeners()
    }

    @Synchronized
    fun silenceAll(context: Context? = null) {
        isSilenced = true
        _isPlayingFlow.value = false

        runCatching { activeAdhanPlayer?.get()?.stop() }
        runCatching {
            activeMediaPlayer?.get()?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        }
        runCatching { activeAnnouncer?.get()?.shutdown() }

        val ctx = context?.applicationContext ?: appContextRef
        val notifId = activeNotificationId
        if (ctx != null && notifId != null) {
            runCatching { NotificationManagerCompat.from(ctx).cancel(notifId) }
        }

        activeAdhanPlayer = null
        activeMediaPlayer = null
        activeAnnouncer = null
        activeNotificationId = null
        unregisterHardwareListeners()
    }

    private fun registerHardwareListeners(appCtx: Context) {
        unregisterHardwareListeners()

        // 1. Power tuşu (Ekran kapandığında anında sustur)
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: Intent) {
                if (intent.action == Intent.ACTION_SCREEN_OFF || intent.action == "android.media.VOLUME_CHANGED_ACTION") {
                    silenceAll(appCtx)
                }
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction("android.media.VOLUME_CHANGED_ACTION")
        }
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                appCtx.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
            } else {
                appCtx.registerReceiver(receiver, filter)
            }
            screenReceiver = receiver
        }

        // 2. Ses kısma / açma tuşları (kilit ekranında bile ses değişimini yakalar)
        val am = appCtx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        lastMusicVol = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        lastRingVol = am.getStreamVolume(AudioManager.STREAM_RING)
        lastAlarmVol = am.getStreamVolume(AudioManager.STREAM_ALARM)
        lastNotifVol = am.getStreamVolume(AudioManager.STREAM_NOTIFICATION)

        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                val curMusic = am.getStreamVolume(AudioManager.STREAM_MUSIC)
                val curRing = am.getStreamVolume(AudioManager.STREAM_RING)
                val curAlarm = am.getStreamVolume(AudioManager.STREAM_ALARM)
                val curNotif = am.getStreamVolume(AudioManager.STREAM_NOTIFICATION)
                if (curMusic != lastMusicVol || curRing != lastRingVol || curAlarm != lastAlarmVol || curNotif != lastNotifVol) {
                    silenceAll(appCtx)
                }
            }
        }
        runCatching {
            appCtx.contentResolver.registerContentObserver(Settings.System.CONTENT_URI, true, observer)
            volumeObserver = observer
        }
    }

    private fun unregisterHardwareListeners() {
        val ctx = appContextRef
        if (ctx != null && screenReceiver != null) {
            runCatching { ctx.unregisterReceiver(screenReceiver) }
        }
        screenReceiver = null
        if (ctx != null && volumeObserver != null) {
            runCatching { ctx.contentResolver.unregisterContentObserver(volumeObserver!!) }
        }
        volumeObserver = null
    }
}
