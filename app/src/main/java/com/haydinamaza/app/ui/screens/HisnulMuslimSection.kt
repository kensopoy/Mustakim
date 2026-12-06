package com.haydinamaza.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.haydinamaza.app.ui.components.GoldCard
import com.haydinamaza.app.ui.theme.LocalHaydiColors
import com.haydinamaza.app.ui.theme.QuranArabicFontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class HmCategory(
    val id: Int,
    val name: String,
    val duaCount: Int
)

data class HmDuaTitle(
    val globalId: Int,
    val categoryId: Int,
    val title: String,
    val tags: String
)

data class HmDuaSegment(
    val globalId: Int,
    val segmentId: Int,
    val top: String,
    val arabic: String,
    val transliteration: String,
    val translation: String,
    val bottom: String,
    val reference: String
)

data class HmDataset(
    val categories: List<HmCategory>,
    val duasByCat: Map<Int, List<HmDuaTitle>>,
    val allDuas: List<HmDuaTitle>,
    val segmentsByDua: Map<Int, List<HmDuaSegment>>
)

private suspend fun loadHisnulMuslim(context: Context): HmDataset = withContext(Dispatchers.IO) {
    val raw = context.assets.open("hisnul_muslim.json").bufferedReader().use { it.readText() }
    val root = JSONObject(raw)

    val duanamesArr = root.optJSONArray("duanames")
    val allDuas = ArrayList<HmDuaTitle>(duanamesArr?.length() ?: 0)
    if (duanamesArr != null) {
        for (i in 0 until duanamesArr.length()) {
            val o = duanamesArr.getJSONObject(i)
            val catId = o.optString("category", "0").toIntOrNull() ?: o.optInt("category", 0)
            val gid = o.optInt("dua_global_id", 0)
            val name = o.optString("duaname").ifBlank { o.optString("chapname") }
            val tags = o.optString("tags")
            if (gid > 0 && name.isNotBlank()) {
                allDuas.add(HmDuaTitle(gid, catId, name, tags))
            }
        }
    }
    val duasByCat = allDuas.groupBy { it.categoryId }

    val catsArr = root.optJSONArray("categories")
    val categories = ArrayList<HmCategory>(catsArr?.length() ?: 0)
    if (catsArr != null) {
        for (i in 0 until catsArr.length()) {
            val o = catsArr.getJSONObject(i)
            val id = o.optInt("id", 0)
            val name = o.optString("name")
            if (id > 0 && name.isNotBlank()) {
                categories.add(HmCategory(id, name, duasByCat[id]?.size ?: 0))
            }
        }
    }

    val detailsArr = root.optJSONArray("duadetails")
    val segMap = HashMap<Int, MutableList<HmDuaSegment>>()
    if (detailsArr != null) {
        for (i in 0 until detailsArr.length()) {
            val o = detailsArr.getJSONObject(i)
            val gid = o.optInt("dua_global_id", 0)
            val seg = HmDuaSegment(
                globalId = gid,
                segmentId = o.optInt("dua_segment_id", i + 1),
                top = o.optString("top").trim(),
                arabic = o.optString("arabic").trim(),
                transliteration = o.optString("transliteration").trim(),
                translation = o.optString("translations").trim(),
                bottom = o.optString("bottom").trim(),
                reference = o.optString("reference").ifBlank { o.optString("app_reference") }.trim()
            )
            segMap.getOrPut(gid) { mutableListOf() }.add(seg)
        }
    }

    HmDataset(
        categories = categories,
        duasByCat = duasByCat,
        allDuas = allDuas,
        segmentsByDua = segMap
    )
}

@Composable
fun HisnulMuslimBrowser(
    showArabic: Boolean,
    showLatin: Boolean,
    onBack: () -> Unit
) {
    val c = LocalHaydiColors.current
    val context = LocalContext.current

    var dataset by remember { mutableStateOf<HmDataset?>(null) }
    var selectedCat by remember { mutableStateOf<HmCategory?>(null) }
    var selectedDua by remember { mutableStateOf<HmDuaTitle?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        dataset = loadHisnulMuslim(context)
    }

    BackHandler {
        when {
            selectedDua != null -> selectedDua = null
            selectedCat != null -> selectedCat = null
            else -> onBack()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Üst başlık çubuğu
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    when {
                        selectedDua != null -> selectedDua = null
                        selectedCat != null -> selectedCat = null
                        else -> onBack()
                    }
                }
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = c.gold)
            }
            Spacer(Modifier.width(4.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = selectedDua?.title ?: selectedCat?.name ?: "Hisnü'l-Müslim (Dua ve Zikir)",
                    color = c.gold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = when {
                        selectedDua != null -> "Kur'ân ve Sünnet'ten Sahih Dualar"
                        selectedCat != null -> "${selectedCat!!.duaCount} dua başlığı"
                        else -> "15 kategori • 328 dua • Arapça, Okunuş ve Meal"
                    },
                    color = c.textSecondary,
                    fontSize = 11.5.sp
                )
            }
        }

        val data = dataset
        if (data == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = c.gold)
            }
            return@Column
        }

        if (selectedDua != null) {
            val segments = data.segmentsByDua[selectedDua!!.globalId].orEmpty()
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(segments) { seg ->
                    GoldCard(modifier = Modifier.fillMaxWidth()) {
                        if (seg.top.isNotBlank()) {
                            Text(seg.top, color = c.goldLight, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(8.dp))
                        }
                        if (showArabic && seg.arabic.isNotBlank()) {
                            Text(
                                text = seg.arabic,
                                color = c.textPrimary,
                                fontFamily = QuranArabicFontFamily,
                                fontSize = 23.sp,
                                lineHeight = 38.sp,
                                textAlign = TextAlign.End,
                                style = LocalTextStyle.current.copy(textDirection = TextDirection.Rtl),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(10.dp))
                        }
                        if (showLatin && seg.transliteration.isNotBlank()) {
                            Text(
                                text = "Okunuşu: ${seg.transliteration}",
                                color = c.gold,
                                fontSize = 13.5.sp,
                                lineHeight = 20.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(Modifier.height(6.dp))
                        }
                        if (seg.translation.isNotBlank()) {
                            Text(
                                text = seg.translation,
                                color = c.textPrimary,
                                fontSize = 13.5.sp,
                                lineHeight = 20.sp
                            )
                            Spacer(Modifier.height(6.dp))
                        }
                        val src = listOf(seg.bottom, seg.reference).filter { it.isNotBlank() }.joinToString(" • ")
                        if (src.isNotBlank()) {
                            Text(src, color = c.textSecondary, fontSize = 11.5.sp)
                            Spacer(Modifier.height(8.dp))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = {
                                    val fullText = buildString {
                                        append(selectedDua!!.title).append("\n\n")
                                        if (seg.arabic.isNotBlank()) append(seg.arabic).append("\n\n")
                                        if (seg.transliteration.isNotBlank()) append("Okunuşu: ").append(seg.transliteration).append("\n\n")
                                        if (seg.translation.isNotBlank()) append(seg.translation).append("\n")
                                        if (src.isNotBlank()) append("\nKaynak: ").append(src)
                                    }
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("HisnulMuslim", fullText))
                                    Toast.makeText(context, "Kopyalandı", Toast.LENGTH_SHORT).show()
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = c.gold, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Kopyala", color = c.gold, fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = {
                                    val fullText = buildString {
                                        append(selectedDua!!.title).append("\n\n")
                                        if (seg.arabic.isNotBlank()) append(seg.arabic).append("\n\n")
                                        if (seg.transliteration.isNotBlank()) append("Okunuşu: ").append(seg.transliteration).append("\n\n")
                                        if (seg.translation.isNotBlank()) append(seg.translation).append("\n")
                                        if (src.isNotBlank()) append("\nKaynak: ").append(src)
                                    }
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, fullText)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Duayı Paylaş"))
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, tint = c.gold, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Paylaş", color = c.gold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        } else {
            // Arama çubuğu
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Hisnü'l-Müslim içinde ara...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = c.gold) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Temizle", tint = c.textSecondary)
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = c.gold,
                    unfocusedBorderColor = c.goldBorder,
                    focusedTextColor = c.textPrimary,
                    unfocusedTextColor = c.textPrimary
                )
            )

            val q = searchQuery.trim().lowercase()
            if (q.isNotBlank()) {
                val filtered = remember(q, selectedCat, data) {
                    val pool = if (selectedCat != null) data.duasByCat[selectedCat!!.id].orEmpty() else data.allDuas
                    pool.filter { it.title.lowercase().contains(q) || it.tags.lowercase().contains(q) }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { it.globalId }) { dua ->
                        GoldCard(modifier = Modifier.fillMaxWidth(), onClick = { selectedDua = dua }) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.MenuBook, contentDescription = null, tint = c.gold, modifier = Modifier.size(19.dp))
                                Spacer(Modifier.width(10.dp))
                                Text(dua.title, color = c.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = c.gold)
                            }
                        }
                    }
                }
            } else if (selectedCat != null) {
                val list = data.duasByCat[selectedCat!!.id].orEmpty()
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(list, key = { it.globalId }) { dua ->
                        GoldCard(modifier = Modifier.fillMaxWidth(), onClick = { selectedDua = dua }) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("${dua.globalId}.", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.width(36.dp))
                                Text(dua.title, color = c.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = c.gold)
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(data.categories, key = { it.id }) { cat ->
                        GoldCard(modifier = Modifier.fillMaxWidth(), onClick = { selectedCat = cat }) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(c.gold.copy(alpha = 0.14f))
                                        .border(1.dp, c.goldBorder, RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${cat.id}", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(cat.name, color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                                    Text("${cat.duaCount} dua", color = c.textSecondary, fontSize = 12.sp)
                                }
                                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = c.gold)
                            }
                        }
                    }
                }
            }
        }
    }
}
