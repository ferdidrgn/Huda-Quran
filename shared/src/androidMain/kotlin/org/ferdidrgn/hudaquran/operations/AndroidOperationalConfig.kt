package org.ferdidrgn.hudaquran.operations

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings

/** Optional Android provider. Missing Firebase configuration leaves the shared safe defaults. */
object AndroidOperationalConfig {
    private const val TAG = "HudaRemoteConfig"
    private var started = false

    fun initialize(context: Context, debug: Boolean) {
        if (started || FirebaseApp.getApps(context.applicationContext).isEmpty()) return
        started = true
        runCatching {
            val remote = FirebaseRemoteConfig.getInstance()
            val settings = FirebaseRemoteConfigSettings.Builder()
                .setFetchTimeoutInSeconds(5L)
                .setMinimumFetchIntervalInSeconds(if (debug) 0L else 3_600L)
                .build()
            remote.setConfigSettingsAsync(settings).addOnCompleteListener { settingsResult ->
                if (!settingsResult.isSuccessful) Log.w(TAG, "Remote settings unavailable; keeping SDK settings")
                remote.setDefaultsAsync(OperationalConfigKeys.defaults).addOnCompleteListener { defaultsResult ->
                    if (!defaultsResult.isSuccessful) Log.w(TAG, "Remote defaults unavailable; keeping application defaults")
                    publishActivated(remote)
                    remote.fetchAndActivate()
                        .addOnSuccessListener { publishActivated(remote) }
                        .addOnFailureListener { Log.w(TAG, "Remote fetch unavailable; keeping last valid configuration") }
                }
            }
        }.onFailure {
            started = false
            Log.w(TAG, "Remote configuration initialization unavailable")
        }
    }

    private fun publishActivated(remote: FirebaseRemoteConfig) {
        runCatching {
            val values = remote.all.filterKeys { it in OperationalConfigKeys.defaults }
                .mapValues { (_, value) -> value.asString() }
            OperationalConfigStore.applyRemoteValues(values)
        }.onFailure { Log.w(TAG, "Remote configuration could not be read; keeping last valid configuration") }
    }
}
