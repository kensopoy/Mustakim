package com.haydinamaza.app.service

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import androidx.core.content.ContextCompat
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.LocationSettingsRequest
import com.google.android.gms.location.SettingsClient
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

data class ResolvedLocation(
    val cityName: String,
    val latitude: Double,
    val longitude: Double
)

class LocationHelper(private val context: Context) {

    suspend fun checkSystemLocationEnabled(): Result<Unit> = withContext(Dispatchers.IO) {
        val req = LocationRequest.Builder(Priority.PRIORITY_BALANCED_POWER_ACCURACY, 10_000L).build()
        val settingsReq = LocationSettingsRequest.Builder()
            .addLocationRequest(req)
            .setNeedBle(false)
            .setAlwaysShow(true)
            .build()
        val client: SettingsClient = LocationServices.getSettingsClient(context)
        suspendCancellableCoroutine { cont ->
            client.checkLocationSettings(settingsReq)
                .addOnSuccessListener { cont.resume(Result.success(Unit)) }
                .addOnFailureListener { ex -> cont.resume(Result.failure(ex)) }
        }
    }

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    /**
     * Pil dostu konum alma: Önce son bilinen konumu (son 30 dk içindeyse GPS uyandırmadan) kullanır,
     * yoksa tek seferlik düşük güç tüketimli (LOW_POWER) konum isteği yapar.
     */
    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentLocation(): Result<ResolvedLocation> = withContext(Dispatchers.IO) {
        if (!hasLocationPermission()) {
            return@withContext Result.failure(SecurityException("Konum izni verilmedi."))
        }
        val client = LocationServices.getFusedLocationProviderClient(context)
        val loc = suspendCancellableCoroutine<android.location.Location?> { cont ->
            client.lastLocation.addOnSuccessListener { last ->
                val isFresh = last != null && (System.currentTimeMillis() - last.time) < 30 * 60_000L
                if (isFresh) {
                    cont.resume(last)
                } else {
                    val cts = CancellationTokenSource()
                    client.getCurrentLocation(Priority.PRIORITY_LOW_POWER, cts.token)
                        .addOnSuccessListener { current -> cont.resume(current ?: last) }
                        .addOnFailureListener { cont.resume(last) }
                    cont.invokeOnCancellation { cts.cancel() }
                }
            }.addOnFailureListener {
                cont.resume(null)
            }
        } ?: return@withContext Result.failure(IllegalStateException("Konum alınamadı. Konum servisinin açık olduğundan emin olun."))

        val cityName = resolveCityAndDistrict(loc.latitude, loc.longitude)
        Result.success(ResolvedLocation(cityName, loc.latitude, loc.longitude))
    }

    @Suppress("DEPRECATION")
    suspend fun resolveDistrictCoordinates(
        provinceName: String,
        districtName: String,
        fallbackLat: Double,
        fallbackLon: Double
    ): ResolvedLocation = withContext(Dispatchers.IO) {
        val display = if (districtName.equals("Merkez", ignoreCase = true)) {
            provinceName
        } else {
            "$districtName, $provinceName"
        }
        val coords = runCatching {
            val geocoder = Geocoder(context, Locale("tr", "TR"))
            val results = geocoder.getFromLocationName("$districtName, $provinceName, Türkiye", 1)
            val first = results?.firstOrNull()
            if (first != null) Pair(first.latitude, first.longitude) else null
        }.getOrNull()

        ResolvedLocation(
            cityName = display,
            latitude = coords?.first ?: fallbackLat,
            longitude = coords?.second ?: fallbackLon
        )
    }

    @Suppress("DEPRECATION")
    private fun resolveCityAndDistrict(lat: Double, lon: Double): String {
        return runCatching {
            val geocoder = Geocoder(context, Locale("tr", "TR"))
            val addresses = geocoder.getFromLocation(lat, lon, 1)
            val addr = addresses?.firstOrNull()
            val district = addr?.subAdminArea ?: addr?.locality
            val province = addr?.adminArea
            when {
                !district.isNullOrBlank() && !province.isNullOrBlank() && !district.equals(province, true) -> "$district, $province"
                !province.isNullOrBlank() -> province
                !district.isNullOrBlank() -> district
                else -> "Mevcut Konum"
            }
        }.getOrDefault("Mevcut Konum")
    }
}
