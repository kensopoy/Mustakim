package com.haydinamaza.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.haydinamaza.app.data.WomenCatalog
import com.haydinamaza.app.data.WomenCategory
import com.haydinamaza.app.ui.components.BrandTitleHeader
import com.haydinamaza.app.ui.components.GoldCard
import com.haydinamaza.app.ui.components.ScreenBackground
import com.haydinamaza.app.ui.theme.LocalHaydiColors
import java.util.Locale

@Composable
fun WomenSectionScreen(onBack: () -> Unit) {
    val c = LocalHaydiColors.current
    val context = LocalContext.current
    val categories = remember { WomenCatalog.loadCategories(context) }
    var selectedCategory by remember { mutableStateOf<WomenCategory?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    BackHandler(enabled = selectedCategory != null) {
        selectedCategory = null
        searchQuery = ""
    }

    ScreenBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            BrandTitleHeader(
                title = selectedCategory?.title ?: "Kadınlar İçin",
                showBack = true,
                onBack = {
                    if (selectedCategory != null) {
                        selectedCategory = null
                        searchQuery = ""
                    } else {
                        onBack()
                    }
                }
            )

            if (selectedCategory == null) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                "Selef-i Sâlihîn Menheci Üzere Hanımlar Rehberi",
                                color = c.gold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Tevhid, akaid, aile, çocuk terbiyesi ve ibadet konularında ayet, sahih hadis ve Şeyh İbn Bâz, Şeyh Fevzân, Şeyh Elbânî, Şeyh Mukbil ile Şeyh İbn Useymîn'in açıklamalarından derlenmiş ${categories.size} kategori.",
                                color = c.textSecondary,
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            )
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            placeholder = { Text("Kategori veya konu ara...", color = c.textSecondary, fontSize = 13.sp) },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = c.gold) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Filled.Close, contentDescription = "Temizle", tint = c.textSecondary)
                                    }
                                }
                            },
                            shape = RoundedCornerShape(14.dp)
                        )
                    }

                    val q = searchQuery.trim().lowercase(Locale("tr", "TR"))
                    val filteredCats = if (q.isEmpty()) categories else {
                        categories.filter {
                            it.title.lowercase(Locale("tr", "TR")).contains(q) ||
                                it.subtitle.lowercase(Locale("tr", "TR")).contains(q)
                        }
                    }

                    items(filteredCats, key = { it.id }) { cat ->
                        GoldCard(modifier = Modifier.fillMaxWidth(), onClick = { selectedCategory = cat; searchQuery = "" }) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(c.gold.copy(alpha = 0.16f))
                                        .border(1.dp, c.goldBorder, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.MenuBook, contentDescription = null, tint = c.gold, modifier = Modifier.size(20.dp))
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(cat.title, color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                                    Text(cat.subtitle, color = c.textSecondary, fontSize = 11.5.sp, maxLines = 2)
                                }
                                Spacer(Modifier.width(6.dp))
                                Text("${cat.items.size}", color = c.gold, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = c.gold)
                            }
                        }
                    }
                }
            } else {
                val cat = selectedCategory!!
                val q = searchQuery.trim().lowercase(Locale("tr", "TR"))
                val filteredItems = if (q.isEmpty()) cat.items else {
                    cat.items.filter {
                        it.title.lowercase(Locale("tr", "TR")).contains(q) ||
                            it.ayetHadis.lowercase(Locale("tr", "TR")).contains(q) ||
                            it.aciklama.lowercase(Locale("tr", "TR")).contains(q)
                    }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            placeholder = { Text("Bu kategoride ara...", color = c.textSecondary, fontSize = 13.sp) },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = c.gold) },
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                    items(filteredItems, key = { it.id }) { item ->
                        val shareText = "${item.title}\n\nDelil: ${item.ayetHadis}\n\n${item.aciklama}\n\nKaynak: ${item.kaynak}"
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Text(item.title, color = c.gold, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = item.ayetHadis,
                                color = c.goldLight,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 19.sp
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = item.aciklama,
                                color = c.textPrimary,
                                fontSize = 13.5.sp,
                                lineHeight = 20.sp
                            )
                            Spacer(Modifier.height(6.dp))
                            Text("Kaynak: ${item.kaynak}", color = c.textSecondary, fontSize = 11.5.sp)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(ClipData.newPlainText(item.title, shareText))
                                        Toast.makeText(context, "Kopyalandı", Toast.LENGTH_SHORT).show()
                                    },
                                    border = BorderStroke(1.dp, c.goldBorder),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = c.gold, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Kopyala", color = c.textPrimary, fontSize = 12.sp)
                                }
                                OutlinedButton(
                                    onClick = {
                                        val i = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_SUBJECT, item.title)
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(Intent.createChooser(i, "Paylaş"))
                                    },
                                    border = BorderStroke(1.dp, c.goldBorder),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Filled.Share, contentDescription = null, tint = c.gold, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Paylaş", color = c.textPrimary, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
