package org.ferdidrgn.hudaquran.platform

import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import kotlinx.coroutines.suspendCancellableCoroutine
import org.ferdidrgn.hudaquran.data.local.CurrentActivityHolder
import kotlin.coroutines.resume

actual fun isProductBarcodeScannerAvailable(): Boolean = true

actual suspend fun scanProductBarcode(): String? {
    val activity = CurrentActivityHolder.activity ?: return null
    return suspendCancellableCoroutine { continuation ->
        GmsBarcodeScanning.getClient(activity).startScan()
            .addOnSuccessListener { barcode -> if (continuation.isActive) continuation.resume(barcode.rawValue) }
            .addOnFailureListener { if (continuation.isActive) continuation.resume(null) }
    }
}
