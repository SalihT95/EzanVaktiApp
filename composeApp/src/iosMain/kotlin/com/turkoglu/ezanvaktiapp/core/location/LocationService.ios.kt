package com.turkoglu.ezanvaktiapp.core.location

import androidx.compose.runtime.Composable
import com.turkoglu.ezanvaktiapp.data.local.seed.CityCatalog
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import platform.CoreLocation.CLGeocoder
import platform.CoreLocation.CLLocation
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.CLLocationManagerDelegateProtocol
import platform.CoreLocation.CLPlacemark
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedWhenInUse
import platform.CoreLocation.kCLAuthorizationStatusDenied
import platform.CoreLocation.kCLAuthorizationStatusRestricted
import platform.CoreLocation.kCLLocationAccuracyKilometer
import platform.Foundation.NSError
import platform.darwin.NSObject
import kotlin.coroutines.resume

@Composable
actual fun rememberLocationPermissionRequester(
    onPermissionResult: (granted: Boolean) -> Unit
): () -> Unit {
    return {
        val status = CLLocationManager.authorizationStatus()
        when (status) {
            kCLAuthorizationStatusDenied,
            kCLAuthorizationStatusRestricted -> onPermissionResult(false)
            // For Authorized or NotDetermined, hand off cleanly to IosLocationProvider
            // which owns a single strongly-referenced CLLocationManager & delegate.
            else -> onPermissionResult(true)
        }
    }
}

class IosLocationProvider : LocationProvider {

    // Strong references prevent GC of weak Objective-C delegate while CoreLocation is active
    private var activeManager: CLLocationManager? = null
    private var activeDelegate: CLLocationManagerDelegateProtocol? = null

    override fun hasLocationPermission(): Boolean {
        val status = CLLocationManager.authorizationStatus()
        return status == kCLAuthorizationStatusAuthorizedWhenInUse ||
            status == kCLAuthorizationStatusAuthorizedAlways
    }

    @OptIn(ExperimentalForeignApi::class)
    override suspend fun getCurrentLocation(): LocationResult {
        if (!CLLocationManager.locationServicesEnabled()) {
            return LocationResult.LocationDisabled
        }
        val status = CLLocationManager.authorizationStatus()
        if (status == kCLAuthorizationStatusDenied || status == kCLAuthorizationStatusRestricted) {
            return LocationResult.PermissionDenied
        }

        val clLocation = withTimeoutOrNull(12_000L) {
            fetchIosLocation()
        }
        clearActiveManager()

        if (clLocation == null) {
            val latestStatus = CLLocationManager.authorizationStatus()
            if (latestStatus == kCLAuthorizationStatusDenied || latestStatus == kCLAuthorizationStatusRestricted) {
                return LocationResult.PermissionDenied
            }
            return LocationResult.Error("Konum alınamadı. Lütfen konum iznini ve servisini kontrol edin.")
        }

        val (lat, lon) = clLocation.coordinate.useContents { latitude to longitude }
        val resolved = reverseGeocodeIos(clLocation, lat, lon)
        return LocationResult.Success(resolved)
    }

    private fun clearActiveManager() {
        activeManager?.stopUpdatingLocation()
        activeManager?.delegate = null
        activeManager = null
        activeDelegate = null
    }

    private suspend fun fetchIosLocation(): CLLocation? = suspendCancellableCoroutine { cont ->
        clearActiveManager()
        val manager = CLLocationManager()
        manager.desiredAccuracy = kCLLocationAccuracyKilometer

        val delegate = object : NSObject(), CLLocationManagerDelegateProtocol {
            override fun locationManager(manager: CLLocationManager, didUpdateLocations: List<*>) {
                val loc = didUpdateLocations.lastOrNull() as? CLLocation
                clearActiveManager()
                if (cont.isActive) cont.resume(loc)
            }

            override fun locationManager(manager: CLLocationManager, didFailWithError: NSError) {
                val fallback = manager.location
                clearActiveManager()
                if (cont.isActive) cont.resume(fallback)
            }

            override fun locationManagerDidChangeAuthorization(manager: CLLocationManager) {
                val st = CLLocationManager.authorizationStatus()
                if (st == kCLAuthorizationStatusAuthorizedWhenInUse || st == kCLAuthorizationStatusAuthorizedAlways) {
                    manager.requestLocation()
                } else if (st == kCLAuthorizationStatusDenied || st == kCLAuthorizationStatusRestricted) {
                    clearActiveManager()
                    if (cont.isActive) cont.resume(null)
                }
            }
        }

        activeManager = manager
        activeDelegate = delegate
        manager.delegate = delegate

        cont.invokeOnCancellation {
            clearActiveManager()
        }

        if (hasLocationPermission()) {
            manager.requestLocation()
        } else {
            manager.requestWhenInUseAuthorization()
        }
    }

    private suspend fun reverseGeocodeIos(
        location: CLLocation,
        latitude: Double,
        longitude: Double
    ): DetectedLocation = suspendCancellableCoroutine { cont ->
        val nearest = CityCatalog.findNearestCity(latitude, longitude)
        CLGeocoder().reverseGeocodeLocation(location) { placemarks, _ ->
            val placemark = placemarks?.firstOrNull() as? CLPlacemark
            val result = if (placemark != null) {
                val city = (placemark.administrativeArea?.takeIf { it.isNotBlank() }
                    ?: placemark.locality?.takeIf { it.isNotBlank() }
                    ?: nearest.name)
                    .removeSuffix(" İli")
                    .removeSuffix(" Province")
                    .trim()
                val district = placemark.subAdministrativeArea
                    ?.takeIf { it.isNotBlank() && !it.equals(city, ignoreCase = true) }
                    ?: placemark.locality
                        ?.takeIf { it.isNotBlank() && !it.equals(city, ignoreCase = true) }
                    ?: ""
                val country = placemark.country?.takeIf { it.isNotBlank() } ?: nearest.country
                DetectedLocation(
                    latitude = latitude,
                    longitude = longitude,
                    city = city,
                    district = district,
                    country = if (country.contains("Türk", ignoreCase = true) || country.contains("Turk", ignoreCase = true)) {
                        "Turkey"
                    } else {
                        country
                    }
                )
            } else {
                DetectedLocation(
                    latitude = latitude,
                    longitude = longitude,
                    city = nearest.name,
                    district = "",
                    country = nearest.country
                )
            }
            if (cont.isActive) cont.resume(result)
        }
    }
}
