package com.haydinamaza.app.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import com.haydinamaza.app.R
import com.haydinamaza.app.domain.QiblaCalculator
import com.haydinamaza.app.model.AppPreferences
import com.haydinamaza.app.service.LocationHelper
import com.haydinamaza.app.service.QiblaSensorManager
import com.haydinamaza.app.ui.components.BrandTitleHeader
import com.haydinamaza.app.ui.components.GoldCard
import com.haydinamaza.app.ui.components.ScreenBackground
import com.haydinamaza.app.ui.theme.LocalHaydiColors
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun QiblaScreen(
    prefs: AppPreferences,
    locationHelper: LocationHelper,
    locationStatus: String?,
    onBack: () -> Unit,
    onRefreshGps: () -> Unit
) {
    val c = LocalHaydiColors.current
    val context = LocalContext.current
    val sensorManager = remember { QiblaSensorManager(context) }
    val compassState by sensorManager.state.collectAsState()

    var hasPerm by remember { mutableStateOf(locationHelper.hasLocationPermission()) }
    var showCalibrationDialog by remember { mutableStateOf(false) }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { map ->
        hasPerm = map.values.any { it }
        if (hasPerm) onRefreshGps()
    }

    LaunchedEffect(prefs.latitude, prefs.longitude) {
        sensorManager.updateCoordinates(prefs.latitude, prefs.longitude)
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> sensorManager.start()
                Lifecycle.Event.ON_PAUSE -> sensorManager.stop()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        sensorManager.start()
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            sensorManager.stop()
        }
    }

    // Gerçek coğrafi Kıble açısı (koordinatlardan hesaplanır, asla sabit değildir)
    val qiblaBearing = remember(prefs.latitude, prefs.longitude) {
        QiblaCalculator.calculateQiblaBearing(prefs.latitude, prefs.longitude)
    }
    val distanceKm = remember(prefs.latitude, prefs.longitude) {
        QiblaCalculator.calculateDistanceToKaabaKm(prefs.latitude, prefs.longitude)
    }

    // Cihazın baktığı yön (azimuth) ile coğrafi kıble açısı arasındaki fark
    val relativeQiblaAngle = ((qiblaBearing - compassState.azimuthDegrees) + 360f) % 360f
    val deltaFromCenter = if (relativeQiblaAngle > 180f) relativeQiblaAngle - 360f else relativeQiblaAngle
    val isAligned = abs(deltaFromCenter) <= 5f

    if (showCalibrationDialog) {
        AlertDialog(
            onDismissRequest = { showCalibrationDialog = false },
            containerColor = c.cardBg,
            title = { Text("Pusula Kalibrasyonu", color = c.gold, fontWeight = FontWeight.Bold) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.AllInclusive, contentDescription = null, tint = c.gold, modifier = Modifier.size(64.dp))
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Telefonunuzu elinizde tutarak havada birkaç kez büyük bir '8' (sonsuzluk) işareti çizin. Metal eşyalardan ve mıknatıslı kılıflardan uzak durun.",
                        color = c.textPrimary,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showCalibrationDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold)
                ) {
                    Text("Anladım")
                }
            }
        )
    }

    ScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BrandTitleHeader(
                title = "Kıble Bulma",
                showBack = true,
                onBack = onBack
            )

            Spacer(Modifier.height(6.dp))

            if (!compassState.hasCompassSensor) {
                GoldCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text("Pusula Sensörü Bulunamadı", color = c.gold, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Cihazınızda manyetometre (pusula) sensörü bulunmadığı için canlı yön takibi yapılamıyor. Bulunduğunuz konumun gerçek coğrafi Kıble açısı aşağıda gösterilmektedir.",
                        color = c.textSecondary,
                        fontSize = 13.sp
                    )
                }
                Spacer(Modifier.height(14.dp))
            } else {
                // Interactive Golden Compass
                Box(
                    modifier = Modifier
                        .size(270.dp)
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val radius = size.minDimension / 2f
                        val center = Offset(size.width / 2f, size.height / 2f)

                        // Outer golden bezel
                        drawCircle(
                            brush = Brush.sweepGradient(listOf(c.goldDark, c.goldLight, c.gold, c.goldDark)),
                            radius = radius,
                            center = center,
                            style = Stroke(width = 14f)
                        )
                        drawCircle(
                            color = if (c.isDark) Color(0xFF071324) else Color(0xFF132642),
                            radius = radius - 10f,
                            center = center
                        )

                        // Rotating compass dial (-azimuth so North stays True North)
                        rotate(-compassState.azimuthDegrees, pivot = center) {
                            for (deg in 0 until 360 step 10) {
                                val rad = Math.toRadians(deg.toDouble() - 90.0)
                                val major = deg % 90 == 0
                                val startR = radius - (if (major) 34f else 22f)
                                val endR = radius - 14f
                                drawLine(
                                    color = if (major) c.goldLight else c.gold.copy(alpha = 0.45f),
                                    start = Offset(center.x + (startR * cos(rad)).toFloat(), center.y + (startR * sin(rad)).toFloat()),
                                    end = Offset(center.x + (endR * cos(rad)).toFloat(), center.y + (endR * sin(rad)).toFloat()),
                                    strokeWidth = if (major) 4f else 2f
                                )
                            }
                        }

                        // Kaaba-pointing golden needle (rotates to relativeQiblaAngle)
                        rotate(relativeQiblaAngle, pivot = center) {
                            val needleTop = Path().apply {
                                moveTo(center.x, center.y - radius + 24f)
                                lineTo(center.x - 14f, center.y)
                                lineTo(center.x + 14f, center.y)
                                close()
                            }
                            drawPath(
                                path = needleTop,
                                color = if (isAligned) Color(0xFF4ADE80) else c.goldLight
                            )
                            val needleBottom = Path().apply {
                                moveTo(center.x, center.y + radius - 42f)
                                lineTo(center.x - 10f, center.y)
                                lineTo(center.x + 10f, center.y)
                                close()
                            }
                            drawPath(path = needleBottom, color = Color(0xFFCBD5E1))
                        }

                        // Center pivot
                        drawCircle(color = c.goldDark, radius = 18f, center = center)
                        drawCircle(color = c.goldLight, radius = 10f, center = center)
                    }

                    // Cardinal labels overlaid cleanly
                    Text("K", color = c.goldLight, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.align(Alignment.TopCenter).padding(top = 24.dp))
                    Text("G", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 24.dp))
                    Text("B", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.align(Alignment.CenterStart).padding(start = 24.dp))
                    Text("D", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.align(Alignment.CenterEnd).padding(end = 24.dp))
                }
            }

            Spacer(Modifier.height(10.dp))

            // Dynamic Qibla Degree & Kaaba Direction Card
            GoldCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Kıble Yönü", color = c.textSecondary, fontSize = 13.sp)
                        Text(
                            text = "${qiblaBearing.roundToInt()}°",
                            color = c.gold,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text("Kâbe'ye $distanceKm km", color = c.textSecondary, fontSize = 11.sp)
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(54.dp)
                            .background(c.goldBorder)
                    )

                    Column(
                        modifier = Modifier
                            .weight(1.2f)
                            .padding(start = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_salah_kaaba),
                            contentDescription = null,
                            tint = if (isAligned) Color(0xFF4ADE80) else c.gold,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = when {
                                !compassState.hasCompassSensor -> "Gerçek Kuzeyden ${qiblaBearing.roundToInt()}°"
                                isAligned -> "Kâbe Yönü Doğru!"
                                deltaFromCenter > 0 -> "Sağa ${abs(deltaFromCenter).roundToInt()}° dönün"
                                else -> "Sola ${abs(deltaFromCenter).roundToInt()}° dönün"
                            },
                            color = if (isAligned) Color(0xFF4ADE80) else c.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Location Card + Permission / Retry handling
            GoldCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = c.gold, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Bulunduğunuz Konum", color = c.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            text = "${prefs.cityName} (${String.format("%.3f", prefs.latitude)}, ${String.format("%.3f", prefs.longitude)})",
                            color = c.textSecondary,
                            fontSize = 12.sp
                        )
                        if (!locationStatus.isNullOrBlank()) {
                            Text(locationStatus, color = c.gold, fontSize = 11.sp)
                        }
                    }
                    IconButton(
                        onClick = {
                            if (hasPerm) onRefreshGps()
                            else permLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    ) {
                        Icon(Icons.Filled.MyLocation, contentDescription = "Konumu Güncelle", tint = c.gold)
                    }
                }

                if (!hasPerm) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            permLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, c.gold)
                    ) {
                        Text("GPS Konum İzni Ver", color = c.gold)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Calibration Info Card
            GoldCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (compassState.needsCalibration) Icons.Filled.Warning else Icons.Filled.Info,
                        contentDescription = null,
                        tint = c.gold,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = if (compassState.needsCalibration) {
                            "Sensör doğruluğu düşük. Lütfen telefonunuzu 8 çizerek kalibre edin."
                        } else {
                            "Daha doğru sonuç için telefonunuzu yatay zeminde tutun ve kalibre edin."
                        },
                        color = c.textSecondary,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            OutlinedButton(
                onClick = { showCalibrationDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .height(48.dp),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.5.dp, c.gold),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = c.gold)
            ) {
                Icon(Icons.Filled.Explore, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Pusulayı Kalibre Et", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}
