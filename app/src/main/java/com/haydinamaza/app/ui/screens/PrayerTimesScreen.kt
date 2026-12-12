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
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val isCompact = maxWidth < 360.dp
                val hPad = if (isCompact) 4.dp else 8.dp
                val hdrSize = if (isCompact) 10.sp else 11.sp
                val valSize = if (isCompact) 10.5.sp else 11.5.sp
                Column(modifier = Modifier.fillMaxSize()) {
                    // Başlık Satırı (Responsive — ekrana tam oturur)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(c.cardElevated)
                            .border(0.6.dp, c.goldBorder)
                            .padding(horizontal = hPad, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TableHeaderCell("Gün", Modifier.weight(0.85f), c.textSecondary, hdrSize)
                        TableHeaderCell("H/M", Modifier.weight(0.95f), c.textSecondary, hdrSize)
                        TableHeaderCell("İmsak", Modifier.weight(1.1f), c.gold, hdrSize)
                        TableHeaderCell("Güneş", Modifier.weight(1.1f), c.gold, hdrSize)
                        TableHeaderCell("Öğle", Modifier.weight(1.1f), c.gold, hdrSize)
                        TableHeaderCell("İkindi", Modifier.weight(1.1f), c.gold, hdrSize)
                        TableHeaderCell("Akşam", Modifier.weight(1.1f), c.gold, hdrSize)
                        TableHeaderCell("Yatsı", Modifier.weight(1.1f), c.gold, hdrSize)
                    }

                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        itemsIndexed(rows) { idx, row ->
                            val isToday = idx == 0
                            val bg = if (isToday) c.gold.copy(alpha = 0.22f) else if (idx % 2 == 1) c.cardBg else c.bgTop
                            val fw = if (isToday) FontWeight.ExtraBold else FontWeight.Normal
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(bg)
                                    .border(0.4.dp, c.divider)
                                    .padding(horizontal = hPad, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TableValueCell(row.dayShort, Modifier.weight(0.85f), if (isToday) c.gold else c.textPrimary, fw, valSize)
                                TableValueCell(row.hmLabel, Modifier.weight(0.95f), if (isToday) c.goldLight else c.textSecondary, fw, valSize)
                                TableValueCell(row.times.imsak.formatted, Modifier.weight(1.1f), c.textPrimary, fw, valSize)
                                TableValueCell(row.times.gunes.formatted, Modifier.weight(1.1f), c.textPrimary, fw, valSize)
                                TableValueCell(row.times.ogle.formatted, Modifier.weight(1.1f), c.textPrimary, fw, valSize)
                                TableValueCell(row.times.ikindi.formatted, Modifier.weight(1.1f), c.textPrimary, fw, valSize)
                                TableValueCell(row.times.aksam.formatted, Modifier.weight(1.1f), c.textPrimary, fw, valSize)
                                TableValueCell(row.times.yatsi.formatted, Modifier.weight(1.1f), c.textPrimary, fw, valSize)
                            }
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
private fun TableHeaderCell(
    text: String,
    modifier: Modifier,
    color: androidx.compose.ui.graphics.Color,
    fontSize: androidx.compose.ui.unit.TextUnit
) {
    Text(
        text = text,
        color = color,
        fontSize = fontSize,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        maxLines = 1,
        softWrap = false,
        modifier = modifier
    )
}

@Composable
private fun TableValueCell(
    text: String,
    modifier: Modifier,
    color: androidx.compose.ui.graphics.Color,
    weight: FontWeight,
    fontSize: androidx.compose.ui.unit.TextUnit
) {
    Text(
        text = text,
        color = color,
        fontSize = fontSize,
        fontWeight = weight,
        textAlign = TextAlign.Center,
        maxLines = 1,
        softWrap = false,
        modifier = modifier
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
        val navyColor = android.graphics.Color.parseColor("#0F233F")
        val goldColor = android.graphics.Color.parseColor("#C5942A")
        val altBgColor = android.graphics.Color.parseColor("#F3F6FA")
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 16f; isFakeBoldText = true; color = navyColor }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 10f; color = android.graphics.Color.DKGRAY }
        val hdrBgPaint = Paint().apply { color = navyColor }
        val altRowPaint = Paint().apply { color = altBgColor }
        val linePaint = Paint().apply { color = goldColor; strokeWidth = 1.5f }
        val hdrPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 10.5f; isFakeBoldText = true; color = android.graphics.Color.WHITE; textAlign = Paint.Align.CENTER }
        val rowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 10f; color = android.graphics.Color.BLACK; textAlign = Paint.Align.CENTER }
        val watermarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 10.5f; isFakeBoldText = true; color = android.graphics.Color.parseColor("#886A7689"); textAlign = Paint.Align.CENTER }

        var y = 40f
        canvas.drawText("Mustakim — $city", 36f, y, titlePaint)
        y += 16f
        canvas.drawText("Aylık Namaz Vakitleri Çizelgesi", 36f, y, subPaint)
        y += 10f
        canvas.drawLine(36f, y, 559f, y, linePaint)
        y += 16f

        canvas.drawRect(36f, y - 14f, 559f, y + 6f, hdrBgPaint)
        val cols = floatArrayOf(60f, 114f, 178f, 242f, 306f, 370f, 434f, 498f)
        listOf("Gün", "H/M", "İmsak", "Güneş", "Öğle", "İkindi", "Akşam", "Yatsı").forEachIndexed { i, h ->
            canvas.drawText(h, cols[i], y, hdrPaint)
        }
        y += 22f
        rows.take(30).forEachIndexed { idx, r ->
            if (idx % 2 == 1) {
                canvas.drawRect(36f, y - 13f, 559f, y + 6f, altRowPaint)
            }
            val t = r.times
            val vals = listOf(r.dayShort, r.hmLabel, t.imsak.formatted, t.gunes.formatted, t.ogle.formatted, t.ikindi.formatted, t.aksam.formatted, t.yatsi.formatted)
            vals.forEachIndexed { i, v -> canvas.drawText(v, cols[i], y, rowPaint) }
            y += 21.5f
        }

        // Alt orta filigran (watermark)
        canvas.drawLine(180f, 800f, 415f, 800f, linePaint)
        canvas.drawText("Mustakim Uygulamasından alınmıştır", 595f / 2f, 818f, watermarkPaint)
        doc.finishPage(page)

        val file = File(context.cacheDir, "Mustakim-Aylik-Vakitler.pdf")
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
            val adapter = view.createPrintDocumentAdapter("Mustakim_Vakitler")
            pm.print("$city Namaz Vakitleri", adapter, PrintAttributes.Builder().build())
        }
    }
    wv.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
}
