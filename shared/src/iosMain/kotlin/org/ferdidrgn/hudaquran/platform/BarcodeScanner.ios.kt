package org.ferdidrgn.hudaquran.platform

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

actual suspend fun scanProductBarcode(): String? = withContext(Dispatchers.Main) {
    IosBarcodeBridge.scan()
}

actual fun isProductBarcodeScannerAvailable(): Boolean = IosBarcodeBridge.isAvailable
