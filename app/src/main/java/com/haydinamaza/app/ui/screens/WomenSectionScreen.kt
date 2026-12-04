package com.haydinamaza.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.haydinamaza.app.data.BookCatalog
import com.haydinamaza.app.ui.components.BrandTitleHeader
import com.haydinamaza.app.ui.components.GoldCard
import com.haydinamaza.app.ui.components.ScreenBackground
import com.haydinamaza.app.ui.theme.LocalHaydiColors

@Composable
fun WomenSectionScreen(onBack: () -> Unit) {
    val c = LocalHaydiColors.current
    val context = LocalContext.current

    ScreenBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            BrandTitleHeader(
                title = "Kadınlar İçin",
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
                        Text("Müslüman Hanımlara Faydalı Bilgiler", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Kur'an ve sahih sünnet ışığında tesettür, ibadet, aile ve ilim konularında temel örnek rehberler.",
                            color = c.textSecondary,
                            fontSize = 12.5.sp
                        )
                    }
                }

                items(BookCatalog.womenTopics, key = { it.id }) { topic ->
                    val shareText = "${topic.title}\n\n${topic.details}\n\nKaynak: ${topic.source}"
                    GoldCard(modifier = Modifier.fillMaxWidth()) {
                        Text(topic.title, color = c.gold, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Spacer(Modifier.height(3.dp))
                        Text(topic.summary, color = c.goldLight, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        Text(topic.details, color = c.textPrimary, fontSize = 13.5.sp, lineHeight = 20.sp)
                        Spacer(Modifier.height(6.dp))
                        Text("Kaynak: ${topic.source}", color = c.textSecondary, fontSize = 11.5.sp)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText(topic.title, shareText))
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
                                        putExtra(Intent.EXTRA_SUBJECT, topic.title)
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
