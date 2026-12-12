package com.haydinamaza.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.widget.Toast
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.haydinamaza.app.R
import com.haydinamaza.app.data.BookCatalog
import com.haydinamaza.app.data.BookItem
import com.haydinamaza.app.ui.components.BrandTitleHeader
import com.haydinamaza.app.ui.components.GoldCard
import com.haydinamaza.app.ui.components.ScreenBackground
import com.haydinamaza.app.ui.theme.LocalHaydiColors

@Composable
fun LibraryScreen(
    fontSizeSp: Int = 16,
    lastBookId: String = "",
    lastPageNum: Int = 0,
    onChangeFontSize: (Int) -> Unit = {},
    onSaveProgress: (String, Int) -> Unit = { _, _ -> }
) {
    val c = LocalHaydiColors.current
    val context = LocalContext.current

    var selectedBook by remember { mutableStateOf<BookItem?>(null) }
    var activePdfBook by remember { mutableStateOf<BookItem?>(null) }
    var currentPageNum by remember { mutableIntStateOf(0) } // 0 = İçindekiler (Başlıklar), 1..N = Sayfa
    var showFontMenu by remember { mutableStateOf(false) }

    LaunchedEffect(selectedBook?.id, currentPageNum) {
        val b = selectedBook
        if (b != null && currentPageNum > 0) {
            onSaveProgress(b.id, currentPageNum)
        }
    }

    BackHandler(enabled = activePdfBook != null || selectedBook != null) {
        when {
            activePdfBook != null -> activePdfBook = null
            currentPageNum > 0 -> currentPageNum = 0
            else -> selectedBook = null
        }
    }

    ScreenBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            BrandTitleHeader(
                title = when {
                    activePdfBook != null -> activePdfBook!!.title
                    selectedBook == null -> "Kitaplık"
                    currentPageNum == 0 -> selectedBook!!.title
                    else -> "Sayfa $currentPageNum / ${selectedBook!!.pages.size}"
                },
                showBack = activePdfBook != null || selectedBook != null,
                onBack = {
                    when {
                        activePdfBook != null -> activePdfBook = null
                        currentPageNum > 0 -> currentPageNum = 0
                        else -> selectedBook = null
                    }
                }
            )

            when {
                activePdfBook != null -> {
                    InAppPdfViewer(
                        book = activePdfBook!!,
                        modifier = Modifier.weight(1f).fillMaxWidth()
                    )
                }
                selectedBook == null -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(BookCatalog.books, key = { it.id }) { book ->
                            GoldCard(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    if (!book.pdfUrl.isNullOrBlank()) {
                                        activePdfBook = book
                                    } else {
                                        selectedBook = book
                                        currentPageNum = 0
                                    }
                                }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(c.gold.copy(alpha = 0.16f))
                                            .border(1.dp, c.goldBorder, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_salah_dua_book),
                                            contentDescription = null,
                                            tint = c.gold,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(book.title, color = c.gold, fontWeight = FontWeight.Bold, fontSize = 15.5.sp)
                                        Text(book.author, color = c.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                        Text(book.subtitle, color = c.textSecondary, fontSize = 11.5.sp)
                                    }
                                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = c.gold)
                                }
                            }
                        }

                        item {
                            GoldCard(modifier = Modifier.fillMaxWidth()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Image(
                                        painter = painterResource(id = R.drawable.logo_tevhid_sunnet),
                                        contentDescription = "Tevhid ve Sünnet Logosu",
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(CircleShape)
                                            .border(1.dp, c.goldBorder, CircleShape)
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text("Yeni İlmî Eserler Yakında", color = c.goldLight, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text("Tevhîd ve Sünnet içerikleri sırayla eklenecektir.", color = c.textSecondary, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                currentPageNum == 0 -> {
                    val book = selectedBook!!
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            GoldCard(modifier = Modifier.fillMaxWidth()) {
                                Text(book.title, color = c.gold, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                                Spacer(Modifier.height(2.dp))
                                Text("${book.author} • ${book.pages.size} Sayfa", color = c.textSecondary, fontSize = 12.5.sp)
                                Spacer(Modifier.height(6.dp))
                                Text("Okumak istediğiniz başlığa dokunun:", color = c.goldLight, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        if (lastBookId == book.id && lastPageNum > 0 && lastPageNum <= book.pages.size) {
                            item {
                                GoldCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = { currentPageNum = lastPageNum }
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Bookmark, contentDescription = null, tint = c.gold, modifier = Modifier.size(24.dp))
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Kaldığım Yerden Devam Et", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                                            Text("Son okunan: Sayfa $lastPageNum / ${book.pages.size}", color = c.textSecondary, fontSize = 12.sp)
                                        }
                                        Button(
                                            onClick = { currentPageNum = lastPageNum },
                                            colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                        ) { Text("Devam Et", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                                    }
                                }
                            }
                        }
                        items(book.chapters) { chapter ->
                            GoldCard(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { currentPageNum = chapter.startPage }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = chapter.title,
                                        color = c.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(c.gold.copy(alpha = 0.16f))
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text("Sayfa ${chapter.startPage}", color = c.gold, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    val book = selectedBook!!
                    val pageObj = book.pages.firstOrNull { it.pageNumber == currentPageNum } ?: book.pages.first()
                    val fullPageText = "${book.title} (Sayfa ${pageObj.pageNumber}/${book.pages.size})\n\n${pageObj.content}"

                    Column(modifier = Modifier.fillMaxSize()) {
                        // Üst araç çubuğu: İçindekiler, Kopyala, Paylaş
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { currentPageNum = 0 },
                                border = BorderStroke(1.dp, c.goldBorder),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                            ) {
                                Icon(Icons.Filled.List, contentDescription = null, tint = c.gold, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Başlıklar", color = c.gold, fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText(book.title, fullPageText))
                                    Toast.makeText(context, "Sayfa metni kopyalandı", Toast.LENGTH_SHORT).show()
                                },
                                border = BorderStroke(1.dp, c.goldBorder),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = c.gold, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Kopyala", color = c.textPrimary, fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = {
                                    val share = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, book.title)
                                        putExtra(Intent.EXTRA_TEXT, fullPageText)
                                    }
                                    context.startActivity(Intent.createChooser(share, "Yazıyı Paylaş"))
                                },
                                border = BorderStroke(1.dp, c.goldBorder),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, tint = c.gold, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Paylaş", color = c.textPrimary, fontSize = 12.sp)
                            }
                            Box {
                                OutlinedButton(
                                    onClick = { showFontMenu = true },
                                    border = BorderStroke(1.dp, c.gold),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                    modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                                ) {
                                    Text("${fontSizeSp}px ▾", color = c.gold, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                }
                                DropdownMenu(expanded = showFontMenu, onDismissRequest = { showFontMenu = false }) {
                                    listOf(13, 15, 17, 19, 21, 24).forEach { sz ->
                                        DropdownMenuItem(
                                            text = { Text("Yazı Boyutu: $sz") },
                                            onClick = {
                                                onChangeFontSize(sz)
                                                showFontMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Metin okuyucu alanı
                        GoldCard(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                            ) {
                                SelectionContainer {
                                    Text(
                                        text = pageObj.content,
                                        color = c.textPrimary,
                                        fontSize = fontSizeSp.sp,
                                        lineHeight = (fontSizeSp + 9).sp
                                    )
                                }
                                Spacer(Modifier.height(14.dp))
                                Text(
                                    text = "Sayfa ${pageObj.pageNumber} / ${book.pages.size}",
                                    color = c.gold,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        // Alt sayfa geçiş butonları (Redmi uyumlu esnek yükseklik)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { if (currentPageNum > 1) currentPageNum-- },
                                enabled = currentPageNum > 1,
                                border = BorderStroke(1.dp, c.goldBorder),
                                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 44.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Text("← Önceki", color = if (currentPageNum > 1) c.textPrimary else c.textSecondary, fontSize = 13.sp)
                            }
                            Button(
                                onClick = { if (currentPageNum < book.pages.size) currentPageNum++ },
                                enabled = currentPageNum < book.pages.size,
                                colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold),
                                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 44.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Text("Sonraki →", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
private fun InAppPdfViewer(
    book: BookItem,
    modifier: Modifier = Modifier
) {
    val c = LocalHaydiColors.current
    val context = LocalContext.current
    var pdfFile by remember(book.id) { mutableStateOf<File?>(null) }
    var isLoading by remember(book.id) { mutableStateOf(true) }
    var errorMsg by remember(book.id) { mutableStateOf<String?>(null) }
    var retryKey by remember(book.id) { mutableIntStateOf(0) }
    var zoomScale by remember(book.id) { mutableFloatStateOf(1.0f) }

    LaunchedEffect(book.id, retryKey) {
        isLoading = true
        errorMsg = null
        val urlStr = book.pdfUrl.orEmpty()
        val result = withContext(Dispatchers.IO) {
            runCatching {
                val dir = File(context.filesDir, "books_pdf").apply { mkdirs() }
                val target = File(dir, "${book.id}.pdf")
                if (target.exists() && target.length() > 1024L) {
                    return@runCatching target
                }
                val tmp = File(dir, "${book.id}.tmp")
                var currentUrl = urlStr
                var conn: HttpURLConnection? = null
                for (hop in 0 until 4) {
                    conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 15_000
                        readTimeout = 25_000
                        instanceFollowRedirects = true
                        setRequestProperty("User-Agent", "Mustakim/1.0")
                    }
                    val code = conn.responseCode
                    if (code in 300..399) {
                        val loc = conn.getHeaderField("Location")
                        conn.disconnect()
                        if (!loc.isNullOrBlank()) {
                            currentUrl = loc
                            continue
                        }
                    }
                    break
                }
                val finalConn = conn ?: error("Bağlantı kurulamadı")
                try {
                    if (finalConn.responseCode !in 200..299) {
                        error("PDF indirilemedi (HTTP ${finalConn.responseCode})")
                    }
                    finalConn.inputStream.use { input ->
                        FileOutputStream(tmp).use { output ->
                            input.copyTo(output)
                        }
                    }
                    if (tmp.length() < 512L) error("Geçersiz PDF dosyası")
                    if (target.exists()) target.delete()
                    tmp.renameTo(target)
                    target
                } finally {
                    finalConn.disconnect()
                }
            }
        }
        isLoading = false
        result.onSuccess { pdfFile = it }
            .onFailure { errorMsg = it.localizedMessage ?: "PDF yüklenemedi" }
    }

    if (isLoading) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CircularProgressIndicator(color = c.gold)
                Text("Kitap uygulama içine indiriliyor...", color = c.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
        }
        return
    }

    if (errorMsg != null || pdfFile == null) {
        Box(modifier = modifier.padding(24.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(Icons.Filled.PictureAsPdf, contentDescription = null, tint = c.gold, modifier = Modifier.size(44.dp))
                Text(errorMsg ?: "PDF açılamadı", color = c.textPrimary, fontSize = 14.sp, textAlign = TextAlign.Center)
                Button(
                    onClick = { retryKey++ },
                    colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold)
                ) {
                    Text("Tekrar Dene", fontWeight = FontWeight.Bold)
                }
            }
        }
        return
    }

    val file = pdfFile!!
    val holder = remember(file.absolutePath) {
        runCatching {
            val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            val renderer = PdfRenderer(pfd)
            Pair(pfd, renderer)
        }.getOrNull()
    }

    DisposableEffect(holder) {
        onDispose {
            runCatching { holder?.second?.close() }
            runCatching { holder?.first?.close() }
        }
    }

    if (holder == null) {
        Box(modifier = modifier.padding(24.dp), contentAlignment = Alignment.Center) {
            Text("PDF dosyası okunamadı.", color = c.textPrimary, fontSize = 14.sp)
        }
        return
    }

    val renderer = holder.second
    val totalPages = renderer.pageCount
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    val currentPage by remember { derivedStateOf { (listState.firstVisibleItemIndex + 1).coerceIn(1, totalPages.coerceAtLeast(1)) } }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(c.cardElevated)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Sayfa $currentPage / $totalPages",
                color = c.gold,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { zoomScale = (zoomScale - 0.25f).coerceAtLeast(1.0f) },
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(Icons.Filled.ZoomOut, contentDescription = "Uzaklaştır", tint = c.textPrimary, modifier = Modifier.size(18.dp))
                }
                Text("${(zoomScale * 100).toInt()}%", color = c.textSecondary, fontSize = 12.sp)
                IconButton(
                    onClick = { zoomScale = (zoomScale + 0.25f).coerceAtMost(2.5f) },
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(Icons.Filled.ZoomIn, contentDescription = "Yakınlaştır", tint = c.gold, modifier = Modifier.size(18.dp))
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth().horizontalScroll(rememberScrollState(), enabled = zoomScale > 1.05f),
            contentPadding = PaddingValues(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(totalPages) { pageIdx ->
                val bmpState = produceState<Bitmap?>(initialValue = null, pageIdx, zoomScale) {
                    value = withContext(Dispatchers.IO) {
                        runCatching {
                            synchronized(renderer) {
                                renderer.openPage(pageIdx).use { page ->
                                    val scale = (2.0f * zoomScale).coerceAtMost(4.0f)
                                    val w = (page.width * scale).toInt().coerceAtLeast(1)
                                    val h = (page.height * scale).toInt().coerceAtLeast(1)
                                    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                                    bmp.eraseColor(AndroidColor.WHITE)
                                    page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                                    bmp
                                }
                            }
                        }.getOrNull()
                    }
                }
                val bmp = bmpState.value
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Sayfa ${pageIdx + 1}",
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier
                            .width((360 * zoomScale).dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .width((360 * zoomScale).dp)
                            .height(480.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(c.cardBg),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = c.gold, modifier = Modifier.size(28.dp))
                    }
                }
            }
        }
    }
}
