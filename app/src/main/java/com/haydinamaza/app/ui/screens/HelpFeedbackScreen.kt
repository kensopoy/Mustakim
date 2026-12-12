package com.haydinamaza.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.haydinamaza.app.ui.components.BrandTitleHeader
import com.haydinamaza.app.ui.components.GoldCard
import com.haydinamaza.app.ui.components.ScreenBackground
import com.haydinamaza.app.ui.theme.LocalHaydiColors

@Composable
fun HelpFeedbackScreen(onBack: () -> Unit) {
    val c = LocalHaydiColors.current
    val context = LocalContext.current

    val topics = listOf("Görüş / Öneri", "Hata Bildirimi", "İçerik Talebi")
    var selectedTopic by remember { mutableStateOf(topics[0]) }
    var senderName by remember { mutableStateOf("") }
    var messageBody by remember { mutableStateOf("") }

    ScreenBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            BrandTitleHeader(
                title = "Yardım & Görüş Bildir",
                showBack = true,
                onBack = onBack
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GoldCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Görüş ve Önerilerinizi Bize İletin", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 15.5.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Uygulama hakkındaki görüş, öneri ve hata bildirimlerinizi doğrudan tevhidsunnet@gmail.com adresine gönderebilirsiniz.",
                        color = c.textSecondary,
                        fontSize = 12.5.sp
                    )
                }

                GoldCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Konu Seçin", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        topics.forEach { t ->
                            val sel = selectedTopic == t
                            OutlinedButton(
                                onClick = { selectedTopic = t },
                                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 40.dp),
                                border = BorderStroke(1.dp, if (sel) c.gold else c.goldBorder),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp)
                            ) {
                                Text(t, color = if (sel) c.gold else c.textPrimary, fontSize = 11.sp)
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = senderName,
                        onValueChange = { senderName = it },
                        label = { Text("Adınız (İsteğe Bağlı)", color = c.textSecondary, fontSize = 12.5.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = c.gold,
                            unfocusedBorderColor = c.goldBorder,
                            focusedTextColor = c.textPrimary,
                            unfocusedTextColor = c.textPrimary
                        )
                    )

                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = messageBody,
                        onValueChange = { messageBody = it },
                        label = { Text("Görüş veya Öneriniz", color = c.textSecondary, fontSize = 12.5.sp) },
                        minLines = 5,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = c.gold,
                            unfocusedBorderColor = c.goldBorder,
                            focusedTextColor = c.textPrimary,
                            unfocusedTextColor = c.textPrimary
                        )
                    )

                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = {
                            if (messageBody.isBlank()) {
                                Toast.makeText(context, "Lütfen mesajınızı yazın.", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            val subject = "Mustakim — $selectedTopic"
                            val fullBody = buildString {
                                if (senderName.isNotBlank()) append("Gönderen: $senderName\n\n")
                                append(messageBody.trim())
                            }
                            val mailtoUri = Uri.parse("mailto:tevhidsunnet@gmail.com")
                                .buildUpon()
                                .appendQueryParameter("subject", subject)
                                .appendQueryParameter("body", fullBody)
                                .build()
                            val emailIntent = Intent(Intent.ACTION_SENDTO, mailtoUri)
                            runCatching {
                                context.startActivity(emailIntent)
                            }.onFailure {
                                val fallback = Intent(Intent.ACTION_SEND).apply {
                                    type = "message/rfc822"
                                    putExtra(Intent.EXTRA_EMAIL, arrayOf("tevhidsunnet@gmail.com"))
                                    putExtra(Intent.EXTRA_SUBJECT, subject)
                                    putExtra(Intent.EXTRA_TEXT, fullBody)
                                }
                                runCatching {
                                    context.startActivity(Intent.createChooser(fallback, "E-posta Uygulaması Seçin"))
                                }.onFailure {
                                    Toast.makeText(context, "E-posta uygulaması bulunamadı.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Gönder (tevhidsunnet@gmail.com)", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                    }
                }
            }
        }
    }
}
