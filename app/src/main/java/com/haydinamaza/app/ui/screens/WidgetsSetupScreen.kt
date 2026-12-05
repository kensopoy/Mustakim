package com.haydinamaza.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddToHomeScreen
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import com.haydinamaza.app.R
import com.haydinamaza.app.model.AppPreferences
import com.haydinamaza.app.model.PrayerName
import com.haydinamaza.app.model.WidgetNotificationStyle
import androidx.compose.foundation.clickable
import com.haydinamaza.app.ui.components.BrandTitleHeader
import com.haydinamaza.app.ui.components.GoldCard
import com.haydinamaza.app.ui.components.ScreenBackground
import com.haydinamaza.app.ui.theme.LocalHaydiColors
import com.haydinamaza.app.viewmodel.HomeUiState
import com.haydinamaza.app.widget.WidgetType
import com.haydinamaza.app.widget.WidgetUpdater

@Composable
fun WidgetsSetupScreen(
    prefs: AppPreferences,
    homeState: HomeUiState,
    onSetWidgetOpacity: (Float) -> Unit = {},
    onToggleOngoingPrayerNotif: (Boolean) -> Unit = {},
    onSelectStyle: (WidgetNotificationStyle) -> Unit = {},
    onBack: () -> Unit
) {
    val c = LocalHaydiColors.current
    val context = LocalContext.current

    val totalMin = ((homeState.nextPrayer.remainingMillis + 59_999L) / 60_000L).coerceAtLeast(1L)
    val h = totalMin / 60L
    val m = totalMin % 60L
    val shortRem = when {
        h > 0 && m > 0 -> "${h}s ${m}dk"
        h > 0 -> "$h saat"
        else -> "$m dk"
    }
    val spokenName = if (homeState.nextPrayer.prayer.displayName.contains("Namazı", true)) {
        homeState.nextPrayer.prayer.displayName.replace("Namazı", "").trim()
    } else homeState.nextPrayer.prayer.displayName
    val targetLabel = if (homeState.nextPrayer.prayer == PrayerName.GUNES) "Güneşin doğmasına" else "$spokenName namazına"
    val longRem = when {
        h > 0 && m > 0 -> "$targetLabel $h saat $m dakika kaldı"
        h > 0 -> "$targetLabel $h saat kaldı"
        else -> "$targetLabel $m dakika kaldı"
    }
    val hhmm = String.format("%02d : %02d", h, m)

    ScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            BrandTitleHeader(title = "Widget Araçları", showBack = true, onBack = onBack)

            Text(
                text = "4x6, 4x7 ve 5x9 ekran düzenlerine otomatik uyum sağlayan 3 widget seçeneği:",
                color = c.textSecondary,
                fontSize = 12.5.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            Spacer(Modifier.height(8.dp))

            GoldCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Text(
                    text = "Widget Opaklığı (Saydamlık): %${(prefs.widgetOpacity * 100).roundToInt()}",
                    color = c.gold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Kaydırdıkça aşağıdaki tüm widget önizlemelerinde saydamlık anlık olarak görünür.",
                    color = c.textSecondary,
                    fontSize = 11.5.sp
                )
                Slider(
                    value = prefs.widgetOpacity,
                    onValueChange = onSetWidgetOpacity,
                    valueRange = 0.15f..1.0f,
                    colors = SliderDefaults.colors(thumbColor = c.gold, activeTrackColor = c.gold)
                )
            }


            Spacer(Modifier.height(10.dp))

            GoldCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Kilit Ekranı & Sürekli Vakit Bildirimi", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Widget'lar kilit ekranı uyumludur (destekleyen cihazlarda kilit ekranına da eklenebilir) ve arka planda dakika dakika güncellenir. Ayrıca aşağıdaki seçenekle kilit ekranı bildiriminde 6 vakti sürekli gösterebilirsiniz.",
                            color = c.textSecondary,
                            fontSize = 11.5.sp
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Switch(
                        checked = prefs.ongoingPrayerNotificationEnabled,
                        onCheckedChange = onToggleOngoingPrayerNotif,
                        colors = SwitchDefaults.colors(checkedThumbColor = c.onGold, checkedTrackColor = c.gold)
                    )
                }
            }


            Spacer(Modifier.height(10.dp))

            GoldCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Text("Ortak Widget & Bildirim Stili", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Seçtiğiniz tasarım hem ana ekran/kilit ekranı widgetlarına hem de bildirim panelindeki sürekli vakitlere uygulanır.",
                    color = c.textSecondary,
                    fontSize = 11.5.sp
                )
                Spacer(Modifier.height(8.dp))
                var styleMenuOpen by remember { mutableStateOf(false) }
                val curStyle = prefs.widgetNotificationStyle
                fun swatchFor(st: WidgetNotificationStyle): Color = when (st) {
                    WidgetNotificationStyle.DARK_GOLD -> Color(0xFF0B1A30)
                    WidgetNotificationStyle.LIGHT_MATERIAL -> Color(0xFFEDF6FA)
                    WidgetNotificationStyle.EMERALD -> Color(0xFF0D3326)
                    WidgetNotificationStyle.AMOLED_BLACK -> Color(0xFF000000)
                    WidgetNotificationStyle.GLASS_GREEN_PILL -> Color(0xFF1E293B)
                    WidgetNotificationStyle.KLASIK_KREM -> Color(0xFFF7F1E3)
                    WidgetNotificationStyle.OSMANLI_BORDO -> Color(0xFF4A0E1E)
                    WidgetNotificationStyle.DERIN_TURKUAZ -> Color(0xFF0D4A57)
                    WidgetNotificationStyle.GECE_ALTIN_CERCEVE -> Color(0xFF081326)
                    WidgetNotificationStyle.SEFFAF_MINIMAL_BUZ -> Color(0xFF334155)
                }
                Box(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.cardElevated)
                            .border(1.2.dp, c.gold, RoundedCornerShape(12.dp))
                            .clickable { styleMenuOpen = true }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(swatchFor(curStyle))
                                .border(1.dp, c.gold, CircleShape)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(curStyle.label, color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(curStyle.description, color = c.textSecondary, fontSize = 11.sp, maxLines = 1)
                        }
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = "Stil Seç", tint = c.gold)
                    }
                    DropdownMenu(
                        expanded = styleMenuOpen,
                        onDismissRequest = { styleMenuOpen = false },
                        modifier = Modifier.background(c.cardBg)
                    ) {
                        WidgetNotificationStyle.entries.forEach { st ->
                            val selected = st == curStyle
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(swatchFor(st))
                                                .border(1.dp, c.goldBorder, CircleShape)
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = st.label,
                                                color = if (selected) c.gold else c.textPrimary,
                                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                fontSize = 13.sp
                                            )
                                            Text(st.description, color = c.textSecondary, fontSize = 10.5.sp)
                                        }
                                        if (selected) {
                                            Spacer(Modifier.width(8.dp))
                                            Icon(Icons.Filled.Check, contentDescription = null, tint = c.gold, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                },
                                onClick = {
                                    onSelectStyle(st)
                                    styleMenuOpen = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // 1. İkon Süre Widget'ı
            GoldCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Text("1. İkon Süre Widget'ı", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(Modifier.height(4.dp))
                Text("Uygulama ikonu boyutunda durur; sıradaki vakti ve kalan süreyi gösterir.", color = c.textSecondary, fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                Text("Önizleme:", color = c.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF1E3A5F), Color(0xFF2D1B4E), Color(0xFF0F292E))))
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .size(102.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(c.cardElevated.copy(alpha = prefs.widgetOpacity))
                            .border(1.5.dp, c.gold, RoundedCornerShape(22.dp))
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {

                        Text(homeState.nextPrayer.prayer.shortName, color = c.goldLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("$shortRem kaldı", color = c.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                    }
                }

                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (!WidgetUpdater.requestPinWidget(context, WidgetType.COMPACT)) {
                            Toast.makeText(context, "Ana ekrana basılı tutup Widget menüsünden 'Müstakim (İkon Süre)' seçin.", Toast.LENGTH_LONG).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold)
                ) {
                    Icon(Icons.Filled.AddToHomeScreen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("İkon Süre Widget'ını Ekle", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(14.dp))

            // 2. Geniş Yatay Widget
            GoldCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Text("2. Geniş Yatay Widget", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(Modifier.height(4.dp))
                Text("Genişliği esnek; şehir, kalan süre ve tüm vakitleri yatay şeritte gösterir.", color = c.textSecondary, fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                Text("Önizleme:", color = c.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(c.cardElevated.copy(alpha = prefs.widgetOpacity))
                        .border(1.5.dp, c.gold, RoundedCornerShape(18.dp))
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {

                        Column(modifier = Modifier.weight(1f)) {
                            Text(prefs.cityName, color = c.textSecondary, fontSize = 11.sp)
                            Text(longRem, color = c.goldLight, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "İmsak ${homeState.todayTimes.imsak.formatted} • Güneş ${homeState.todayTimes.gunes.formatted} • Öğle ${homeState.todayTimes.ogle.formatted} • İkindi ${homeState.todayTimes.ikindi.formatted} • Akşam ${homeState.todayTimes.aksam.formatted} • Yatsı ${homeState.todayTimes.yatsi.formatted}",
                        color = c.textSecondary,
                        fontSize = 10.5.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (!WidgetUpdater.requestPinWidget(context, WidgetType.WIDE)) {
                            Toast.makeText(context, "Ana ekrana basılı tutup Widget menüsünden 'Müstakim (Geniş Vakitler)' seçin.", Toast.LENGTH_LONG).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold)
                ) {
                    Icon(Icons.Filled.AddToHomeScreen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Geniş Yatay Widget'ı Ekle", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(14.dp))

            // 3. Dikey Vakit Listesi Widget'ı (1001735683.jpg referansı)
            GoldCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Text("3. Dikey Vakit Listesi Widget'ı", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(Modifier.height(4.dp))
                Text("Dikey kart düzeninde tüm vakitleri, aktif vakit vurgusunu ve kalan süreyi gösterir.", color = c.textSecondary, fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                Text("Önizleme:", color = c.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF1E3A5F), Color(0xFF2D1B4E), Color(0xFF0F292E))))
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .width(196.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(c.cardElevated.copy(alpha = prefs.widgetOpacity))
                            .border(1.5.dp, c.gold, RoundedCornerShape(18.dp))
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(prefs.cityName, color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
                        Spacer(Modifier.height(6.dp))
                        homeState.todayTimes.allItems.forEach { item ->
                            val active = item.prayer == homeState.currentPrayer
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 1.5.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (active) c.gold.copy(alpha = 0.25f) else Color.Transparent)
                                    .then(if (active) Modifier.border(1.dp, c.gold, RoundedCornerShape(6.dp)) else Modifier)
                                    .padding(horizontal = 6.dp, vertical = 3.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = item.prayer.shortName,
                                    color = if (active) c.goldLight else c.textPrimary,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = item.formatted,
                                    color = if (active) c.goldLight else c.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(hhmm, color = c.gold, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    }
                }

                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (!WidgetUpdater.requestPinWidget(context, WidgetType.VERTICAL)) {
                            Toast.makeText(context, "Ana ekrana basılı tutup Widget menüsünden 'Müstakim (Dikey Vakit Listesi)' seçin.", Toast.LENGTH_LONG).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold)
                ) {
                    Icon(Icons.Filled.AddToHomeScreen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Dikey Vakit Listesi Widget'ını Ekle", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
