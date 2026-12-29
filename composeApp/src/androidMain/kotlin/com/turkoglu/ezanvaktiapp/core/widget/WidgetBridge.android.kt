package com.turkoglu.ezanvaktiapp.core.widget

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.SystemClock
import android.view.View
import android.widget.RemoteViews
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.turkoglu.ezanvaktiapp.MainActivity
import com.turkoglu.ezanvaktiapp.R
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.Calendar

@Composable
actual fun rememberNotificationPermissionRequester(
    onPermissionResult: (granted: Boolean) -> Unit
): () -> Unit {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onPermissionResult(granted)
    }

    return {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onPermissionResult(true)
        }
    }
}

private const val PREFS_WIDGET = "ezan_vakti_widget_store"
private const val KEY_SNAPSHOT_JSON = "snapshot_json"
private const val CHANNEL_ONGOING_WIDGET = "ezan_vakti_ongoing_widget"
private const val CHANNEL_PRAYER_ALERTS = "ezan_vakti_prayer_alerts"
private const val ONGOING_NOTIFICATION_ID = 4100
private const val ALERT_NOTIFICATION_BASE_ID = 4200
private const val ACTION_PRAYER_ALERT = "com.turkoglu.ezanvaktikuran.ACTION_PRAYER_ALERT"
private const val EXTRA_PRAYER_NAME = "extra_prayer_name"
private const val EXTRA_PRAYER_TIME = "extra_prayer_time"
private const val EXTRA_IS_PRE_REMINDER = "extra_is_pre_reminder"

private val widgetJson = Json { ignoreUnknownKeys = true }

internal data class ResolvedNextPrayer(
    val name: String,
    val timeText: String,
    val targetEpochMs: Long,
    val chronometerBaseElapsedRealtime: Long
)

internal object AndroidWidgetStore {
    fun save(context: Context, snapshot: WidgetSnapshot) {
        val prefs = context.getSharedPreferences(PREFS_WIDGET, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_SNAPSHOT_JSON, widgetJson.encodeToString(snapshot)).apply()
    }

    fun load(context: Context): WidgetSnapshot {
        val prefs = context.getSharedPreferences(PREFS_WIDGET, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_SNAPSHOT_JSON, null) ?: return WidgetSnapshot()
        return runCatching { widgetJson.decodeFromString<WidgetSnapshot>(raw) }
            .getOrDefault(WidgetSnapshot())
    }

    fun resolveNextPrayer(snapshot: WidgetSnapshot): ResolvedNextPrayer {
        val nowMs = System.currentTimeMillis()
        val entries = listOf(
            "İmsak" to snapshot.fajr,
            "Güneş" to snapshot.sun,
            "Öğle" to snapshot.dhuhr,
            "İkindi" to snapshot.asr,
            "Akşam" to snapshot.maghrib,
            "Yatsı" to snapshot.isha
        )

        for ((name, timeStr) in entries) {
            val cal = parseTodayTime(timeStr) ?: continue
            if (cal.timeInMillis > nowMs) {
                val delta = cal.timeInMillis - nowMs
                return ResolvedNextPrayer(
                    name = name,
                    timeText = timeStr,
                    targetEpochMs = cal.timeInMillis,
                    chronometerBaseElapsedRealtime = SystemClock.elapsedRealtime() + delta
                )
            }
        }

        val tomorrowFajr = parseTodayTime(snapshot.fajr)?.apply {
            add(Calendar.DAY_OF_YEAR, 1)
        } ?: Calendar.getInstance().apply { add(Calendar.HOUR_OF_DAY, 6) }
        val delta = (tomorrowFajr.timeInMillis - nowMs).coerceAtLeast(60_000L)
        return ResolvedNextPrayer(
            name = "İmsak",
            timeText = snapshot.fajr,
            targetEpochMs = tomorrowFajr.timeInMillis,
            chronometerBaseElapsedRealtime = SystemClock.elapsedRealtime() + delta
        )
    }

    fun parseTodayTime(hhMm: String): Calendar? {
        val clean = hhMm.substringBefore(" ").trim()
        val parts = clean.split(":")
        if (parts.size < 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, h)
            set(Calendar.MINUTE, m)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    fun launchAppPendingIntent(context: Context, requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

class AndroidWidgetAndNotificationBridge(
    private val context: Context
) : WidgetAndNotificationBridge {

    override fun syncSnapshot(snapshot: WidgetSnapshot) {
        AndroidWidgetStore.save(context, snapshot)
        refreshAllHomeWidgets(context)
        PrayerNotificationHelper.updateOngoingNotificationWidget(context, snapshot)
        PrayerNotificationHelper.schedulePrayerAlarms(context, snapshot)
    }

    companion object {
        fun refreshAllHomeWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            listOf(
                CompactPrayerWidgetProvider::class.java,
                DailyPrayersWidgetProvider::class.java,
                DailyVerseWidgetProvider::class.java
            ).forEach { clazz ->
                val ids = manager.getAppWidgetIds(ComponentName(context, clazz))
                if (ids.isNotEmpty()) {
                    val intent = Intent(context, clazz).apply {
                        action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                    }
                    context.sendBroadcast(intent)
                }
            }
        }
    }
}

class CompactPrayerWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val snapshot = AndroidWidgetStore.load(context)
        val next = AndroidWidgetStore.resolveNextPrayer(snapshot)
        val clickPi = AndroidWidgetStore.launchAppPendingIntent(context, 101)

        appWidgetIds.forEach { widgetId ->
            val views = RemoteViews(context.packageName, R.layout.widget_compact_prayer).apply {
                setTextViewText(R.id.tv_compact_location, snapshot.displayLocation)
                setTextViewText(R.id.tv_compact_prayer_name, next.name)
                setTextViewText(R.id.tv_compact_prayer_time, next.timeText)
                setChronometer(R.id.chr_compact_countdown, next.chronometerBaseElapsedRealtime, null, true)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    setChronometerCountDown(R.id.chr_compact_countdown, true)
                }
                setOnClickPendingIntent(R.id.widget_compact_root, clickPi)
            }
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }
}

class DailyPrayersWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val snapshot = AndroidWidgetStore.load(context)
        val next = AndroidWidgetStore.resolveNextPrayer(snapshot)
        val clickPi = AndroidWidgetStore.launchAppPendingIntent(context, 102)

        val cells = listOf(
            Triple("İmsak", R.id.cell_w_fajr, R.id.tv_w_fajr_label to (R.id.tv_w_fajr to snapshot.fajr)),
            Triple("Güneş", R.id.cell_w_sun, R.id.tv_w_sun_label to (R.id.tv_w_sun to snapshot.sun)),
            Triple("Öğle", R.id.cell_w_dhuhr, R.id.tv_w_dhuhr_label to (R.id.tv_w_dhuhr to snapshot.dhuhr)),
            Triple("İkindi", R.id.cell_w_asr, R.id.tv_w_asr_label to (R.id.tv_w_asr to snapshot.asr)),
            Triple("Akşam", R.id.cell_w_maghrib, R.id.tv_w_maghrib_label to (R.id.tv_w_maghrib to snapshot.maghrib)),
            Triple("Yatsı", R.id.cell_w_isha, R.id.tv_w_isha_label to (R.id.tv_w_isha to snapshot.isha))
        )

        appWidgetIds.forEach { widgetId ->
            val views = RemoteViews(context.packageName, R.layout.widget_daily_prayers).apply {
                setTextViewText(R.id.tv_daily_next, "${next.name} • ${next.timeText}")
                setTextViewText(R.id.tv_daily_location, "• ${snapshot.displayLocation}")
                setChronometer(R.id.chr_daily_countdown, next.chronometerBaseElapsedRealtime, null, true)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    setChronometerCountDown(R.id.chr_daily_countdown, true)
                }

                cells.forEach { (prayerName, cellId, pair) ->
                    val (labelId, timePair) = pair
                    val (timeId, timeVal) = timePair
                    val isNext = prayerName == next.name
                    setTextViewText(timeId, timeVal)
                    setInt(
                        cellId,
                        "setBackgroundResource",
                        if (isNext) R.drawable.widget_prayer_active_bg else R.drawable.widget_prayer_item_bg
                    )
                    setTextColor(labelId, if (isNext) 0xFFF6E3A1.toInt() else 0xFFB8E4D3.toInt())
                    setTextColor(timeId, if (isNext) 0xFFF6E3A1.toInt() else 0xFFFFFFFF.toInt())
                }

                setOnClickPendingIntent(R.id.widget_daily_root, clickPi)
            }
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }
}

class DailyVerseWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val snapshot = AndroidWidgetStore.load(context)
        val next = AndroidWidgetStore.resolveNextPrayer(snapshot)
        val clickPi = AndroidWidgetStore.launchAppPendingIntent(context, 103)

        appWidgetIds.forEach { widgetId ->
            val views = RemoteViews(context.packageName, R.layout.widget_daily_verse).apply {
                setTextViewText(R.id.tv_verse_next_prayer, "${next.name} • ${next.timeText}")
                setTextViewText(R.id.tv_verse_body, "\"${snapshot.dailyVerseText}\"")
                setTextViewText(R.id.tv_verse_ref, snapshot.dailyVerseRef)
                setOnClickPendingIntent(R.id.widget_verse_root, clickPi)
            }
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }
}

object PrayerNotificationHelper {

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    private fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val ongoingChannel = NotificationChannel(
            CHANNEL_ONGOING_WIDGET,
            "Bildirim & Kilit Ekranı Vakit Widget'ı",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Kilit ekranında ve bildirim çubuğunda canlı vakit sayacı ve günün ayetini gösterir."
            setShowBadge(false)
            lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
        }

        val alertsChannel = NotificationChannel(
            CHANNEL_PRAYER_ALERTS,
            "Ezan Vakti Bildirimleri",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Namaz vakti girdiğinde veya öncesinde hatırlatma bildirimi gönderir."
            lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
        }

        nm.createNotificationChannel(ongoingChannel)
        nm.createNotificationChannel(alertsChannel)
    }

    @SuppressLint("MissingPermission")
    fun updateOngoingNotificationWidget(context: Context, snapshot: WidgetSnapshot) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (!snapshot.notificationWidgetEnabled || !hasNotificationPermission(context)) {
            nm.cancel(ONGOING_NOTIFICATION_ID)
            return
        }

        ensureChannels(context)
        val next = AndroidWidgetStore.resolveNextPrayer(snapshot)
        val clickPi = AndroidWidgetStore.launchAppPendingIntent(context, 201)

        val collapsed = RemoteViews(context.packageName, R.layout.notification_widget_collapsed).apply {
            setTextViewText(R.id.tv_notif_title, "${next.name} • ${next.timeText}")
            setTextViewText(R.id.tv_notif_location, snapshot.displayLocation)
            setChronometer(R.id.chr_notif_countdown, next.chronometerBaseElapsedRealtime, null, true)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                setChronometerCountDown(R.id.chr_notif_countdown, true)
            }
        }

        val notifCells = listOf(
            Triple("İmsak", R.id.cell_n_fajr, R.id.tv_n_fajr_label to (R.id.tv_n_fajr to snapshot.fajr)),
            Triple("Güneş", R.id.cell_n_sun, R.id.tv_n_sun_label to (R.id.tv_n_sun to snapshot.sun)),
            Triple("Öğle", R.id.cell_n_dhuhr, R.id.tv_n_dhuhr_label to (R.id.tv_n_dhuhr to snapshot.dhuhr)),
            Triple("İkindi", R.id.cell_n_asr, R.id.tv_n_asr_label to (R.id.tv_n_asr to snapshot.asr)),
            Triple("Akşam", R.id.cell_n_maghrib, R.id.tv_n_maghrib_label to (R.id.tv_n_maghrib to snapshot.maghrib)),
            Triple("Yatsı", R.id.cell_n_isha, R.id.tv_n_isha_label to (R.id.tv_n_isha to snapshot.isha))
        )
        val activeLabelColor = ContextCompat.getColor(context, R.color.notif_gold)
        val inactiveLabelColor = ContextCompat.getColor(context, R.color.notif_subtitle)
        val activeTimeColor = ContextCompat.getColor(context, R.color.notif_title)
        val inactiveTimeColor = ContextCompat.getColor(context, R.color.notif_body)

        val expanded = RemoteViews(context.packageName, R.layout.notification_widget_expanded).apply {
            setTextViewText(R.id.tv_notif_exp_title, "Sıradaki: ${next.name} • ${next.timeText}")
            setTextViewText(R.id.tv_notif_exp_location, snapshot.displayLocation)
            setChronometer(R.id.chr_notif_exp_countdown, next.chronometerBaseElapsedRealtime, null, true)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                setChronometerCountDown(R.id.chr_notif_exp_countdown, true)
            }
            notifCells.forEach { (prayerName, cellId, pair) ->
                val (labelId, timePair) = pair
                val (timeId, timeVal) = timePair
                val isNext = prayerName == next.name
                setTextViewText(timeId, timeVal)
                setInt(
                    cellId,
                    "setBackgroundResource",
                    if (isNext) R.drawable.notif_active_bg else R.drawable.notif_chip_bg
                )
                setTextColor(labelId, if (isNext) activeLabelColor else inactiveLabelColor)
                setTextColor(timeId, if (isNext) activeTimeColor else inactiveTimeColor)
            }
            if (snapshot.showVerseOnLockScreen && snapshot.dailyVerseText.isNotBlank()) {
                setViewVisibility(R.id.layout_notif_verse, View.VISIBLE)
                setTextViewText(R.id.tv_notif_verse, "\"${snapshot.dailyVerseText}\"")
                setTextViewText(R.id.tv_notif_verse_ref, snapshot.dailyVerseRef)
            } else {
                setViewVisibility(R.id.layout_notif_verse, View.GONE)
            }
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ONGOING_WIDGET)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setCustomContentView(collapsed)
            .setCustomBigContentView(expanded)
            .setContentIntent(clickPi)
            .build()

        nm.notify(ONGOING_NOTIFICATION_ID, notification)
    }

    fun schedulePrayerAlarms(context: Context, snapshot: WidgetSnapshot) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val nowMs = System.currentTimeMillis()

        val prayers = listOf(
            "İmsak" to snapshot.fajr,
            "Öğle" to snapshot.dhuhr,
            "İkindi" to snapshot.asr,
            "Akşam" to snapshot.maghrib,
            "Yatsı" to snapshot.isha
        )

        prayers.forEachIndexed { idx, (name, timeStr) ->
            val cal = AndroidWidgetStore.parseTodayTime(timeStr) ?: return@forEachIndexed
            if (cal.timeInMillis <= nowMs) {
                cal.add(Calendar.DAY_OF_YEAR, 1)
            }

            // Main prayer time alarm
            val mainPi = buildAlarmPendingIntent(context, 300 + idx, name, timeStr, isPreReminder = false)
            if (snapshot.prayerAlertsEnabled || snapshot.notificationWidgetEnabled) {
                scheduleInexactOrExact(alarmManager, cal.timeInMillis, mainPi)
            } else {
                alarmManager.cancel(mainPi)
            }

            // 15-minute pre-prayer reminder alarm
            val prePi = buildAlarmPendingIntent(context, 350 + idx, name, timeStr, isPreReminder = true)
            val preTriggerMs = cal.timeInMillis - 15 * 60 * 1000L
            if (snapshot.prePrayerReminderEnabled && preTriggerMs > nowMs) {
                scheduleInexactOrExact(alarmManager, preTriggerMs, prePi)
            } else {
                alarmManager.cancel(prePi)
            }
        }
    }

    private fun scheduleInexactOrExact(alarmManager: AlarmManager, triggerMs: Long, pi: PendingIntent) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pi)
            } else {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pi)
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pi)
        }
    }

    private fun buildAlarmPendingIntent(
        context: Context,
        requestCode: Int,
        prayerName: String,
        prayerTime: String,
        isPreReminder: Boolean
    ): PendingIntent {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            action = ACTION_PRAYER_ALERT
            putExtra(EXTRA_PRAYER_NAME, prayerName)
            putExtra(EXTRA_PRAYER_TIME, prayerTime)
            putExtra(EXTRA_IS_PRE_REMINDER, isPreReminder)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    @SuppressLint("MissingPermission")
    fun showPrayerEntryAlert(
        context: Context,
        prayerName: String,
        prayerTime: String,
        isPreReminder: Boolean
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannels(context)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val clickPi = AndroidWidgetStore.launchAppPendingIntent(context, 202)

        val title = if (isPreReminder) "$prayerName Vaktine 15 Dakika Kaldı" else "$prayerName Vakti Girdi"
        val body = if (isPreReminder) "Vakit saati: $prayerTime" else "$prayerName namazı vakti ($prayerTime) girdi."

        val notification = NotificationCompat.Builder(context, CHANNEL_PRAYER_ALERTS)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(clickPi)
            .build()

        nm.notify(ALERT_NOTIFICATION_BASE_ID + prayerName.hashCode(), notification)
    }
}

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val snapshot = AndroidWidgetStore.load(context)
        val prayerName = intent.getStringExtra(EXTRA_PRAYER_NAME).orEmpty()
        val prayerTime = intent.getStringExtra(EXTRA_PRAYER_TIME).orEmpty()
        val isPreReminder = intent.getBooleanExtra(EXTRA_IS_PRE_REMINDER, false)

        if (prayerName.isNotBlank()) {
            if ((isPreReminder && snapshot.prePrayerReminderEnabled) ||
                (!isPreReminder && snapshot.prayerAlertsEnabled)
            ) {
                PrayerNotificationHelper.showPrayerEntryAlert(context, prayerName, prayerTime, isPreReminder)
            }
        }

        // Advance widgets & ongoing notification to the next prayer automatically
        AndroidWidgetAndNotificationBridge.refreshAllHomeWidgets(context)
        PrayerNotificationHelper.updateOngoingNotificationWidget(context, snapshot)
        PrayerNotificationHelper.schedulePrayerAlarms(context, snapshot)
    }
}

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == Intent.ACTION_TIME_CHANGED ||
            intent.action == Intent.ACTION_TIMEZONE_CHANGED
        ) {
            val snapshot = AndroidWidgetStore.load(context)
            AndroidWidgetAndNotificationBridge.refreshAllHomeWidgets(context)
            PrayerNotificationHelper.updateOngoingNotificationWidget(context, snapshot)
            PrayerNotificationHelper.schedulePrayerAlarms(context, snapshot)
        }
    }
}
