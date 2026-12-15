package org.ferdidrgn.hudaquran.platform

import org.ferdidrgn.hudaquran.domain.model.GeoPoint
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.js.ExperimentalWasmJsInterop

/** Browser geolocation is requested only from the user-triggered mosque search (HTTPS required). */
@OptIn(ExperimentalWasmJsInterop::class)
actual suspend fun requestDeviceLocation(): GeoPoint? = suspendCancellableCoroutine { continuation ->
    requestBrowserLocation(
        success = { latitude, longitude ->
            if (continuation.isActive) continuation.resume(GeoPoint(latitude, longitude))
        },
        failure = { if (continuation.isActive) continuation.resume(null) },
    )
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun requestBrowserLocation(success: (Double, Double) -> Unit, failure: () -> Unit): Unit = js(
    """{ const geo = globalThis.navigator?.geolocation; if (!geo) { failure(); return; } geo.getCurrentPosition(p => success(p.coords.latitude, p.coords.longitude), () => failure(), { enableHighAccuracy: false, timeout: 12000, maximumAge: 60000 }); }""",
)
