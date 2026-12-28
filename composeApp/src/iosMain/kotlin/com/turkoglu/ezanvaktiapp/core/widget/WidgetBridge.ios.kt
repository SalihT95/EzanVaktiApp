package com.turkoglu.ezanvaktiapp.core.widget

import androidx.compose.runtime.Composable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import platform.Foundation.NSDateComponents
import platform.Foundation.NSUserDefaults
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionBadge
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNUserNotificationCenter

private const val IOS_APP_GROUP_ID = "group.com.turkoglu.ezanvaktikuran"
private const val IOS_WIDGET_SNAPSHOT_KEY = "ezan_vakti_widget_snapshot_json"

private val iosWidgetJson = Json { ignoreUnknownKeys = true }

@Composable
actual fun rememberNotificationPermissionRequester(
    onPermissionResult: (granted: Boolean) -> Unit
): () -> Unit {
    return {
        val center = UNUserNotificationCenter.currentNotificationCenter()
        val options = UNAuthorizationOptionAlert or UNAuthorizationOptionSound or UNAuthorizationOptionBadge
        center.requestAuthorizationWithOptions(options) { granted, _ ->
            onPermissionResult(granted)
        }
    }
}

class IosWidgetAndNotificationBridge : WidgetAndNotificationBridge {

    override fun syncSnapshot(snapshot: WidgetSnapshot) {
        val encoded = iosWidgetJson.encodeToString(snapshot)
        // Persist in App Group for WidgetKit Extension, and standardUserDefaults as fallback
        NSUserDefaults(suiteName = IOS_APP_GROUP_ID)?.setObject(encoded, forKey = IOS_WIDGET_SNAPSHOT_KEY)
        NSUserDefaults.standardUserDefaults.setObject(encoded, forKey = IOS_WIDGET_SNAPSHOT_KEY)

        scheduleLocalPrayerNotifications(snapshot)
    }

    private fun scheduleLocalPrayerNotifications(snapshot: WidgetSnapshot) {
        val center = UNUserNotificationCenter.currentNotificationCenter()
        center.removeAllPendingNotificationRequests()

        if (!snapshot.prayerAlertsEnabled && !snapshot.prePrayerReminderEnabled) return

        val prayers = listOf(
            "İmsak" to snapshot.fajr,
            "Öğle" to snapshot.dhuhr,
            "İkindi" to snapshot.asr,
            "Akşam" to snapshot.maghrib,
            "Yatsı" to snapshot.isha
        )

        prayers.forEach { (name, timeStr) ->
            val parts = timeStr.substringBefore(" ").trim().split(":")
            if (parts.size < 2) return@forEach
            val hour = parts[0].toIntOrNull() ?: return@forEach
            val minute = parts[1].toIntOrNull() ?: return@forEach

            if (snapshot.prayerAlertsEnabled) {
                scheduleDaily(
                    center = center,
                    id = "prayer_main_$name",
                    title = "$name Vakti Girdi",
                    body = "$name namazı vakti ($timeStr) girdi.",
                    hour = hour,
                    minute = minute
                )
            }

            if (snapshot.prePrayerReminderEnabled) {
                val totalMin = ((hour * 60 + minute - 15) + 1440) % 1440
                scheduleDaily(
                    center = center,
                    id = "prayer_pre_$name",
                    title = "$name Vaktine 15 Dakika Kaldı",
                    body = "Vakit saati: $timeStr",
                    hour = totalMin / 60,
                    minute = totalMin % 60
                )
            }
        }
    }

    private fun scheduleDaily(
        center: UNUserNotificationCenter,
        id: String,
        title: String,
        body: String,
        hour: Int,
        minute: Int
    ) {
        val content = UNMutableNotificationContent().apply {
            setTitle(title)
            setBody(body)
            setSound(UNNotificationSound.defaultSound())
        }
        val dateComponents = NSDateComponents().apply {
            setHour(hour.toLong())
            setMinute(minute.toLong())
        }
        val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(
            dateComponents = dateComponents,
            repeats = true
        )
        val request = UNNotificationRequest.requestWithIdentifier(
            identifier = id,
            content = content,
            trigger = trigger
        )
        center.addNotificationRequest(request, withCompletionHandler = null)
    }
}
