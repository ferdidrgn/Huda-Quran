package org.ferdidrgn.hudaquran.notifications

import platform.Foundation.NSDate
import platform.Foundation.timeIntervalSince1970
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNAuthorizationStatusProvisional
import platform.UserNotifications.UNAuthorizationStatusEphemeral
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNTimeIntervalNotificationTrigger
import platform.UserNotifications.UNUserNotificationCenter

/**
 * Local notifications through the system notification center. The planner already caps the plan
 * at 60 requests (iOS keeps at most 64 pending per app); each re-plan replaces the previous set.
 */
actual class PrayerNotificationScheduler actual constructor() {
    private val center get() = UNUserNotificationCenter.currentNotificationCenter()

    actual fun schedule(reminders: List<Reminder>) {
        // Scheduling also runs on app open: only the settings opt-in may request permission.
        center.getNotificationSettingsWithCompletionHandler { settings ->
            val status = settings?.authorizationStatus
            if (status != UNAuthorizationStatusAuthorized && status != UNAuthorizationStatusProvisional &&
                status != UNAuthorizationStatusEphemeral) return@getNotificationSettingsWithCompletionHandler
            center.removeAllPendingNotificationRequests()
            val nowMillis = NSDate().timeIntervalSince1970 * 1000.0
            reminders.filter { it.scheduleNotification }.forEach { reminder ->
                val seconds = (reminder.atEpochMillis - nowMillis) / 1000.0
                if (seconds < 1.0) return@forEach
                val content = UNMutableNotificationContent().apply {
                    setTitle(reminder.title)
                    setBody(reminder.body)
                    setSound(UNNotificationSound.defaultSound)
                }
                val trigger = UNTimeIntervalNotificationTrigger.triggerWithTimeInterval(seconds, repeats = false)
                val request = UNNotificationRequest.requestWithIdentifier("huda_${reminder.id}", content, trigger)
                center.addNotificationRequest(request, withCompletionHandler = null)
            }
        }
    }

    actual fun cancelAll() {
        center.removeAllPendingNotificationRequests()
    }

    actual fun preview(title: String, body: String) {
        val content = UNMutableNotificationContent().apply {
            setTitle(title)
            setBody(body)
            setSound(UNNotificationSound.defaultSound)
        }
        val trigger = UNTimeIntervalNotificationTrigger.triggerWithTimeInterval(1.0, repeats = false)
        center.addNotificationRequest(
            UNNotificationRequest.requestWithIdentifier("huda_preview", content, trigger),
            withCompletionHandler = null,
        )
    }
}
