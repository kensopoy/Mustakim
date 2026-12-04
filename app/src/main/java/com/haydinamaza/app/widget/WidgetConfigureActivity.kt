package com.haydinamaza.app.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.haydinamaza.app.data.AppPreferencesRepository
import com.haydinamaza.app.ui.components.GoldCard
import com.haydinamaza.app.ui.components.ScreenBackground
import com.haydinamaza.app.ui.theme.HaydiNamazaTheme
import com.haydinamaza.app.ui.theme.LocalHaydiColors
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.math.roundToInt

class WidgetConfigureActivity : ComponentActivity() {

    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setResult(RESULT_CANCELED)

        appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val sp = getSharedPreferences("haydi_widget_prefs", Context.MODE_PRIVATE)
        val globalPrefs = runBlocking { AppPreferencesRepository(applicationContext).preferencesFlow.first() }
        val initialOpacity = if (sp.contains("opacity_$appWidgetId")) {
            sp.getFloat("opacity_$appWidgetId", globalPrefs.widgetOpacity)
        } else {
            globalPrefs.widgetOpacity
        }
        val initialFontScale = if (sp.contains("font_scale_$appWidgetId")) {
            sp.getFloat("font_scale_$appWidgetId", globalPrefs.widgetFontScale)
        } else {
            globalPrefs.widgetFontScale
        }

        setContent {
            val c = LocalHaydiColors.current
            var opacity by remember { mutableFloatStateOf(initialOpacity.coerceIn(0.15f, 1.0f)) }
            var fontScale by remember { mutableFloatStateOf(initialFontScale.coerceIn(0.80f, 1.50f)) }

            HaydiNamazaTheme(themeMode = globalPrefs.themeMode, accentColorHex = globalPrefs.accentColorHex) {
                ScreenBackground {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Widget Görünüm & Yazı Ayarı",
                                color = c.gold,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Bu widget'ın arka plan saydamlığını ve yazı büyüklüğünü kutuya uyumlu şekilde ayarlayın.",
                                color = c.textSecondary,
                                fontSize = 12.5.sp
                            )
                            Spacer(Modifier.height(14.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Brush.linearGradient(listOf(Color(0xFF1E3A5F), Color(0xFF2D1B4E), Color(0xFF0F292E))))
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(c.cardElevated.copy(alpha = opacity))
                                        .border(1.2.dp, c.gold, RoundedCornerShape(14.dp))
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = globalPrefs.cityName,
                                            color = c.textPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = (13.sp * fontScale)
                                        )
                                        Text(
                                            text = "Öğle • 42 dk",
                                            color = c.goldLight,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = (12.sp * fontScale)
                                        )
                                    }
                                    Text(
                                        text = "12:53",
                                        color = c.gold,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = (16.sp * fontScale)
                                    )
                                }
                            }

                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = "Yazı Büyütme: %${(fontScale * 100).roundToInt()}",
                                color = c.gold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Slider(
                                value = fontScale,
                                onValueChange = { fontScale = it },
                                valueRange = 0.80f..1.50f,
                                colors = SliderDefaults.colors(thumbColor = c.gold, activeTrackColor = c.gold)
                            )

                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Opaklık: %${(opacity * 100).roundToInt()}",
                                color = c.gold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Slider(
                                value = opacity,
                                onValueChange = { opacity = it },
                                valueRange = 0.15f..1.0f,
                                colors = SliderDefaults.colors(thumbColor = c.gold, activeTrackColor = c.gold)
                            )

                            Spacer(Modifier.height(12.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = { finish() },
                                    modifier = Modifier.weight(1f),
                                    border = BorderStroke(1.dp, c.goldBorder)
                                ) {
                                    Text("İptal", color = c.textPrimary)
                                }
                                Button(
                                    onClick = {
                                        sp.edit()
                                            .putFloat("opacity_$appWidgetId", opacity)
                                            .putFloat("font_scale_$appWidgetId", fontScale)
                                            .apply()
                                        WidgetUpdater.updateAll(applicationContext)
                                        val result = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                                        setResult(RESULT_OK, result)
                                        finish()
                                    },
                                    modifier = Modifier.weight(1.4f),
                                    colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold)
                                ) {
                                    Text("Kaydet", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
