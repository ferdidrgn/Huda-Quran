package org.ferdidrgn.hudaquran.notifications

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

private var notificationPermissionRevision by mutableStateOf(0)

@Composable
actual fun rememberNotificationPermissionRequest(): (onResult: (Boolean) -> Unit) -> Unit {
    val context = LocalContext.current
    var pendingResult by remember { mutableStateOf<((Boolean) -> Unit)?>(null) }
    fun finish(granted: Boolean) {
        val callback = pendingResult
        pendingResult = null
        notificationPermissionRevision++
        callback?.invoke(granted)
    }
    val runtimePermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        finish(granted && NotificationManagerCompat.from(context).areNotificationsEnabled())
    }
    val notificationSettings = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        finish(NotificationManagerCompat.from(context).areNotificationsEnabled())
    }
    return request@{ onResult ->
        if (pendingResult != null) return@request
        if (NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            onResult(true)
            return@request
        }
        pendingResult = onResult
        val history = context.getSharedPreferences("huda_notification_permission", Context.MODE_PRIVATE)
        val activity = context.findActivity()
        val runtimeDenied = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        val canAsk = !history.getBoolean("requested", false) ||
            (activity != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
                activity.shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS))
        try {
            if (runtimeDenied && canAsk) {
                history.edit().putBoolean("requested", true).apply()
                runtimePermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                // Previously denied or switched off in system settings: return with the real state.
                val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                } else {
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                        .setData(Uri.fromParts("package", context.packageName, null))
                }
                notificationSettings.launch(intent)
            }
        } catch (_: Exception) {
            finish(false)
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
actual fun notificationPermissionGranted(): Boolean {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val revision = notificationPermissionRevision
    var granted by remember(context) {
        mutableStateOf(NotificationManagerCompat.from(context).areNotificationsEnabled())
    }
    DisposableEffect(context, lifecycle, revision) {
        fun refresh() {
            granted = NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refresh()
        }
        lifecycle.addObserver(observer)
        refresh()
        onDispose { lifecycle.removeObserver(observer) }
    }
    return granted
}
