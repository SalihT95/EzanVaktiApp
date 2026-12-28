package com.turkoglu.ezanvaktiapp.core.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.core.content.ContextCompat
import com.turkoglu.ezanvaktiapp.data.local.seed.CityCatalog
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

@Composable
actual fun rememberLocationPermissionRequester(
    onPermissionResult: (granted: Boolean) -> Unit
): () -> Unit {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        onPermissionResult(granted)
    }

    return {
        launcher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }
}

class AndroidLocationProvider(
    private val context: Context
) : LocationProvider {

    override fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    override suspend fun getCurrentLocation(): LocationResult {
        if (!hasLocationPermission()) {
            return LocationResult.PermissionDenied
        }

        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return LocationResult.Error("Konum servisi kullanılamıyor.")

        val gpsEnabled = runCatching {
            locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
        }.getOrDefault(false)
        val networkEnabled = runCatching {
            locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        }.getOrDefault(false)
        val fusedAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            runCatching { locationManager.allProviders.contains(LocationManager.FUSED_PROVIDER) }
                .getOrDefault(false)

        if (!gpsEnabled && !networkEnabled && !fusedAvailable) {
            return LocationResult.LocationDisabled
        }

        // Race available providers (FUSED / GPS / NETWORK) so an unresponsive network provider
        // on emulators or indoor devices never blocks a working GPS provider.
        val freshLocation = withTimeoutOrNull(8_000L) {
            requestFastestFreshLocation(locationManager, fusedAvailable, gpsEnabled, networkEnabled)
        }
        val location = freshLocation ?: getBestLastKnownLocation(locationManager)
            ?: return LocationResult.Error(
                "Konum alınamadı. Cihazda veya emülatörde konum servisinin açık ve konumun ayarlı olduğundan emin olun."
            )

        val resolved = withContext(Dispatchers.IO) {
            reverseGeocode(location.latitude, location.longitude)
        }
        return LocationResult.Success(resolved)
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestFastestFreshLocation(
        locationManager: LocationManager,
        fusedAvailable: Boolean,
        gpsEnabled: Boolean,
        networkEnabled: Boolean
    ): Location? = coroutineScope {
        val providers = buildList {
            if (fusedAvailable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(LocationManager.FUSED_PROVIDER)
            }
            if (gpsEnabled) add(LocationManager.GPS_PROVIDER)
            if (networkEnabled) add(LocationManager.NETWORK_PROVIDER)
        }.distinct()

        if (providers.isEmpty()) return@coroutineScope null

        val result = CompletableDeferred<Location?>()
        val jobs = providers.map { provider ->
            launch {
                val loc = requestSingleProviderLocation(locationManager, provider)
                if (loc != null) {
                    result.complete(loc)
                }
            }
        }

        // If every provider returns null without throwing, complete with null so we don't wait the full timeout.
        launch {
            jobs.forEach { it.join() }
            if (!result.isCompleted) {
                result.complete(null)
            }
        }

        val winner = result.await()
        jobs.forEach { it.cancel() }
        winner
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestSingleProviderLocation(
        locationManager: LocationManager,
        provider: String
    ): Location? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return suspendCancellableCoroutine { cont ->
                val signal = CancellationSignal()
                cont.invokeOnCancellation { signal.cancel() }
                try {
                    locationManager.getCurrentLocation(
                        provider,
                        signal,
                        context.mainExecutor
                    ) { loc ->
                        if (cont.isActive) cont.resume(loc)
                    }
                } catch (_: Exception) {
                    if (cont.isActive) cont.resume(null)
                }
            }
        }

        return suspendCancellableCoroutine { cont ->
            val listener = object : LocationListener {
                override fun onLocationChanged(loc: Location) {
                    locationManager.removeUpdates(this)
                    if (cont.isActive) cont.resume(loc)
                }
            }
            cont.invokeOnCancellation { locationManager.removeUpdates(listener) }
            try {
                @Suppress("DEPRECATION")
                locationManager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
            } catch (_: Exception) {
                if (cont.isActive) cont.resume(null)
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun getBestLastKnownLocation(locationManager: LocationManager): Location? {
        val providers = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(LocationManager.FUSED_PROVIDER)
            }
            add(LocationManager.GPS_PROVIDER)
            add(LocationManager.NETWORK_PROVIDER)
            add(LocationManager.PASSIVE_PROVIDER)
        }
        val nowMs = System.currentTimeMillis()
        val freshnessWindowMs = 30 * 60 * 1000L // 30 minutes

        val candidates = providers.mapNotNull { provider ->
            runCatching { locationManager.getLastKnownLocation(provider) }.getOrNull()
        }
        if (candidates.isEmpty()) return null

        // Prefer fresh fixes (< 30 min old), then most recent, then highest accuracy
        val fresh = candidates.filter { (nowMs - it.time) <= freshnessWindowMs }
        val pool = fresh.ifEmpty { candidates }
        return pool.minWithOrNull(
            compareByDescending<Location> { it.time / (5 * 60 * 1000L) }
                .thenBy { it.accuracy }
        )
    }

    private suspend fun reverseGeocode(latitude: Double, longitude: Double): DetectedLocation {
        val nearest = CityCatalog.findNearestCity(latitude, longitude)
        if (!Geocoder.isPresent()) {
            return DetectedLocation(
                latitude = latitude,
                longitude = longitude,
                city = nearest.name,
                district = "",
                country = nearest.country
            )
        }

        val address = fetchFirstAddress(latitude, longitude)
        if (address != null) {
            val rawCity = address.adminArea
                ?.takeIf { it.isNotBlank() }
                ?: address.locality?.takeIf { it.isNotBlank() }
                ?: nearest.name
            val city = cleanProvinceName(rawCity)

            val district = listOfNotNull(
                address.subAdminArea,
                address.locality,
                address.subLocality
            ).map { it.trim() }
                .firstOrNull { candidate ->
                    candidate.isNotBlank() && !candidate.equals(city, ignoreCase = true)
                }
                .orEmpty()

            val country = address.countryName
                ?.takeIf { it.isNotBlank() }
                ?: nearest.country

            return DetectedLocation(
                latitude = latitude,
                longitude = longitude,
                city = city,
                district = district,
                country = normalizeCountry(country)
            )
        }

        return DetectedLocation(
            latitude = latitude,
            longitude = longitude,
            city = nearest.name,
            district = "",
            country = nearest.country
        )
    }

    private suspend fun fetchFirstAddress(latitude: Double, longitude: Double): Address? {
        val geocoder = Geocoder(context, Locale("tr", "TR"))
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return withTimeoutOrNull(4_000L) {
                suspendCancellableCoroutine { cont ->
                    try {
                        geocoder.getFromLocation(
                            latitude,
                            longitude,
                            1,
                            object : Geocoder.GeocodeListener {
                                override fun onGeocode(addresses: MutableList<Address>) {
                                    if (cont.isActive) cont.resume(addresses.firstOrNull())
                                }

                                override fun onError(errorMessage: String?) {
                                    if (cont.isActive) cont.resume(null)
                                }
                            }
                        )
                    } catch (_: Exception) {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            }
        }

        return runCatching {
            @Suppress("DEPRECATION")
            geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull()
        }.getOrNull()
    }

    private fun cleanProvinceName(raw: String): String {
        return raw.trim()
            .removeSuffix(" İli")
            .removeSuffix(" Province")
            .removeSuffix(" Vilayeti")
            .removeSuffix(" Merkez")
            .trim()
    }

    private fun normalizeCountry(raw: String): String = when {
        raw.contains("Türk", ignoreCase = true) || raw.contains("Turk", ignoreCase = true) -> "Turkey"
        else -> raw
    }
}
