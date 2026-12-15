package org.ferdidrgn.hudaquran.notifications

import androidx.compose.runtime.Composable

// The website has no reminder scheduler; never report a nonfunctional opt-in as enabled.
@Composable
actual fun rememberNotificationPermissionRequest(): (onResult: (Boolean) -> Unit) -> Unit = { onResult ->
    onResult(false)
}

@Composable
actual fun notificationPermissionGranted(): Boolean = false
