package org.ferdidrgn.hudaquran.platform

import org.ferdidrgn.hudaquran.domain.model.GeoPoint
import kotlinx.browser.window
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/** Browser geolocation is requested only from the user-triggered mosque search (HTTPS required). */
actual suspend fun requestDeviceLocation(): GeoPoint? = suspendCancellableCoroutine { continuation ->
    val geolocation = window.navigator.asDynamic().geolocation
    if (geolocation == null) {
        continuation.resume(null)
    } else {
        val options = js("({ enableHighAccuracy: false, timeout: 12000, maximumAge: 60000 })")
        geolocation.getCurrentPosition(
            { position ->
                if (continuation.isActive) {
                    val coordinates = position.coords
                    continuation.resume(GeoPoint(coordinates.latitude as Double, coordinates.longitude as Double))
                }
            },
            { _ -> if (continuation.isActive) continuation.resume(null) },
            options,
        )
    }
}
