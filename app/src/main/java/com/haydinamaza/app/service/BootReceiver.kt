package com.haydinamaza.app.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.haydinamaza.app.data.AppPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = AppPreferencesRepository(context.applicationContext)
                val prefs = repo.preferencesFlow.first()
                AdhanScheduler.rescheduleAll(context.applicationContext, prefs)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
