package com.haydinamaza.app.service

import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import java.util.Locale

object LocaleHelper {
    @Suppress("DEPRECATION")
    fun applyAppLocale(context: Context, langCode: String) {
        val code = if (langCode == "az") "az" else "tr"
        val locale = Locale(code)
        Locale.setDefault(locale)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            runCatching {
                val lm = context.getSystemService(LocaleManager::class.java)
                lm?.applicationLocales = LocaleList.forLanguageTags(code)
            }
        } else {
            runCatching {
                val res = context.resources
                val cfg = Configuration(res.configuration)
                cfg.setLocale(locale)
                res.updateConfiguration(cfg, res.displayMetrics)
            }
        }
    }

    fun wrapContext(base: Context, langCode: String): Context {
        val code = if (langCode == "az") "az" else "tr"
        val locale = Locale(code)
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        return base.createConfigurationContext(config)
    }
}
