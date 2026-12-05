package org.ferdidrgn.hudaquran.platform

import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

actual fun isProductBarcodeScannerAvailable(): Boolean =
    js("typeof globalThis.hudaCanReadBarcodePhoto === 'function' && globalThis.hudaCanReadBarcodePhoto() === true") as Boolean

actual suspend fun scanProductBarcode(): String? = suspendCancellableCoroutine { continuation ->
    val callback: (String?) -> Unit = { code ->
        if (continuation.isActive) continuation.resume(code)
    }
    val reader = js("globalThis.hudaReadBarcodePhoto")
    if (reader == null) callback(null) else reader(callback)
}
