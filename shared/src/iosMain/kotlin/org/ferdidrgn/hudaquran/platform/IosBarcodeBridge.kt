package org.ferdidrgn.hudaquran.platform

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull

interface IosBarcodePhotoPicker {
    fun presentBarcodePhotoPicker(requestId: Int)
    fun dismissBarcodePhotoPicker(requestId: Int)
}

/** Swift supplies the system photo picker for the Compose view currently on screen. */
object IosBarcodeBridge {
    private var picker: IosBarcodePhotoPicker? = null
    private var sequence = 0
    private var pending: Pair<Int, CompletableDeferred<String?>>? = null

    val isAvailable: Boolean get() = picker != null

    fun install(picker: IosBarcodePhotoPicker) {
        if (this.picker !== picker) pending?.let { request ->
            pending = null
            this.picker?.dismissBarcodePhotoPicker(request.first)
            request.second.complete(null)
        }
        this.picker = picker
    }

    fun uninstall(picker: IosBarcodePhotoPicker) {
        if (this.picker !== picker) return
        this.picker = null
        pending?.let { request ->
            pending = null
            picker.dismissBarcodePhotoPicker(request.first)
            request.second.complete(null)
        }
    }

    fun finish(requestId: Int, rawValue: String?) {
        val request = pending ?: return
        if (request.first == requestId) request.second.complete(rawValue)
    }

    internal suspend fun scan(): String? {
        val currentPicker = picker ?: return null
        if (pending != null) return null
        val request = ++sequence to CompletableDeferred<String?>()
        pending = request
        return try {
            currentPicker.presentBarcodePhotoPicker(request.first)
            withTimeoutOrNull(90_000) { request.second.await() }
        } finally {
            if (pending === request) {
                pending = null
                currentPicker.dismissBarcodePhotoPicker(request.first)
            }
        }
    }
}
