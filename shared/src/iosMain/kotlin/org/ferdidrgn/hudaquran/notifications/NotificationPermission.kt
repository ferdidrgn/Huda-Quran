package org.ferdidrgn.hudaquran.notifications

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNAuthorizationStatusProvisional
import platform.UserNotifications.UNAuthorizationStatusEphemeral
import platform.UserNotifications.UNUserNotificationCenter
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

private var notificationPermissionRevision by mutableStateOf(0)

@Composable
actual fun rememberNotificationPermissionRequest(): (onResult: (Boolean) -> Unit) -> Unit = { onResult ->
    UNUserNotificationCenter.currentNotificationCenter().requestAuthorizationWithOptions(
        UNAuthorizationOptionAlert or UNAuthorizationOptionSound,
    ) { granted, _ ->
        dispatch_async(dispatch_get_main_queue()) {
            notificationPermissionRevision++
            onResult(granted)
        }
    }
}

@Composable
actual fun notificationPermissionGranted(): Boolean {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val revision = notificationPermissionRevision
    var granted by remember { mutableStateOf(false) }
    DisposableEffect(lifecycle, revision) {
        var active = true
        fun refresh() {
            UNUserNotificationCenter.currentNotificationCenter().getNotificationSettingsWithCompletionHandler { settings ->
                val status = settings?.authorizationStatus
                val allowed = status == UNAuthorizationStatusAuthorized ||
                    status == UNAuthorizationStatusProvisional || status == UNAuthorizationStatusEphemeral
                dispatch_async(dispatch_get_main_queue()) {
                    if (active) granted = allowed
                }
            }
        }
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refresh()
        }
        lifecycle.addObserver(observer)
        refresh()
        onDispose {
            active = false
            lifecycle.removeObserver(observer)
        }
    }
    return granted
}
