package com.haydinamaza.app.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.haydinamaza.app.domain.DateUtils
import com.haydinamaza.app.domain.PrayerTimeCalculator
import com.haydinamaza.app.model.AppPreferences
import com.haydinamaza.app.model.DailyPrayerTimes
import com.haydinamaza.app.ui.components.BrandTitleHeader
import com.haydinamaza.app.ui.components.ScreenBackground
import com.haydinamaza.app.ui.theme.LocalHaydiColors
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private data class MonthlyRowData(
    val dayShort: String,
    val hmLabel: String,
    val times: DailyPrayerTimes
)

@Composable
fun PrayerTimesScreen(prefs: AppPreferences) {
    val c = LocalHaydiColors.current
    val context = LocalContext.current
    val monthlyTimes = remember(prefs.latitude, prefs.longitude, prefs.calculationMethod, prefs.asrJuristic, prefs.highLatitudeRule) {
        PrayerTimeCalculator.calculateMonthly(
            Calendar.getInstance(),
            30,
            prefs.latitude,
            prefs.longitude,
            prefs.calculationMethod,
            prefs.asrJuristic,
            prefs.highLatitudeRule
        )
    }

    val rows = remember(monthlyTimes) {
        val tr = Locale("tr", "TR")
        val dayFmt = SimpleDateFormat("EEE", tr)
        val cal = Calendar.getInstance()
        monthlyTimes.mapIndexed { idx, d ->
            val rowCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, idx) }
            val dayName = dayFmt.format(rowCal.time).replace(".", "").take(3).replaceFirstChar { it.uppercase(tr) }
            val miladiDay = rowCal.get(Calendar.DAY_OF_MONTH)
            val hijriStr = DateUtils.formatHijri(rowCal.timeInMillis)
            val hijriDay = hijriStr.trim().substringBefore(" ").toIntOrNull() ?: miladiDay
            MonthlyRowData(dayShort = dayName, hmLabel = "$hijriDay/$miladiDay", times = d)
        }
    }

    val hScroll = rememberScrollState()

    ScreenBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            BrandTitleHeader(title = "Aylık namaz vakitleri çizelgesi")

            Text(
                text = prefs.cityName,
                color = c.textSecondary,
                fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
            )

            Spacer(Modifier.height(6.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(hScroll)
            ) {
                // Başlık Satırı
                Row(
                    modifier = Modifier
                        .background(c.cardElevated)
                        .border(0.6.dp, c.goldBorder)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TableHeaderCell("Gün", 48.dp, c.textSecondary)
                    TableHeaderCell("H/M", 54.dp, c.textSecondary)
                    TableHeaderCell("İmsak", 62.dp, c.gold)
                    TableHeaderCell("Güneş", 62.dp, c.gold)
                    TableHeaderCell("Öğle", 62.dp, c.gold)
                    TableHeaderCell("İkindi", 62.dp, c.gold)
                    TableHeaderCell("Akşam", 62.dp, c.gold)
                    TableHeaderCell("Yatsı", 62.dp, c.gold)
                }

                LazyColumn(modifier = Modifier.fillMaxHeight()) {
                    itemsIndexed(rows) { idx, row ->
                        val isToday = idx == 0
                        val bg = if (isToday) c.gold.copy(alpha = 0.22f) else if (idx % 2 == 1) c.cardBg else c.bgTop
                        val fw = if (isToday) FontWeight.ExtraBold else FontWeight.Normal
                        Row(
                            modifier = Modifier
                                .background(bg)
                                .border(0.4.dp, c.divider)
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TableValueCell(row.dayShort, 48.dp, if (isToday) c.gold else c.textPrimary, fw)
                            TableValueCell(row.hmLabel, 54.dp, if (isToday) c.goldLight else c.textSecondary, fw)
                            TableValueCell(row.times.imsak.formatted, 62.dp, c.textPrimary, fw)
                            TableValueCell(row.times.gunes.formatted, 62.dp, c.textPrimary, fw)
                            TableValueCell(row.times.ogle.formatted, 62.dp, c.textPrimary, fw)
                            TableValueCell(row.times.ikindi.formatted, 62.dp, c.textPrimary, fw)
                            TableValueCell(row.times.aksam.formatted, 62.dp, c.textPrimary, fw)
                            TableValueCell(row.times.yatsi.formatted, 62.dp, c.textPrimary, fw)
                        }
                    }
                }
            }

            // Alt 3 buton: Paylaş, PDF, Yazdır
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ActionPillButton(
                    icon = Icons.Filled.Share,
                    label = "Paylaş",
                    modifier = Modifier.weight(1f)
                ) {
                    val text = buildMonthlyShareText(prefs.cityName, rows)
                    val share = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "${prefs.cityName} Aylık Namaz Vakitleri")
                        putExtra(Intent.EXTRA_TEXT, text)
                    }
                    context.startActivity(Intent.createChooser(share, "Namaz Vakitlerini Paylaş"))
                }

                ActionPillButton(
                    icon = Icons.Filled.PictureAsPdf,
                    label = "PDF",
                    modifier = Modifier.weight(1f)
                ) {
                    exportMonthlyPdf(context, prefs.cityName, rows)
                }

                ActionPillButton(
                    icon = Icons.Filled.Print,
                    label = "Yazdır",
                    modifier = Modifier.weight(1f)
                ) {
                    printMonthlySchedule(context, prefs.cityName, rows)
                }
            }
        }
    }
}

@Composable
private fun TableHeaderCell(text: String, width: androidx.compose.ui.unit.Dp, color: androidx.compose.ui.graphics.Color) {
    Text(
        text = text,
        color = color,
        fontSize = 12.5.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        modifier = Modifier.width(width)
    )
}

@Composable
private fun TableValueCell(
    text: String,
    width: androidx.compose.ui.unit.Dp,
    color: androidx.compose.ui.graphics.Color,
    weight: FontWeight
) {
    Text(
        text = text,
        color = color,
        fontSize = 13.sp,
        fontWeight = weight,
        textAlign = TextAlign.Center,
        modifier = Modifier.width(width)
    )
}

@Composable
private fun ActionPillButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val c = LocalHaydiColors.current
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 44.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(c.cardElevated)
            .border(1.dp, c.goldBorder, RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = c.gold, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, color = c.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1)
    }
}

private fun buildMonthlyShareText(city: String, rows: List<MonthlyRowData>): String {
    val sb = StringBuilder()
    sb.append("$city — Aylık Namaz Vakitleri Çizelgesi\n")
    sb.append("Gün | H/M | İmsak | Güneş | Öğle | İkindi | Akşam | Yatsı\n")
    rows.forEach { r ->
        val t = r.times
        sb.append("${r.dayShort} | ${r.hmLabel} | ${t.imsak.formatted} | ${t.gunes.formatted} | ${t.ogle.formatted} | ${t.ikindi.formatted} | ${t.aksam.formatted} | ${t.yatsi.formatted}\n")
    }
    return sb.toString()
}

private fun exportMonthlyPdf(context: Context, city: String, rows: List<MonthlyRowData>) {
    runCatching {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas
        val titlePaint = Paint().apply { textSize = 16f; isFakeBoldText = true; color = android.graphics.Color.BLACK }
        val hdrPaint = Paint().apply { textSize = 10.5f; isFakeBoldText = true; color = android.graphics.Color.DKGRAY }
        val rowPaint = Paint().apply { textSize = 10f; color = android.graphics.Color.BLACK }

        var y = 42f
        canvas.drawText("$city - Aylık Namaz Vakitleri Çizelgesi", 36f, y, titlePaint)
        y += 24f
        val cols = floatArrayOf(36f, 82f, 134f, 198f, 262f, 326f, 390f, 454f)
        listOf("Gün", "H/M", "İmsak", "Güneş", "Öğle", "İkindi", "Akşam", "Yatsı").forEachIndexed { i, h ->
            canvas.drawText(h, cols[i], y, hdrPaint)
        }
        y += 16f
        rows.take(30).forEach { r ->
            val t = r.times
            val vals = listOf(r.dayShort, r.hmLabel, t.imsak.formatted, t.gunes.formatted, t.ogle.formatted, t.ikindi.formatted, t.aksam.formatted, t.yatsi.formatted)
            vals.forEachIndexed { i, v -> canvas.drawText(v, cols[i], y, rowPaint) }
            y += 22f
        }
        doc.finishPage(page)

        val file = File(context.cacheDir, "HaydiNamaza-Aylik-Vakitler.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "PDF Kaydet / Paylaş"))
    }.onFailure {
        Toast.makeText(context, "PDF oluşturulamadı.", Toast.LENGTH_SHORT).show()
    }
}

private fun printMonthlySchedule(context: Context, city: String, rows: List<MonthlyRowData>) {
    val html = buildString {
        append("<html><body style='font-family:sans-serif;padding:16px;'>")
        append("<h2>$city — Aylık Namaz Vakitleri Çizelgesi</h2>")
        append("<table border='1' cellspacing='0' cellpadding='6' style='width:100%;border-collapse:collapse;font-size:12px;text-align:center;'>")
        append("<tr style='background:#eee;'><th>Gün</th><th>H/M</th><th>İmsak</th><th>Güneş</th><th>Öğle</th><th>İkindi</th><th>Akşam</th><th>Yatsı</th></tr>")
        rows.forEach { r ->
            val t = r.times
            append("<tr><td>${r.dayShort}</td><td>${r.hmLabel}</td><td>${t.imsak.formatted}</td><td>${t.gunes.formatted}</td><td>${t.ogle.formatted}</td><td>${t.ikindi.formatted}</td><td>${t.aksam.formatted}</td><td>${t.yatsi.formatted}</td></tr>")
        }
        append("</table></body></html>")
    }
    val wv = WebView(context)
    wv.webViewClient = object : WebViewClient() {
        override fun onPageFinished(view: WebView, url: String) {
            val pm = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
            val adapter = view.createPrintDocumentAdapter("HaydiNamaza_Vakitler")
            pm.print("$city Namaz Vakitleri", adapter, PrintAttributes.Builder().build())
        }
    }
    wv.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
}
