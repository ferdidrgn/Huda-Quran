package org.ferdidrgn.hudaquran.platform

import android.Manifest
import android.content.pm.PackageManager
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.ferdidrgn.hudaquran.data.local.CurrentActivityHolder
import org.ferdidrgn.hudaquran.domain.model.GeoPoint
import kotlin.coroutines.resume

object NearbyLocationPermissionBridge {
    const val REQUEST_CODE = 4817
    private var pending: CancellableContinuation<Boolean>? = null

    suspend fun request(activity: android.app.Activity): Boolean = suspendCancellableCoroutine { continuation ->
        pending = continuation
        continuation.invokeOnCancellation { if (pending === continuation) pending = null }
        ActivityCompat.requestPermissions(
            activity,
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
            REQUEST_CODE,
        )
    }

    fun deliver(requestCode: Int, grantResults: IntArray) {
        if (requestCode != REQUEST_CODE) return
        pending?.let { continuation ->
            if (continuation.isActive) continuation.resume(grantResults.any { it == PackageManager.PERMISSION_GRANTED })
        }
        pending = null
    }
}

actual suspend fun requestDeviceLocation(): GeoPoint? {
    val activity = CurrentActivityHolder.activity ?: return null
    val fine = ContextCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val coarse = ContextCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    if (!fine && !coarse && !NearbyLocationPermissionBridge.request(activity)) return null
    val manager = activity.getSystemService(LocationManager::class.java) ?: return null
    val providers = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
        .filter { runCatching { manager.isProviderEnabled(it) }.getOrDefault(false) }
    if (providers.isEmpty()) return null
    return withContext(Dispatchers.Main.immediate) {
        // A network provider can be enabled yet never produce a fix. Give GPS the second
        // half of the same 15-second budget instead of silently falling back to the city.
        for (provider in providers) {
            val fix = withTimeoutOrNull(15_000L / providers.size) {
                suspendCancellableCoroutine { continuation ->
                    val listener = object : LocationListener {
                        override fun onLocationChanged(location: android.location.Location) {
                            if (continuation.isActive) continuation.resume(GeoPoint(location.latitude, location.longitude))
                            runCatching { manager.removeUpdates(this) }
                        }
                    }
                    continuation.invokeOnCancellation { runCatching { manager.removeUpdates(listener) } }
                    try {
                        @Suppress("DEPRECATION")
                        manager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
                    } catch (_: SecurityException) {
                        if (continuation.isActive) continuation.resume(null)
                    } catch (_: IllegalArgumentException) {
                        if (continuation.isActive) continuation.resume(null)
                    }
                }
            }
            if (fix != null) return@withContext fix
        }
        null
    }
}
