package com.turkoglu.ezanvaktiapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.turkoglu.ezanvaktiapp.core.presentation.AccentGold
import com.turkoglu.ezanvaktiapp.core.presentation.PrimaryEmerald
import com.turkoglu.ezanvaktiapp.data.repository.ReadingConsistencySummary
import com.turkoglu.ezanvaktiapp.ui.theme.LocalReadingBackground
import com.turkoglu.ezanvaktiapp.ui.viewmodel.DailyReadingUiState

@Composable
fun DailyReadingScreen(
    state: DailyReadingUiState,
    onBack: () -> Unit,
    onSelectTab: (Int) -> Unit,
    onShuffleTopic: () -> Unit,
    onToggleCompleted: () -> Unit,
    onToggleTefsirFavorite: () -> Unit,
    onToggleHadithFavorite: () -> Unit,
    onIncreaseFont: () -> Unit,
    onDecreaseFont: () -> Unit,
    onOpenFullSurahInQuran: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val readingBg = LocalReadingBackground.current
    val pair = state.pair

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(readingBg)
    ) {
        // Top Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Geri",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Column {
                        Text(
                            text = "Günün Okuması",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        pair?.let {
                            Text(
                                text = "Konu: ${it.sharedTheme}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDecreaseFont) {
                        Text("A-", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = onIncreaseFont) {
                        Text("A+", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = onShuffleTopic) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Başka konu getir",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Peaceful 7-Day Consistency Bar (No flames — 7 emerald/gold beads)
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp
        ) {
            WeeklyReadingDotsStrip(
                summary = state.consistency,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            )
        }

        // 3-Step Section Tabs: Kur'an • Tefsir • Hadis
        val tabs = listOf("1. Kur'an", "2. Tefsir", "3. Hadis")
        TabRow(
            selectedTabIndex = state.selectedTabIndex,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = state.selectedTabIndex == index,
                    onClick = { onSelectTab(index) },
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (state.selectedTabIndex == index) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                )
            }
        }

        if (pair == null) return

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (state.selectedTabIndex) {
                // TAB 0: Günün Kur'an Ayetleri (Arapça + Meal + Sureye Git)
                0 -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = PrimaryEmerald)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "GÜNÜN KUR'AN BÖLÜMÜ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFF6E3A1),
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${pair.tefsir.surahName} • Ayet ${pair.tefsir.ayahRange}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = pair.tefsir.title,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFD4F1E5)
                                )
                            }
                        }
                    }

                    if (state.ayahs.isNotEmpty()) {
                        items(state.ayahs, key = { it.numberInQuran }) { ayah ->
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = AccentGold.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = "${ayah.numberInSurah}. Ayet",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF9C7B16),
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Text(
                                        text = "Sayfa ${ayah.page}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = ayah.arabicText,
                                    fontSize = (23f * state.fontScale).sp,
                                    lineHeight = (39f * state.fontScale).sp,
                                    textAlign = TextAlign.End,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = ayah.turkishText,
                                    fontSize = (15.5f * state.fontScale).sp,
                                    lineHeight = (24f * state.fontScale).sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                            }
                        }
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onSelectTab(1) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PrimaryEmerald,
                                    contentColor = Color.White
                                )
                            ) {
                                Text("2. Adım: Tefsiri Oku", fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                            }

                            OutlinedButton(
                                onClick = { onOpenFullSurahInQuran(pair.tefsir.surahNumber) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("${pair.tefsir.surahName} Tamamını Kur'an'da Aç")
                            }
                        }
                    }
                }

                // TAB 1: Günün Tefsiri
                1 -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = pair.tefsir.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = onToggleTefsirFavorite) {
                                Icon(
                                    imageVector = if (pair.tefsir.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Tefsiri favorile",
                                    tint = if (pair.tefsir.isFavorite) AccentGold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    item {
                        Text(
                            text = pair.tefsir.tefsirText,
                            fontSize = (16f * state.fontScale).sp,
                            lineHeight = (27f * state.fontScale).sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Nüzul Ortamı ve Bağlam",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = pair.tefsir.revelationContext,
                                    fontSize = (14.5f * state.fontScale).sp,
                                    lineHeight = (22f * state.fontScale).sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (pair.tefsir.keyLessons.isNotEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = AccentGold.copy(alpha = 0.12f)),
                                border = BorderStroke(1.dp, AccentGold.copy(alpha = 0.3f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Öne Çıkan Dersler",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF9C7B16)
                                    )
                                    pair.tefsir.keyLessons.forEach { lesson ->
                                        Text(
                                            text = "• $lesson",
                                            fontSize = (14.5f * state.fontScale).sp,
                                            lineHeight = (22f * state.fontScale).sp,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = { onSelectTab(2) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryEmerald,
                                contentColor = Color.White
                            )
                        ) {
                            Text("3. Adım: Bağlamlı Hadisi Oku", fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                // TAB 2: Bağlamlı Hadis + Günlük Okumayı Tamamla
                2 -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, AccentGold.copy(alpha = 0.45f))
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
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = AccentGold.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = "BAĞLAMLI HADİS • ${pair.relatedHadith.category.uppercase()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF9C7B16),
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = onToggleHadithFavorite,
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (pair.relatedHadith.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                            contentDescription = "Hadisi favorile",
                                            tint = if (pair.relatedHadith.isFavorite) AccentGold else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Text(
                                    text = pair.relatedHadith.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = pair.relatedHadith.arabicText,
                                    fontSize = (21f * state.fontScale).sp,
                                    lineHeight = (35f * state.fontScale).sp,
                                    textAlign = TextAlign.End,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                                Text(
                                    text = "\"${pair.relatedHadith.turkishText}\"",
                                    fontSize = (16f * state.fontScale).sp,
                                    lineHeight = (25f * state.fontScale).sp,
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )

                                Text(
                                    text = "Ravi: ${pair.relatedHadith.narrator}\nKaynak: ${pair.relatedHadith.source}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = PrimaryEmerald.copy(alpha = 0.08f)),
                            border = BorderStroke(1.dp, PrimaryEmerald.copy(alpha = 0.22f))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Kısa Hikmet ve Açıklama",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = pair.relatedHadith.explanation,
                                    fontSize = (15f * state.fontScale).sp,
                                    lineHeight = (23f * state.fontScale).sp,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                    }
                }
            }

            // Completion Button visible at the bottom of any tab
            item {
                Spacer(Modifier.height(4.dp))
                val done = state.consistency.isTodayCompleted
                Button(
                    onClick = onToggleCompleted,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (done) PrimaryEmerald else AccentGold,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (done) "Bugünkü Okuma Tamamlandı ✓" else "Bugünün Okumasını Tamamladım",
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

/**
 * Peaceful 7-day consistency indicator (emerald/gold beads — zero flame icons).
 */
@Composable
fun WeeklyReadingDotsStrip(
    summary: ReadingConsistencySummary,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (summary.consecutiveDays > 0) {
                    "${summary.consecutiveDays} Günlük İstikrar"
                } else {
                    "Günlük Okuma İstikrarı"
                },
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Son 30 günde ${summary.completedLast30Days} gün",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            summary.currentWeekDots.forEach { dot ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = when {
                            dot.isCompleted -> PrimaryEmerald
                            dot.isToday -> AccentGold.copy(alpha = 0.2f)
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        },
                        border = when {
                            dot.isToday -> BorderStroke(1.5.dp, AccentGold)
                            dot.isCompleted -> BorderStroke(1.dp, AccentGold.copy(alpha = 0.6f))
                            else -> null
                        },
                        modifier = Modifier.size(26.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (dot.isCompleted) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Tamamlandı",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = dot.shortLabel,
                        fontSize = 10.sp,
                        fontWeight = if (dot.isToday) FontWeight.Bold else FontWeight.Medium,
                        color = if (dot.isToday) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
