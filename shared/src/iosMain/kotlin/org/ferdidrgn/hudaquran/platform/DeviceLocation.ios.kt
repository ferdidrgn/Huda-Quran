package org.ferdidrgn.hudaquran.platform

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.ferdidrgn.hudaquran.domain.model.GeoPoint
import platform.CoreLocation.*
import platform.Foundation.NSError
import platform.darwin.NSObject

@OptIn(ExperimentalForeignApi::class)
actual suspend fun requestDeviceLocation(): GeoPoint? = withContext(Dispatchers.Main) {
    val manager = CLLocationManager()
    val delegate = OneShotLocationDelegate()
    manager.desiredAccuracy = kCLLocationAccuracyKilometer
    manager.delegate = delegate
    try {
        delegate.start(manager)
        withTimeoutOrNull(20_000) { delegate.result.await() }
    } finally {
        manager.delegate = null
        manager.stopUpdatingLocation()
    }
}

@OptIn(ExperimentalForeignApi::class)
private class OneShotLocationDelegate : NSObject(), CLLocationManagerDelegateProtocol {
    val result = CompletableDeferred<GeoPoint?>()
    private var requested = false

    fun start(manager: CLLocationManager) {
        if (manager.authorizationStatus == kCLAuthorizationStatusNotDetermined) {
            manager.requestWhenInUseAuthorization()
        } else {
            updateAuthorization(manager)
        }
    }

    override fun locationManagerDidChangeAuthorization(manager: CLLocationManager) {
        updateAuthorization(manager)
    }

    private fun updateAuthorization(manager: CLLocationManager) {
        if (result.isCompleted) return
        when (manager.authorizationStatus) {
            kCLAuthorizationStatusNotDetermined -> Unit
            kCLAuthorizationStatusAuthorizedWhenInUse, kCLAuthorizationStatusAuthorizedAlways -> {
                if (!requested) {
                    requested = true
                    manager.requestLocation()
                }
            }
            else -> result.complete(null)
        }
    }

    override fun locationManager(manager: CLLocationManager, didUpdateLocations: List<*>) {
        val location = didUpdateLocations.lastOrNull() as? CLLocation
        result.complete(location?.coordinate?.useContents { GeoPoint(latitude, longitude) })
    }

    override fun locationManager(manager: CLLocationManager, didFailWithError: NSError) {
        result.complete(null)
    }
}
