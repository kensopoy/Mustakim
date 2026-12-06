package com.haydinamaza.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.haydinamaza.app.data.TurkishCities
import com.haydinamaza.app.model.City
import com.haydinamaza.app.ui.theme.LocalHaydiColors

@Composable
fun ScreenBackground(content: @Composable BoxScope.() -> Unit) {
    val c = LocalHaydiColors.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(c.bgTop, c.bgBottom))
            ),
        content = content
    )
}

@Composable
fun GoldCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val c = LocalHaydiColors.current
    val shape = RoundedCornerShape(16.dp)
    val baseMod = modifier
        .clip(shape)
        .background(c.cardBg)
        .border(
            BorderStroke(
                1.dp,
                Brush.linearGradient(listOf(c.goldBorder, c.goldBorder.copy(alpha = 0.25f), c.goldBorder))
            ),
            shape
        )
    val finalMod = if (onClick != null) baseMod.clickable(onClick = onClick) else baseMod
    Column(
        modifier = finalMod.padding(14.dp),
        content = content
    )
}

@Composable
fun GoldSweepCanvas(modifier: Modifier = Modifier) {
    val c = LocalHaydiColors.current
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sweep = Path().apply {
            moveTo(0f, h * 0.25f)
            cubicTo(w * 0.28f, h * 0.95f, w * 0.72f, h * 0.95f, w, h * 0.25f)
        }
        drawPath(
            path = sweep,
            brush = Brush.horizontalGradient(
                listOf(Color.Transparent, c.goldLight.copy(alpha = 0.85f), c.gold, c.goldLight.copy(alpha = 0.85f), Color.Transparent)
            ),
            style = Stroke(width = 3.5f, cap = StrokeCap.Round)
        )
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(c.gold.copy(alpha = 0.20f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.9f),
                radius = w * 0.52f
            )
        )
    }
}

@Composable
fun MosqueSilhouetteCanvas(modifier: Modifier = Modifier) {
    val c = LocalHaydiColors.current
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Horizon warm glow
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    c.gold.copy(alpha = if (c.isDark) 0.28f else 0.16f),
                    Color.Transparent
                ),
                center = Offset(w * 0.5f, h * 0.92f),
                radius = w * 0.52f
            )
        )

        // Crescent moon
        val moonCenter = Offset(w * 0.5f, h * 0.24f)
        drawCircle(color = c.goldLight, radius = h * 0.12f, center = moonCenter)
        drawCircle(
            color = c.bgTop,
            radius = h * 0.105f,
            center = Offset(moonCenter.x + h * 0.045f, moonCenter.y - h * 0.02f)
        )

        val silhouette = if (c.isDark) Color(0xFF0A1628) else Color(0xFF2B3A52)
        val goldHighlight = c.gold.copy(alpha = 0.85f)

        // Central dome
        val domePath = Path().apply {
            moveTo(w * 0.36f, h)
            lineTo(w * 0.36f, h * 0.72f)
            cubicTo(w * 0.36f, h * 0.45f, w * 0.64f, h * 0.45f, w * 0.64f, h * 0.72f)
            lineTo(w * 0.64f, h)
            close()
        }
        drawPath(domePath, color = silhouette)

        // Side domes
        drawArc(
            color = silhouette,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(w * 0.28f, h * 0.66f),
            size = Size(w * 0.14f, h * 0.36f)
        )
        drawArc(
            color = silhouette,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(w * 0.58f, h * 0.66f),
            size = Size(w * 0.14f, h * 0.36f)
        )

        // 4 slender minarets
        val minaretXs = listOf(w * 0.24f, w * 0.32f, w * 0.68f, w * 0.76f)
        val minaretTops = listOf(h * 0.36f, h * 0.44f, h * 0.44f, h * 0.36f)
        minaretXs.zip(minaretTops).forEach { (mx, top) ->
            drawRect(
                color = goldHighlight.copy(alpha = 0.7f),
                topLeft = Offset(mx - 3f, top),
                size = Size(6f, h - top)
            )
            // Spire
            val spire = Path().apply {
                moveTo(mx, top - 14f)
                lineTo(mx - 4.5f, top)
                lineTo(mx + 4.5f, top)
                close()
            }
            drawPath(spire, color = goldHighlight)
        }

        // Lit mosque windows
        for (i in -2..2) {
            drawRoundRect(
                color = goldHighlight,
                topLeft = Offset(w * 0.5f + i * 16f - 3f, h * 0.78f),
                size = Size(6f, 11f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f)
            )
        }
    }
}

@Composable
fun BrandTitleHeader(
    title: String,
    showBack: Boolean = false,
    onBack: (() -> Unit)? = null,
    trailing: @Composable RowScope.() -> Unit = {}
) {
    val c = LocalHaydiColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showBack && onBack != null) {
            IconButton(onClick = onBack, modifier = Modifier.size(42.dp)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Geri",
                    tint = c.textPrimary
                )
            }
            Spacer(Modifier.width(4.dp))
        }

        Icon(
            imageVector = Icons.Filled.Mosque,
            contentDescription = null,
            tint = c.gold,
            modifier = Modifier.size(28.dp)
        )
        Spacer(Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = c.textPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                fontStyle = FontStyle.Italic,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Box(
                modifier = Modifier
                    .width(96.dp)
                    .height(2.5.dp)
                    .background(
                        Brush.horizontalGradient(listOf(c.gold, c.goldLight, Color.Transparent)),
                        RoundedCornerShape(2.dp)
                    )
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = trailing
        )
    }
}

@Composable
fun CircularIconAction(
    icon: ImageVector,
    contentDescription: String,
    badge: Boolean = false,
    onClick: () -> Unit
) {
    val c = LocalHaydiColors.current
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(c.cardBg)
            .border(1.dp, c.goldBorder, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDescription, tint = c.gold, modifier = Modifier.size(20.dp))
        if (badge) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(c.goldLight)
            )
        }
    }
}

@Composable
fun CityPickerDialog(
    currentCity: String,
    onDismiss: () -> Unit,
    onSelectCityDistrict: (City, String) -> Unit,
    onUseGps: () -> Unit
) {
    val c = LocalHaydiColors.current
    var selectedTab by remember { mutableStateOf("tr") }
    var selectedProvince by remember { mutableStateOf<City?>(null) }
    var selectedWorldCountry by remember { mutableStateOf<com.haydinamaza.app.data.WorldCountry?>(null) }
    var query by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 540.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(c.cardBg)
                .border(1.dp, c.goldBorder, RoundedCornerShape(20.dp))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (selectedProvince != null || selectedWorldCountry != null) {
                    IconButton(
                        onClick = {
                            selectedProvince = null
                            selectedWorldCountry = null
                            query = ""
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = c.gold)
                    }
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    text = when {
                        selectedProvince != null -> "${selectedProvince!!.name} — İlçe"
                        selectedWorldCountry != null -> "${selectedWorldCountry!!.flag} ${selectedWorldCountry!!.name}"
                        selectedTab == "world" -> "Dünya Ülkeleri & Kıble"
                        else -> "İl Seçimi (81 İl)"
                    },
                    color = c.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            }
            Spacer(Modifier.height(10.dp))

            if (selectedProvince == null && selectedWorldCountry == null) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("tr" to "🇹🇷 Türkiye (81 İl)", "world" to "🌍 Diğer Ülkeler").forEach { (code, lbl) ->
                        val sel = selectedTab == code
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (sel) c.gold else c.cardElevated)
                                .border(1.dp, if (sel) c.gold else c.goldBorder, RoundedCornerShape(10.dp))
                                .clickable {
                                    selectedTab = code
                                    query = ""
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(lbl, color = if (sel) c.onGold else c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))

                OutlinedButton(
                    onClick = {
                        onUseGps()
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, c.gold),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = c.gold)
                ) {
                    Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Otomatik Konum (GPS) Kullan")
                }
                Spacer(Modifier.height(10.dp))
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = {
                    Text(
                        when {
                            selectedProvince != null -> "İlçe ara veya yaz..."
                            selectedWorldCountry != null -> "Şehir ara..."
                            selectedTab == "world" -> "Ülke veya şehir ara..."
                            else -> "İl ara..."
                        },
                        color = c.textSecondary
                    )
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = c.gold,
                    unfocusedBorderColor = c.goldBorder,
                    focusedTextColor = c.textPrimary,
                    unfocusedTextColor = c.textPrimary
                )
            )

            Spacer(Modifier.height(8.dp))

            if (selectedWorldCountry != null) {
                val wc = selectedWorldCountry!!
                val wCities = remember(wc, query) {
                    if (query.isBlank()) wc.cities else wc.cities.filter { it.name.contains(query, ignoreCase = true) }
                }
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(wCities, key = { it.name }) { wCity ->
                        val qiblaDeg = remember(wCity) {
                            com.haydinamaza.app.domain.QiblaCalculator.calculateQiblaBearing(wCity.latitude, wCity.longitude).toInt()
                        }
                        val isSel = currentCity.equals(wCity.name, ignoreCase = true)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSel) c.gold.copy(alpha = 0.16f) else Color.Transparent)
                                .clickable {
                                    onSelectCityDistrict(wCity, "")
                                    onDismiss()
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(wCity.name, color = if (isSel) c.gold else c.textPrimary, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium)
                                Text("Kıble Açısı: $qiblaDeg°", color = c.textSecondary, fontSize = 11.5.sp)
                            }
                            if (isSel) Icon(Icons.Filled.Check, contentDescription = null, tint = c.gold, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            } else if (selectedProvince == null && selectedTab == "world") {
                val q = query.trim()
                val matchingCountries = remember(q) {
                    if (q.isBlank()) com.haydinamaza.app.data.WorldCities.countries
                    else com.haydinamaza.app.data.WorldCities.countries.filter { country ->
                        country.name.contains(q, ignoreCase = true) || country.cities.any { it.name.contains(q, ignoreCase = true) }
                    }
                }
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(matchingCountries, key = { it.code }) { country ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    selectedWorldCountry = country
                                    query = ""
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${country.flag}  ${country.name}", color = c.textPrimary, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Text("${country.cities.size} şehir", color = c.textSecondary, fontSize = 12.sp)
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = c.gold, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            } else if (selectedProvince == null) {
                val filteredCities = remember(query) {
                    val byCountry = TurkishCities.all.filter { it.plateCode < 100 }
                    if (query.isBlank()) byCountry
                    else byCountry.filter { it.name.contains(query, ignoreCase = true) }
                }
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(filteredCities, key = { it.plateCode }) { city ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    selectedProvince = city
                                    query = ""
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${city.plateCode.toString().padStart(2, '0')} - ${city.name}",
                                color = c.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = c.gold, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            } else {
                val prov = selectedProvince!!
                val districts = remember(prov, query) {
                    val base = com.haydinamaza.app.data.DistrictCatalog.districtsFor(prov.name)
                    if (query.isBlank()) base
                    else base.filter { it.contains(query, ignoreCase = true) }
                }
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(districts) { district ->
                        val label = "$district, ${prov.name}"
                        val isSelected = currentCity.equals(label, ignoreCase = true)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) c.gold.copy(alpha = 0.16f) else Color.Transparent)
                                .clickable {
                                    onSelectCityDistrict(prov, district)
                                    onDismiss()
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = district,
                                color = if (isSelected) c.gold else c.textPrimary,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.weight(1f)
                            )
                            if (isSelected) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = c.gold, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    if (query.isNotBlank() && districts.none { it.equals(query.trim(), ignoreCase = true) }) {
                        item {
                            OutlinedButton(
                                onClick = {
                                    onSelectCityDistrict(prov, query.trim())
                                    onDismiss()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp),
                                border = BorderStroke(1.dp, c.gold)
                            ) {
                                Text("\"${query.trim()}, ${prov.name}\" olarak seç", color = c.gold)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                Text("Kapat", color = c.gold)
            }
        }
    }
}
