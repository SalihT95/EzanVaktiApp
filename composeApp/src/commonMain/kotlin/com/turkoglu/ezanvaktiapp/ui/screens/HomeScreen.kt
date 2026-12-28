package com.turkoglu.ezanvaktiapp.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.turkoglu.ezanvaktiapp.core.location.rememberLocationPermissionRequester
import com.turkoglu.ezanvaktiapp.core.presentation.AccentGold
import com.turkoglu.ezanvaktiapp.core.presentation.PrimaryEmerald
import com.turkoglu.ezanvaktiapp.core.presentation.PrimaryEmeraldLight
import com.turkoglu.ezanvaktiapp.data.local.seed.CityCatalog
import com.turkoglu.ezanvaktiapp.domain.model.PrayerName
import com.turkoglu.ezanvaktiapp.domain.model.PrayerTimes
import com.turkoglu.ezanvaktiapp.ui.viewmodel.HomeUiState

@Composable
fun HomeScreen(
    state: HomeUiState,
    onRefresh: () -> Unit,
    onSelectManualCity: (String) -> Unit,
    onLocationPermissionResult: (Boolean) -> Unit,
    onOpenLocationPicker: () -> Unit,
    onDismissLocationPicker: () -> Unit,
    onOpenMonthlyTimes: () -> Unit,
    onOpenDailyReading: (Int) -> Unit,
    onOpenQuranSurah: (Int) -> Unit,
    onOpenTefsir: () -> Unit,
    onOpenTefsirDetail: (Int) -> Unit,
    onOpenHadith: () -> Unit,
    onOpenHadithDetail: (Int) -> Unit,
    onShuffleDailyPair: () -> Unit,
    onOpenTracking: () -> Unit,
    modifier: Modifier = Modifier
) {
    val requestLocationPermission = rememberLocationPermissionRequester(
        onPermissionResult = onLocationPermissionResult
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenLocationPicker() }
                        .padding(vertical = 4.dp, horizontal = 2.dp)
                ) {
                    Text(
                        text = "Selamün Aleyküm",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Konum değiştir",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = state.displayLocationLabel,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (state.useGpsLocation) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "GPS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        IconButton(onClick = onOpenTracking) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "İbadet Takibi",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        IconButton(onClick = onRefresh, enabled = !state.isRefreshing) {
                            if (state.isRefreshing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Vakitleri Güncelle",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Hero Countdown Card
        item {
            HeroNextPrayerCard(state = state)
        }

        // 3. Non-Scrolling 6 Prayer Times Grid + Extra Prayer Times (İşrak, Kerahat, Evvâbîn, Teheccüd)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Namaz Vakitleri",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    TextButton(onClick = onOpenMonthlyTimes) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Aylık İmsakiye", fontWeight = FontWeight.SemiBold)
                    }
                }

                state.todayPrayerTimes?.let { times ->
                    PrayerTimesSixGrid(
                        prayerTimes = times,
                        activeNextPrayer = state.nextPrayerInfo?.prayerName
                    )
                    ExtraPrayerTimesCard(prayerTimes = times)
                }
            }
        }

        // 4. Quick Access: Tefsir & Hadis (Offline Ready)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "İlim & Tefekkür",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = "Çevrimdışı Hazır",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickFeatureCard(
                        title = "Tefsir",
                        subtitle = "${state.tefsirCount.coerceAtLeast(20)} Sure & Ayet Açıklaması",
                        badgeText = "İnternetsiz",
                        accentColor = PrimaryEmerald,
                        onClick = onOpenTefsir,
                        modifier = Modifier.weight(1f)
                    )
                    QuickFeatureCard(
                        title = "Hadis-i Şerif",
                        subtitle = "${state.hadithCount.coerceAtLeast(25)} Sahih Hadis Seçkisi",
                        badgeText = "İnternetsiz",
                        accentColor = Color(0xFF9C7B16),
                        onClick = onOpenHadith,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 5. Daily Quran Goal Card
        item {
            val progress = (state.lastReadPage / 604f).coerceIn(0.01f, 1f)
            val percent = (progress * 100).toInt().coerceAtLeast(1)

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Günlük Kur'an Hedefi",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${state.lastReadSurahName} Suresi • Sayfa ${state.lastReadPage} / 604",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "%$percent",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = PrimaryEmerald,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Button(
                        onClick = { onOpenQuranSurah(state.lastReadSurahNumber) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryEmerald,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "Okumaya Devam Et",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // 6. Daily Habit Card: "Günün Okuması" (Kur'an + Tefsir + Bağlamlı Hadis + 7-Day Dots)
        state.dailySpiritualPair?.let { pair ->
            item {
                Card(
                    onClick = { onOpenDailyReading(state.dailyShuffleSalt) },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        width = if (state.readingConsistency.isTodayCompleted) 1.5.dp else 1.dp,
                        color = if (state.readingConsistency.isTodayCompleted) PrimaryEmerald else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Header Row with Shared Context Badge & Shuffle Button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "GÜNÜN OKUMASI",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (state.readingConsistency.isTodayCompleted) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = PrimaryEmerald
                                        ) {
                                            Text(
                                                text = "Tamamlandı ✓",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = "Konu: ${pair.sharedTheme}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            IconButton(
                                onClick = onShuffleDailyPair,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Farklı bir konu getir",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // Peaceful 7-day dots (no flames!)
                        WeeklyReadingDotsStrip(summary = state.readingConsistency)

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

                        // Tefsir & Quran Section
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                .clickable { onOpenDailyReading(state.dailyShuffleSalt) }
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "1. KUR'AN & 2. TEFSİR • ${pair.tefsir.surahName} (${pair.tefsir.ayahRange})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = pair.tefsir.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = pair.tefsir.tefsirText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Context-Matched Hadith Section
                        Surface(
                            onClick = { onOpenHadithDetail(pair.relatedHadith.id) },
                            shape = RoundedCornerShape(14.dp),
                            color = AccentGold.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, AccentGold.copy(alpha = 0.35f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "3. BAĞLAMLI HADİS-İ ŞERİF • ${pair.relatedHadith.category.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF9C7B16)
                                )
                                Text(
                                    text = "\"${pair.relatedHadith.turkishText}\"",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${pair.relatedHadith.narrator} • ${pair.relatedHadith.source}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Button(
                            onClick = { onOpenDailyReading(state.dailyShuffleSalt) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryEmerald,
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                text = if (state.readingConsistency.isTodayCompleted) {
                                    "Bugünün Okumasını Tekrar Aç"
                                } else {
                                    "Günün Okumasına Başla (Kur'an • Tefsir • Hadis)"
                                },
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (state.showLocationPicker) {
        LocationPickerDialog(
            isFirstLaunch = state.isFirstLaunchLocationPrompt,
            selectedCity = state.selectedCity,
            useGpsLocation = state.useGpsLocation,
            isDetectingLocation = state.isDetectingLocation,
            statusMessage = state.locationStatusMessage,
            onRequestGps = requestLocationPermission,
            onSelectCity = onSelectManualCity,
            onDismiss = onDismissLocationPicker
        )
    }
}

@Composable
fun LocationPickerDialog(
    isFirstLaunch: Boolean,
    selectedCity: String,
    useGpsLocation: Boolean,
    isDetectingLocation: Boolean,
    statusMessage: String?,
    onRequestGps: () -> Unit,
    onSelectCity: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredCities = remember(searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            CityCatalog.cities
        } else {
            CityCatalog.cities.filter { city ->
                city.name.contains(q, ignoreCase = true) ||
                    city.apiName.contains(q, ignoreCase = true) ||
                    city.country.contains(q, ignoreCase = true)
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (isFirstLaunch) "Konumunuzu Belirleyin" else "Konum Seçimi",
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "İl ve ilçenize göre en doğru ezan vakitleri için GPS kullanabilir veya 81 ilden seçebilirsiniz.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // GPS Auto-Detect Button
                Button(
                    onClick = onRequestGps,
                    enabled = !isDetectingLocation,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryEmerald,
                        contentColor = Color.White
                    )
                ) {
                    if (isDetectingLocation) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Konum Bulunuyor...")
                    } else {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (useGpsLocation) "GPS Konumunu Güncelle (İl / İlçe)"
                            else "GPS ile Otomatik Bul (İl / İlçe)",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (!statusMessage.isNullOrBlank()) {
                    Text(
                        text = statusMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("81 il veya şehir ara...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Temizle")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                LazyColumn(
                    modifier = Modifier.height(250.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(filteredCities, key = { "${it.name}_${it.country}" }) { city ->
                        val isSelected = !useGpsLocation && city.name == selectedCity
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                    else Color.Transparent
                                )
                                .clickable { onSelectCity(city.name) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${city.name} (${countryShortCode(city.country)})",
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurface
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isFirstLaunch) "Şimdilik $selectedCity" else "Kapat")
            }
        }
    )
}

@Composable
private fun HeroNextPrayerCard(state: HomeUiState) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(PrimaryEmerald, PrimaryEmeraldLight, Color(0xFF2B684E))
                )
            )
            .padding(22.dp)
    ) {
        if (state.isLoading && state.todayPrayerTimes == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color.White)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = "SONRAKİ VAKİT",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFC8EFE0),
                            letterSpacing = 1.sp
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = state.nextPrayerInfo?.prayerName?.displayName ?: "Vakit",
                            fontSize = 34.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "Başlangıç ${state.nextPrayerInfo?.prayerTime ?: "--:--"}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFD6F3E8)
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        val isOfflineEst = state.todayPrayerTimes?.isOfflineEstimate == true
                        Surface(
                            color = Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, AccentGold.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = if (isOfflineEst) "Çevrimdışı Hesap" else "Diyanet Uyumlu",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFF9E5A5),
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        val hijri = state.todayPrayerTimes?.hijriDate.orEmpty()
                        if (hijri.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = hijri,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                Column {
                    Text(
                        text = "Kalan Süre",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFC8EFE0)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = state.nextPrayerInfo?.formattedCountdown ?: "--:--:--",
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = Color.White,
                        letterSpacing = 2.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun PrayerTimesSixGrid(
    prayerTimes: PrayerTimes,
    activeNextPrayer: PrayerName?
) {
    val firstRow = listOf(
        PrayerName.FAJR to prayerTimes.fajr,
        PrayerName.SUN to prayerTimes.sun,
        PrayerName.DHUHR to prayerTimes.dhuhr
    )
    val secondRow = listOf(
        PrayerName.ASR to prayerTimes.asr,
        PrayerName.MAGHRIB to prayerTimes.maghrib,
        PrayerName.ISHA to prayerTimes.isha
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(firstRow, secondRow).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { (name, time) ->
                    val isNext = name == activeNextPrayer
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = if (isNext) PrimaryEmerald else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (isNext) 1.5.dp else 1.dp,
                            color = if (isNext) AccentGold else MaterialTheme.colorScheme.outline
                        ),
                        shadowElevation = if (isNext) 3.dp else 0.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = name.displayName,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isNext) Color(0xFFF6E3A1) else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium
                            )
                            Text(
                                text = time,
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = if (isNext) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExtraPrayerTimesCard(prayerTimes: PrayerTimes) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        onClick = { expanded = !expanded },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Diğer Vakitler",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "İşrak ${prayerTimes.ishraqStart} • Evvâbîn ${prayerTimes.maghrib} • Teheccüd ${prayerTimes.teheccudStart}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expanded) "Daralt" else "Genişlet",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    ExtraTimeDetailRow(
                        title = "İşrak & Kuşluk (Duhâ)",
                        subtitle = "Güneşten ~45 dk sonra başlayan nafile vakit",
                        timeText = prayerTimes.duhaRange
                    )
                    ExtraTimeDetailRow(
                        title = "İstivâ (Kerahat)",
                        subtitle = "Öğle ezanından önceki ~45 dk kerahat vakti",
                        timeText = prayerTimes.kerahatRange
                    )
                    ExtraTimeDetailRow(
                        title = "Evvâbîn Vakti",
                        subtitle = "Akşam ile Yatsı arasındaki nafile namaz vakti",
                        timeText = prayerTimes.evvabinRange
                    )
                    ExtraTimeDetailRow(
                        title = "Gece Yarısı (Nısf-ı Leyl)",
                        subtitle = "Akşam ile İmsak arasının tam orta noktası",
                        timeText = prayerTimes.midnightDisplay
                    )
                    ExtraTimeDetailRow(
                        title = "Teheccüd / Seher",
                        subtitle = "Gecenin son üçte biri — dua ve teheccüd vakti",
                        timeText = prayerTimes.teheccudRange
                    )
                }
            }
        }
    }
}

@Composable
private fun ExtraTimeDetailRow(
    title: String,
    subtitle: String,
    timeText: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(8.dp))
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Text(
                text = timeText,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun QuickFeatureCard(
    title: String,
    subtitle: String,
    badgeText: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = accentColor.copy(alpha = 0.14f)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun countryShortCode(country: String): String = when (country) {
    "Turkey" -> "TR"
    "Saudi Arabia" -> "SA"
    "Germany" -> "DE"
    "United Kingdom" -> "UK"
    "France" -> "FR"
    "Netherlands" -> "NL"
    "Azerbaijan" -> "AZ"
    "Cyprus" -> "KKTC"
    "Palestine" -> "PS"
    else -> country.take(2).uppercase()
}
