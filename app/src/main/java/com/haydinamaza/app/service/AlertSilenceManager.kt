package com.haydinamaza.app.service

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.database.ContentObserver
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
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
import kotlin.math.abs

class AlertSilenceReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        AlertSilenceManager.silenceAll(context.applicationContext)
    }
}

object AlertSilenceManager {
    private const val PREF_NAME = "mustakim_silence_state"
    private const val KEY_SILENCED_AT_MS = "silenced_at_ms"
    private const val KEY_HIDE_SILENT_PROMPT = "hide_silent_prompt"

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
    private var accelListener: SensorEventListener? = null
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

    fun isSilentPromptHidden(context: Context): Boolean {
        return context.applicationContext
            .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_HIDE_SILENT_PROMPT, false)
    }

    fun setSilentPromptHidden(context: Context, hidden: Boolean) {
        context.applicationContext
            .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_HIDE_SILENT_PROMPT, hidden)
            .apply()
    }

    fun shouldSuppressAlert(context: Context, isReminder: Boolean): Boolean {
        val sp = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val silencedAt = sp.getLong(KEY_SILENCED_AT_MS, 0L)
        if (silencedAt <= 0L) return false
        val elapsedMs = System.currentTimeMillis() - silencedAt
        if (elapsedMs >= 90_000L) {
            sp.edit().putLong(KEY_SILENCED_AT_MS, 0L).apply()
            return false
        }
        return true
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
        if (ctx != null) {
            ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit()
                .putLong(KEY_SILENCED_AT_MS, System.currentTimeMillis())
                .apply()
            val notifId = activeNotificationId
            if (notifId != null) {
                runCatching { NotificationManagerCompat.from(ctx).cancel(notifId) }
            }
        }

        activeAdhanPlayer = null
        activeMediaPlayer = null
        activeAnnouncer = null
        activeNotificationId = null
        unregisterHardwareListeners()
    }

    private fun registerHardwareListeners(appCtx: Context) {
        unregisterHardwareListeners()

        // 1. Power tuşu (Ekran kapanınca veya açılınca) & Ses tuşları
        val sessionOpenedAt = android.os.SystemClock.elapsedRealtime()
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: Intent) {
                val act = intent.action
                if (act == Intent.ACTION_SCREEN_OFF || act == Intent.ACTION_SCREEN_ON || act == "android.media.VOLUME_CHANGED_ACTION") {
                    if (android.os.SystemClock.elapsedRealtime() - sessionOpenedAt > 250L) {
                        silenceAll(appCtx)
                    }
                }
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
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

        // 2. Ses seviyesi değişim gözlemcisi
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

        // 3. Telefon ekranı aşağı çevrildiğinde (Face-Down Flip) susturma
        runCatching {
            val sm = appCtx.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            val accel = sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            if (sm != null && accel != null) {
                var sawNonFaceDown = false
                var faceDownCount = 0
                val listener = object : SensorEventListener {
                    override fun onSensorChanged(event: SensorEvent) {
                        val z = event.values.getOrNull(2) ?: return
                        if (z > -2.5f || abs(z) < 6.0f) {
                            sawNonFaceDown = true
                            faceDownCount = 0
                        } else if (sawNonFaceDown && z < -7.8f) {
                            faceDownCount++
                            if (faceDownCount >= 2) {
                                silenceAll(appCtx)
                            }
                        }
                    }
                    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
                }
                sm.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
                accelListener = listener
            }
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
        if (ctx != null && accelListener != null) {
            runCatching {
                val sm = ctx.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
                sm?.unregisterListener(accelListener)
            }
        }
        accelListener = null
    }
}
