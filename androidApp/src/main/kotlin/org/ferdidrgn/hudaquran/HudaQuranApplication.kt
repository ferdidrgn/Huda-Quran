package org.ferdidrgn.hudaquran

import android.app.Activity
import android.app.Application
import android.os.Bundle
import org.ferdidrgn.hudaquran.ads.AdManager
import org.ferdidrgn.hudaquran.billing.BillingManager
import org.ferdidrgn.hudaquran.operations.AndroidOperationalConfig
import org.ferdidrgn.hudaquran.data.local.AppContextHolder
import org.ferdidrgn.hudaquran.data.local.CurrentActivityHolder
import org.ferdidrgn.hudaquran.ui.theme.applyPendingLauncherIcon

class HudaQuranApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContextHolder.init(this)
        // Only safe window to flip launcher aliases: process was fully dead, no live session.
        applyPendingLauncherIcon(this)
        if (!BuildConfig.IS_TV_BUILD) {
            AndroidOperationalConfig.initialize(this, BuildConfig.DEBUG)
            BillingManager.configure(BuildConfig.REVENUECAT_GOOGLE_KEY)
        }
        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            override fun onActivityResumed(activity: Activity) {
                CurrentActivityHolder.activity = activity
                if (!BuildConfig.IS_TV_BUILD) AdManager.initialize()
            }

            override fun onActivityPaused(activity: Activity) {
                if (CurrentActivityHolder.activity === activity) CurrentActivityHolder.activity = null
            }

            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
            override fun onActivityStarted(activity: Activity) {}
            override fun onActivityStopped(activity: Activity) {}
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {}
        })
    }
}
