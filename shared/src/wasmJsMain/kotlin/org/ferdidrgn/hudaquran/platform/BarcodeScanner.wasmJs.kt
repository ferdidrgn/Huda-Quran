package org.ferdidrgn.hudaquran.platform

import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.js.ExperimentalWasmJsInterop

@OptIn(ExperimentalWasmJsInterop::class)
actual fun isProductBarcodeScannerAvailable(): Boolean =
    js("typeof globalThis.hudaCanReadBarcodePhoto === 'function' && globalThis.hudaCanReadBarcodePhoto() === true")

actual suspend fun scanProductBarcode(): String? = suspendCancellableCoroutine { continuation ->
    readBarcodePhoto { code ->
        if (continuation.isActive) continuation.resume(code)
    }
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun readBarcodePhoto(onComplete: (String?) -> Unit): Unit = js(
    """{ const read = globalThis.hudaReadBarcodePhoto; if (read) read(onComplete); else onComplete(null); }""",
)
