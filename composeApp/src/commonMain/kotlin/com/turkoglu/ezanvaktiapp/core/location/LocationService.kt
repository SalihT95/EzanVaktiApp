package com.turkoglu.ezanvaktiapp.core.location

import androidx.compose.runtime.Composable

data class DetectedLocation(
    val latitude: Double,
    val longitude: Double,
    val city: String,
    val district: String,
    val country: String
)

sealed interface LocationResult {
    data class Success(val location: DetectedLocation) : LocationResult
    data object PermissionDenied : LocationResult
    data object LocationDisabled : LocationResult
    data class Error(val message: String) : LocationResult
}

interface LocationProvider {
    fun hasLocationPermission(): Boolean
    suspend fun getCurrentLocation(): LocationResult
}

/**
 * Platform-specific runtime location permission launcher.
 * Invoking the returned lambda prompts the user for location permission and reports whether granted.
 */
@Composable
expect fun rememberLocationPermissionRequester(
    onPermissionResult: (granted: Boolean) -> Unit
): () -> Unit
