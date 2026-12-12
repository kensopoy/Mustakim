package com.haydinamaza.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.annotation.DrawableRes
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.haydinamaza.app.R
import com.haydinamaza.app.model.AppPreferences
import com.haydinamaza.app.model.AppSection
import com.haydinamaza.app.model.AppSoundQuickMode
import java.util.Calendar
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import com.haydinamaza.app.model.City
import com.haydinamaza.app.model.PrayerName
import com.haydinamaza.app.ui.components.*
import com.haydinamaza.app.ui.theme.LocalHaydiColors
import com.haydinamaza.app.viewmodel.HomeUiState

@Composable
fun HomeScreen(
    state: HomeUiState,
    prefs: AppPreferences,
    onSelectCityDistrict: (City, String) -> Unit,
    onRequestGps: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPrayerTimes: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenZikir: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenZikirmatik: () -> Unit,
    onOpenWomen: () -> Unit = {},
    onOpenQuran: () -> Unit = {},
    hasAvailableUpdate: Boolean = false,
    onClickUpdateIcon: () -> Unit = {},
    onDismissUpdateBanner: () -> Unit = {},
    onMarkQuranReadToday: () -> Unit = {},
    onSetQuickSoundMode: (AppSoundQuickMode) -> Unit = {},
    flashFridayCard: Boolean = false,
    onConsumedFridayFlash: () -> Unit = {}
) {
    val c = LocalHaydiColors.current
    val s = com.haydinamaza.app.model.AppStrings.forLang(prefs.appLanguage)
    val context = LocalContext.current
    var showCityPicker by remember { mutableStateOf(false) }
    var showUpdateSettingsHint by remember { mutableStateOf(false) }
    LaunchedEffect(showUpdateSettingsHint) {
        if (showUpdateSettingsHint) {
            kotlinx.coroutines.delay(5000L)
            showUpdateSettingsHint = false
        }
    }
    var showFridayDialog by remember { mutableStateOf(false) }
    val isFriday = remember(state.todayTimes.aksam.timestampMillis) {
        val nowMs = System.currentTimeMillis()
        val dow = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        (dow == Calendar.THURSDAY && nowMs >= state.todayTimes.aksam.timestampMillis) ||
            (dow == Calendar.FRIDAY && nowMs < state.todayTimes.aksam.timestampMillis)
    }

    if (showFridayDialog) {
        FridaySunnahDialog(onDismiss = { showFridayDialog = false })
    }

    if (showCityPicker) {
        CityPickerDialog(
            currentCity = prefs.cityName,
            onDismiss = { showCityPicker = false },
            onSelectCityDistrict = onSelectCityDistrict,
            onUseGps = onRequestGps
        )
    }

    ScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 12.dp)
        ) {
            // 1. Üst Başlık: Yuvarlak Logo + Mustakim + Bildirim & Ayarlar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_tevhid_sunnet),
                    contentDescription = "Tevhid ve Sünnet Logosu",
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .border(1.2.dp, c.gold, CircleShape)
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Mustakim",
                        color = c.textPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontStyle = FontStyle.Italic,
                        maxLines = 1
                    )
                    Box(
                        modifier = Modifier
                            .width(104.dp)
                            .height(2.dp)
                            .background(Brush.horizontalGradient(listOf(c.gold, c.goldLight, Color.Transparent)))
                    )
                }
                var showQuickSoundMenu by remember { mutableStateOf(false) }
                Box {
                    val modeColor = when (prefs.appSoundQuickMode) {
                        AppSoundQuickMode.NORMAL -> c.gold
                        AppSoundQuickMode.VIBRATE_ONLY -> Color(0xFFF59E0B)
                        AppSoundQuickMode.SILENT_ALL -> Color(0xFFEF4444)
                    }
                    val modeIcon = when (prefs.appSoundQuickMode) {
                        AppSoundQuickMode.NORMAL -> Icons.Filled.VolumeUp
                        AppSoundQuickMode.VIBRATE_ONLY -> Icons.Filled.Vibration
                        AppSoundQuickMode.SILENT_ALL -> Icons.Filled.NotificationsOff
                    }
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(modeColor.copy(alpha = 0.16f))
                            .border(1.2.dp, modeColor, CircleShape)
                            .clickable { showQuickSoundMenu = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(modeIcon, contentDescription = prefs.appSoundQuickMode.label, tint = modeColor, modifier = Modifier.size(20.dp))
                    }
                    DropdownMenu(expanded = showQuickSoundMenu, onDismissRequest = { showQuickSoundMenu = false }) {
                        AppSoundQuickMode.entries.forEach { m ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = (if (prefs.appSoundQuickMode == m) "✓ " else "") + m.label,
                                        fontWeight = if (prefs.appSoundQuickMode == m) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    onSetQuickSoundMode(m)
                                    showQuickSoundMenu = false
                                    Toast.makeText(context, m.label, Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.width(6.dp))
                CircularIconAction(
                    icon = Icons.Filled.Notifications,
                    contentDescription = "Bildirimler",
                    badge = prefs.masterNotificationsEnabled && prefs.appSoundQuickMode != AppSoundQuickMode.SILENT_ALL,
                    onClick = onOpenNotifications
                )
                Spacer(Modifier.width(6.dp))
                CircularIconAction(
                    icon = Icons.Filled.Settings,
                    contentDescription = "Ayarlar",
                    onClick = onOpenSettings
                )
            }

            // 2. Şehir/İlçe & Tarihler
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .clip(RoundedCornerShape(20.dp))
                        .background(c.cardBg)
                        .border(1.dp, c.goldBorder, RoundedCornerShape(20.dp))
                        .clickable { showCityPicker = true }
                        .padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = c.gold, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = prefs.cityName,
                        color = c.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = c.textSecondary, modifier = Modifier.size(15.dp))
                }

                Spacer(Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = state.hijriDate,
                        color = c.textPrimary,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = state.gregorianDate,
                        color = c.textSecondary,
                        fontSize = 10.5.sp
                    )
                }
            }

            if (hasAvailableUpdate) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF2B1215))
                        .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.70f), RoundedCornerShape(10.dp))
                        .clickable(onClick = onClickUpdateIcon)
                        .padding(start = 14.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.ErrorOutline, contentDescription = "Güncelle", tint = Color(0xFFF87171), modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Güncelleme Geldi! | Hayırlı Olsun!",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            onDismissUpdateBanner()
                            showUpdateSettingsHint = true
                        },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Kapat", tint = Color(0xFFF87171), modifier = Modifier.size(18.dp))
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            val upcomingRelToast = remember(state.hijriDate) { com.haydinamaza.app.domain.DateUtils.getUpcomingReligiousToast() }
            var dismissedRelToast by remember(upcomingRelToast?.day?.title) { mutableStateOf(false) }
            if (upcomingRelToast != null && !dismissedRelToast) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0E261B))
                        .border(1.dp, c.gold.copy(alpha = 0.75f), RoundedCornerShape(10.dp))
                        .clickable { onOpenCalendar() }
                        .padding(start = 14.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = c.gold, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Yaklaşan Dini Gün: ${upcomingRelToast.day.title} (${upcomingRelToast.daysLeft} Gün Kaldı)",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${upcomingRelToast.day.hijriDate} • ${upcomingRelToast.day.gregorianDate}",
                            color = c.goldLight,
                            fontSize = 11.5.sp
                        )
                    }
                    IconButton(
                        onClick = { dismissedRelToast = true },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Kapat", tint = c.gold, modifier = Modifier.size(18.dp))
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
            if (showUpdateSettingsHint) {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0E261B))
                        .border(1.dp, Color(0xFF22C55E).copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.CheckCircleOutline, contentDescription = null, tint = Color(0xFF4ADE80), modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Ayarlardan Güncelleme Yapabilirsiniz",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(Modifier.height(10.dp))
            }

            // 4. Sıradaki Namaz & Geri Sayım Hero Kartı (Referans 1001738350.png stili: Koyu lacivert + altın kenar + alt altın ışık yayı)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.verticalGradient(listOf(c.cardElevated, c.cardBg)))
                    .border(1.3.dp, c.gold, RoundedCornerShape(18.dp))
            ) {
                GoldSweepCanvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .align(Alignment.BottomCenter)
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 13.dp, horizontal = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Sıradaki: ",
                            color = c.textPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "${s.prayerLabel(state.nextPrayer.prayer)} (${state.nextPrayer.formattedTime})",
                            color = c.gold,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Schedule, contentDescription = null, tint = c.gold, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = state.countdownText,
                            color = c.textPrimary,
                            fontSize = 31.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp
                        )
                    }
                }
            }


            // 5. Günün Namaz Vakitleri (Sıradaki vakitte sol altın şerit, aktif vakitte belirgin altın alt zemin)
            GoldCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenPrayerTimes),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(painterResource(id = R.drawable.ic_salah_adhan), contentDescription = null, tint = c.gold, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Günün Namaz Vakitleri",
                        color = c.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = c.gold, modifier = Modifier.size(20.dp))
                }

                Spacer(Modifier.height(6.dp))

                state.todayTimes.allItems.forEach { item ->
                    val isCurrentActive = item.prayer == state.currentPrayer
                    val isNext = item.prayer == state.nextPrayer.prayer
                    val notifOn = prefs.isPrayerNotificationEnabled(item.prayer)
                    val rowShape = RoundedCornerShape(11.dp)

                    val rowBg = when {
                        isCurrentActive -> c.gold.copy(alpha = if (c.isDark) 0.24f else 0.20f)
                        isNext -> c.cardElevated
                        else -> Color.Transparent
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 1.5.dp)
                            .clip(rowShape)
                            .background(rowBg)
                            .then(
                                if (isCurrentActive) Modifier.border(BorderStroke(1.2.dp, c.gold), rowShape)
                                else Modifier
                            )
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val prayerIconRes = when (item.prayer) {
                            PrayerName.IMSAK -> R.drawable.ic_salah_fajr
                            PrayerName.GUNES -> R.drawable.ic_salah_duha
                            PrayerName.OGLE -> R.drawable.ic_salah_dhuhr
                            PrayerName.IKINDI -> R.drawable.ic_salah_asr
                            PrayerName.AKSAM -> R.drawable.ic_salah_maghrib
                            PrayerName.YATSI -> R.drawable.ic_salah_isha
                        }
                        if (isNext && !isCurrentActive) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(16.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(c.gold)
                            )
                            Spacer(Modifier.width(6.dp))
                        }
                        Icon(
                            painter = painterResource(id = prayerIconRes),
                            contentDescription = null,
                            tint = if (isCurrentActive || isNext) c.gold else c.textSecondary,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(8.dp))

                        Text(
                            text = if (isCurrentActive) "${item.prayer.displayName} (Şu An)" else item.prayer.displayName,
                            color = if (isCurrentActive) c.goldLight else c.textPrimary,
                            fontWeight = if (isCurrentActive || isNext) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 14.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = item.formatted,
                            color = if (isCurrentActive) c.goldLight else c.textPrimary,
                            fontWeight = if (isCurrentActive) FontWeight.ExtraBold else FontWeight.SemiBold,
                            fontSize = 14.5.sp
                        )
                        Spacer(Modifier.width(10.dp))
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = if (notifOn) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsOff,
                                contentDescription = "${item.prayer.displayName} bildirimi",
                                tint = if (notifOn) c.gold else c.textSecondary.copy(alpha = 0.45f),
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }


            if (isFriday) {
                var flashAlpha by remember { mutableFloatStateOf(0f) }
                LaunchedEffect(flashFridayCard) {
                    if (flashFridayCard) {
                        repeat(4) {
                            flashAlpha = 0.55f
                            kotlinx.coroutines.delay(260)
                            flashAlpha = 0.08f
                            kotlinx.coroutines.delay(260)
                        }
                        flashAlpha = 0f
                        onConsumedFridayFlash()
                    }
                }
                Spacer(Modifier.height(9.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(c.gold.copy(alpha = (0.16f + flashAlpha).coerceAtMost(0.85f)))
                        .border(if (flashAlpha > 0.1f) 2.2.dp else 1.4.dp, c.gold, RoundedCornerShape(16.dp))
                        .clickable { showFridayDialog = true }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(c.gold.copy(alpha = 0.22f))
                            .border(1.2.dp, c.gold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.EventAvailable, contentDescription = null, tint = c.gold, modifier = Modifier.size(21.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CUMA GÜNÜ SÜNNETLERİ",
                            color = c.gold,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "Gusül, Kehf Sûresi, salavat, icabet saati ve 11 sahih amel",
                            color = c.textPrimary,
                            fontSize = 11.5.sp
                        )
                    }
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = c.gold)
                }
            }

            Spacer(Modifier.height(9.dp))

            // 6. Kısayollar: Kıble | Kadınlar İçin | Zikirmatik | Dini Takvim
            val shortcutItems = buildList {
                if (AppSection.QURAN.key in prefs.enabledSections) add(Triple(R.drawable.ic_islamic_book, "Kur'ân-ı Kerîm", onOpenQuran))
                if (AppSection.QIBLA.key in prefs.enabledSections) add(Triple(R.drawable.ic_salah_qibla, "Kıble", onOpenQibla))
                if (AppSection.WOMEN.key in prefs.enabledSections) add(Triple(R.drawable.ic_salah_dua_book, "Kadınlar İçin", onOpenWomen))
                if (AppSection.ZIKIR.key in prefs.enabledSections) add(Triple(R.drawable.ic_salah_tasbih, "Zikirmatik", onOpenZikirmatik))
                if (AppSection.LIBRARY.key in prefs.enabledSections) add(Triple(R.drawable.ic_salah_dua_book, "Kitaplık", onOpenLibrary))
                if (AppSection.CALENDAR.key in prefs.enabledSections) add(Triple(R.drawable.ic_salah_calendar, "Dini Takvim", onOpenCalendar))
            }
            if (shortcutItems.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    shortcutItems.chunked(3).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { (iconRes, label, action) ->
                                ShortcutTile(iconRes, label, Modifier.weight(1f), action)
                            }
                            repeat(3 - rowItems.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShortcutTile(
    @DrawableRes iconRes: Int,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val c = LocalHaydiColors.current
    val context = LocalContext.current
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = modifier
            .height(78.dp)
            .clip(shape)
            .background(c.cardBg)
            .border(1.dp, c.goldBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(painterResource(id = iconRes), contentDescription = label, tint = c.gold, modifier = Modifier.size(25.dp))
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            color = c.textPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 2,
            lineHeight = 13.sp,
            overflow = TextOverflow.Ellipsis
        )
    }
}
