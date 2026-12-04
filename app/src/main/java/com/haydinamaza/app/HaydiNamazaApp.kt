package com.haydinamaza.app

import android.app.Application
import android.content.IntentFilter
import android.media.AudioManager
import android.os.Build
import com.haydinamaza.app.service.AdhanScheduler
import com.haydinamaza.app.service.RingerModeSyncReceiver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class HaydiNamazaApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AdhanScheduler.createNotificationChannels(this)
        CoroutineScope(Dispatchers.IO).launch {
            RingerModeSyncReceiver.syncFromSystemRinger(this@HaydiNamazaApp)
        }
        val filter = IntentFilter(AudioManager.RINGER_MODE_CHANGED_ACTION)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(RingerModeSyncReceiver(), filter, RECEIVER_EXPORTED)
        } else {
            registerReceiver(RingerModeSyncReceiver(), filter)
        }
    }
}
