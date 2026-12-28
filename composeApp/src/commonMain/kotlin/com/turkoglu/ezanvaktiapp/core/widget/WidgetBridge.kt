package com.turkoglu.ezanvaktiapp.core.widget

import androidx.compose.runtime.Composable
import kotlinx.serialization.Serializable

@Serializable
data class WidgetSnapshot(
    val displayLocation: String = "İstanbul, TR",
    val dateIso: String = "",
    val fajr: String = "05:30",
    val sun: String = "07:00",
    val dhuhr: String = "13:05",
    val asr: String = "15:40",
    val maghrib: String = "18:05",
    val isha: String = "19:25",
    val dailyVerseText: String = "Bilesiniz ki, kalpler ancak Allah'ı anmakla huzur bulur.",
    val dailyVerseRef: String = "Ra'd Suresi, 28",
    val dailyVerseSurahNumber: Int = 13,
    val notificationWidgetEnabled: Boolean = false,
    val showVerseOnLockScreen: Boolean = true,
    val prayerAlertsEnabled: Boolean = true,
    val prePrayerReminderEnabled: Boolean = false
)

interface WidgetAndNotificationBridge {
    fun syncSnapshot(snapshot: WidgetSnapshot)
}

@Composable
expect fun rememberNotificationPermissionRequester(
    onPermissionResult: (granted: Boolean) -> Unit
): () -> Unit
