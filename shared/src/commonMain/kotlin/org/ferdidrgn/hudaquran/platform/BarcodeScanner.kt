package org.ferdidrgn.hudaquran.platform

/** Opens the platform barcode scanner after an explicit tap. Returns the scanned raw value. */
expect suspend fun scanProductBarcode(): String?

expect fun isProductBarcodeScannerAvailable(): Boolean
