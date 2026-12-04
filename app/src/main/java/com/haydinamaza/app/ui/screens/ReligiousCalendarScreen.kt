package com.haydinamaza.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.haydinamaza.app.domain.DateUtils
import com.haydinamaza.app.ui.components.BrandTitleHeader
import com.haydinamaza.app.ui.components.GoldCard
import com.haydinamaza.app.ui.components.ScreenBackground
import com.haydinamaza.app.ui.theme.LocalHaydiColors

@Composable
fun ReligiousCalendarScreen(onBack: () -> Unit) {
    val c = LocalHaydiColors.current
    val now = remember { System.currentTimeMillis() }
    val todayGregorian = remember(now) { DateUtils.formatGregorian(now) }
    val todayHijri = remember(now) { DateUtils.formatHijri(now) }
    val upcomingDays = remember { DateUtils.getUpcomingReligiousDays() }

    ScreenBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            BrandTitleHeader(
                title = "Dini Takvim",
                showBack = true,
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    GoldCard(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(c.gold.copy(alpha = 0.16f))
                                    .border(1.dp, c.goldBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = c.gold, modifier = Modifier.size(24.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Bugünün Tarihi", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                Text(todayHijri, color = c.textPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                                Text(todayGregorian, color = c.textSecondary, fontSize = 12.5.sp)
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Yaklaşan Önemli Dini Günler",
                        color = c.gold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                items(upcomingDays) { day ->
                    val shape = RoundedCornerShape(16.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(c.cardBg)
                            .border(1.dp, c.goldBorder, shape)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(c.gold.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.EventAvailable, contentDescription = null, tint = c.gold, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(day.title, color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                            Text(day.hijriDate, color = c.gold, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
                            Text(day.gregorianDate, color = c.textSecondary, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
