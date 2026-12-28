package com.turkoglu.ezanvaktiapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.turkoglu.ezanvaktiapp.core.location.rememberLocationPermissionRequester
import com.turkoglu.ezanvaktiapp.core.widget.rememberNotificationPermissionRequester
import com.turkoglu.ezanvaktiapp.core.presentation.AccentGold
import com.turkoglu.ezanvaktiapp.core.presentation.PrimaryEmerald
import com.turkoglu.ezanvaktiapp.domain.model.PrayerName
import com.turkoglu.ezanvaktiapp.domain.model.ThemeMode
import com.turkoglu.ezanvaktiapp.ui.viewmodel.SettingsUiState
import com.turkoglu.ezanvaktiapp.ui.viewmodel.TrackingUiState

@Composable
fun TrackingScreen(
    state: TrackingUiState,
    onTogglePrayer: (PrayerName) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tracking = state.todayTracking
    val times = state.todayPrayerTimes
    val items = listOf(
        Triple(PrayerName.FAJR, times?.fajr ?: "--:--", tracking.fajrDone),
        Triple(PrayerName.DHUHR, times?.dhuhr ?: "--:--", tracking.dhuhrDone),
        Triple(PrayerName.ASR, times?.asr ?: "--:--", tracking.asrDone),
        Triple(PrayerName.MAGHRIB, times?.maghrib ?: "--:--", tracking.maghribDone),
        Triple(PrayerName.ISHA, times?.isha ?: "--:--", tracking.ishaDone)
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Geri",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Column {
                    Text(
                        text = "İbadet Takibi",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Bugün (${state.todayDateIso}) • Çevrimdışı Kayıt",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Daily summary card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PrimaryEmerald)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Bugünkü Namazlar",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${tracking.completedCount} / 5",
                            style = MaterialTheme.typography.titleLarge,
                            color = AccentGold,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    LinearProgressIndicator(
                        progress = { tracking.completedCount / 5f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = AccentGold,
                        trackColor = Color.White.copy(alpha = 0.2f)
                    )
                    Text(
                        text = "Son 30 günde toplam ${state.totalPrayersCompletedLast30Days} vakit • ${state.fullDaysCountLast30Days} tam gün",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD6F3E8)
                    )
                }
            }
        }

        items.forEach { (prayerName, timeStr, isDone) ->
            item(key = prayerName.name) {
                Card(
                    onClick = { onTogglePrayer(prayerName) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        width = if (isDone) 1.5.dp else 1.dp,
                        color = if (isDone) PrimaryEmerald else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (prayerName == PrayerName.FAJR) "Sabah / İmsak" else prayerName.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = timeStr,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = if (isDone) PrimaryEmerald else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(32.dp)
                        ) {
                            if (isDone) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Kılındı",
                                    tint = Color.White,
                                    modifier = Modifier.padding(6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onSelectCity: (String) -> Unit,
    onLocationPermissionResult: (Boolean) -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
    onTogglePrayerAlerts: (Boolean) -> Unit,
    onTogglePreReminder: (Boolean) -> Unit,
    onToggleDailyQuote: (Boolean) -> Unit,
    onToggleNotificationWidget: (Boolean) -> Unit,
    onToggleLockScreenVerse: (Boolean) -> Unit,
    onSyncNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showLocationDialog by remember { mutableStateOf(false) }
    val requestLocationPermission = rememberLocationPermissionRequester(
        onPermissionResult = onLocationPermissionResult
    )
    var pendingNotificationAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    val requestNotificationPermission = rememberNotificationPermissionRequester { granted ->
        if (granted) {
            pendingNotificationAction?.invoke()
        }
        pendingNotificationAction = null
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Ayarlar",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Şehir, görünüm ve çevrimdışı veri tercihleri",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Location & Offline Sync Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showLocationDialog = true }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column {
                                Text(
                                    text = if (state.preferences.useGpsLocation) "Seçili Konum (GPS)" else "Seçili Konum (Manuel)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = state.preferences.displayLocationLabel,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Text(
                            text = "Değiştir",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    OutlinedButton(
                        onClick = requestLocationPermission,
                        enabled = !state.isDetectingLocation,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (state.isDetectingLocation) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("GPS Konumu Alınıyor...")
                        } else {
                            Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("GPS ile Bulunduğum İl/İlçeyi Güncelle", fontWeight = FontWeight.SemiBold)
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                    Text(
                        text = "Çevrimdışı Önbellek: ${state.cachedVerifiedDays} günlük doğrulanmış vakit, 114 sure (6.236 ayet meal + el-Muhtasar tefsir) ve 169 açıklamalı hadis cihazda hazır.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Button(
                        onClick = onSyncNow,
                        enabled = !state.isSyncing,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryEmerald,
                            contentColor = Color.White
                        )
                    ) {
                        if (state.isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Güncelleniyor...")
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Aylık Vakitleri Çevrimdışı İndir", fontWeight = FontWeight.SemiBold)
                        }
                    }

                    state.syncMessage?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Theme Selection
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Tema Görünümü",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Uzun okumalar için Göz Dostu Gri veya yeni Antrasit Koyu temayı deneyebilirsiniz.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.chunked(2).forEach { rowModes ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowModes.forEach { mode ->
                                    val swatchColor = when (mode) {
                                        ThemeMode.LIGHT -> Color(0xFFF6F8F7)
                                        ThemeMode.SOFT_GRAY -> Color(0xFFDFE3E1)
                                        ThemeMode.DARK -> Color(0xFF0E1113)
                                        ThemeMode.SYSTEM -> MaterialTheme.colorScheme.primary
                                    }
                                    FilterChip(
                                        selected = state.preferences.themeMode == mode,
                                        onClick = { onSelectTheme(mode) },
                                        modifier = Modifier.weight(1f),
                                        leadingIcon = {
                                            Surface(
                                                shape = CircleShape,
                                                color = swatchColor,
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                                modifier = Modifier.size(14.dp)
                                            ) {}
                                        },
                                        label = {
                                            Text(
                                                text = mode.label,
                                                maxLines = 1
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Notification & Lock-Screen Widget Preferences
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Bildirim ve Kilit Ekranı Widget'ı",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Kilit ekranında ve bildirim çubuğunda canlı geri sayım ve Günün Ayetini gösterebilirsiniz. Ana ekran widget'larını telefonunuzun Widget menüsünden ekleyebilirsiniz.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
                    )
                    SettingSwitchRow(
                        title = "Bildirim & Kilit Ekranı Vakit Widget'ı",
                        checked = state.preferences.notificationWidgetEnabled,
                        onCheckedChange = { enable ->
                            if (enable) {
                                pendingNotificationAction = { onToggleNotificationWidget(true) }
                                requestNotificationPermission()
                            } else {
                                onToggleNotificationWidget(false)
                            }
                        }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    SettingSwitchRow(
                        title = "Kilit Ekranında Günün Ayetini Göster",
                        checked = state.preferences.showVerseOnLockScreen,
                        onCheckedChange = onToggleLockScreenVerse
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    SettingSwitchRow(
                        title = "Ezan Vakti Uyarıları",
                        checked = state.preferences.prayerAlertsEnabled,
                        onCheckedChange = { enable ->
                            if (enable) {
                                pendingNotificationAction = { onTogglePrayerAlerts(true) }
                                requestNotificationPermission()
                            } else {
                                onTogglePrayerAlerts(false)
                            }
                        }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    SettingSwitchRow(
                        title = "Namaz Öncesi Hatırlatıcı (15 dk)",
                        checked = state.preferences.prePrayerReminderEnabled,
                        onCheckedChange = { enable ->
                            if (enable) {
                                pendingNotificationAction = { onTogglePreReminder(true) }
                                requestNotificationPermission()
                            } else {
                                onTogglePreReminder(false)
                            }
                        }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    SettingSwitchRow(
                        title = "Günlük Ayet & Hadis Bildirimi",
                        checked = state.preferences.dailyQuoteEnabled,
                        onCheckedChange = onToggleDailyQuote
                    )
                }
            }
        }

        // Attributions & Licenses (IslamHouse / QuranEnc / HadeethEnc mandatory credits)
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Kaynaklar ve Lisanslar",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "• Kur'an Meali: Dr. Ali Özek ve diğerleri, sürüm 1.0.1. Metin QuranEnc.com sitesinden alınmıştır.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "• Türkçe Tefsir: el-Muhtasar Tefsiri (Tefsir Kur'an Araştırmaları Merkezi), sürüm 1.1.0. Metin QuranEnc.com sitesinden alınmıştır.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "• Hadis-i Şerifler: Kaynak: HadeethEnc.com (IslamHouse.com ortaklığı).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "• Tüm Kur'an, tefsir ve hadis içerikleri kullanıcılara ücretsiz olarak sunulmaktadır.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // App Version
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Ezan Vakti: Kur'an & Tefsir • v1.0.0",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Çevrimdışı Öncelikli İslami Asistan",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (showLocationDialog) {
        LocationPickerDialog(
            isFirstLaunch = false,
            selectedCity = state.preferences.selectedCity,
            useGpsLocation = state.preferences.useGpsLocation,
            isDetectingLocation = state.isDetectingLocation,
            statusMessage = state.syncMessage,
            onRequestGps = {
                requestLocationPermission()
                showLocationDialog = false
            },
            onSelectCity = { cityName ->
                onSelectCity(cityName)
                showLocationDialog = false
            },
            onDismiss = { showLocationDialog = false }
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
