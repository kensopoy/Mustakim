package com.haydinamaza.app.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.haydinamaza.app.data.AppPreferencesRepository
import com.haydinamaza.app.widget.WidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class WidgetMinuteTickReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val appCtx = context.applicationContext
                val prefs = AppPreferencesRepository(appCtx).preferencesFlow.first()
                WidgetUpdater.updateAll(appCtx)
                AdhanScheduler.updateOngoingPrayerNotification(appCtx, prefs)
                AdhanScheduler.scheduleNextMinuteTickIfNeeded(appCtx, prefs)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
