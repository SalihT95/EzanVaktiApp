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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.turkoglu.ezanvaktiapp.core.presentation.AccentGold
import com.turkoglu.ezanvaktiapp.core.presentation.PrimaryEmerald
import com.turkoglu.ezanvaktiapp.domain.model.PrayerTimes
import kotlinx.datetime.Clock
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@Composable
fun MonthlyPrayerTimesScreen(
    locationLabel: String,
    monthlyTimes: List<PrayerTimes>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val today = remember {
        Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
    }
    val listState = rememberLazyListState()
    var expandedDateIso by remember { mutableStateOf<String?>(today.toString()) }

    val monthTitle = remember(monthlyTimes) {
        val sample = monthlyTimes.firstOrNull()?.date ?: today
        "${turkishMonthName(sample.monthNumber)} ${sample.year}"
    }

    val hijriRange = remember(monthlyTimes) {
        val first = monthlyTimes.firstOrNull()?.hijriDate.orEmpty()
        val last = monthlyTimes.lastOrNull()?.hijriDate.orEmpty()
        when {
            first.isNotBlank() && last.isNotBlank() && first != last -> "$first  •  $last"
            first.isNotBlank() -> first
            else -> ""
        }
    }

    LaunchedEffect(monthlyTimes) {
        val todayIndex = monthlyTimes.indexOfFirst { it.date == today }
        if (todayIndex > 0) {
            listState.scrollToItem((todayIndex - 1).coerceAtLeast(0))
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Surface(
            color = PrimaryEmerald,
            shadowElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Geri",
                            tint = Color.White
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Aylık İmsakiye",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "$locationLabel • $monthTitle",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFD4F1E5)
                        )
                        if (hijriRange.isNotBlank()) {
                            Text(
                                text = hijriRange,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFF6E3A1)
                            )
                        }
                    }
                }
            }
        }

        // Sticky Table Column Headers
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shadowElevation = 1.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tarih",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1.45f)
                )
                listOf("İms", "Gün", "Öğl", "İkn", "Akş", "Yat").forEach { col ->
                    Text(
                        text = col,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        if (monthlyTimes.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "Aylık vakit verisi yükleniyor...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item {
                    Text(
                        text = "İpucu: Bir güne dokunarak İşrak, Kerahat, Evvâbîn ve Teheccüd vakitlerini görebilirsiniz.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }

                itemsIndexed(monthlyTimes, key = { _, item -> item.date.toString() }) { index, day ->
                    val dateIso = day.date.toString()
                    val isToday = day.date == today
                    val isPast = day.date < today
                    val isFriday = day.date.dayOfWeek == DayOfWeek.FRIDAY
                    val isExpanded = expandedDateIso == dateIso

                    ImsakiyeDayRow(
                        day = day,
                        isToday = isToday,
                        isPast = isPast,
                        isFriday = isFriday,
                        isAlternate = index % 2 == 1,
                        isExpanded = isExpanded,
                        onClick = {
                            expandedDateIso = if (isExpanded) null else dateIso
                        }
                    )
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun ImsakiyeDayRow(
    day: PrayerTimes,
    isToday: Boolean,
    isPast: Boolean,
    isFriday: Boolean,
    isAlternate: Boolean,
    isExpanded: Boolean,
    onClick: () -> Unit
) {
    val containerColor = when {
        isToday -> PrimaryEmerald
        isFriday -> AccentGold.copy(alpha = 0.10f)
        isAlternate -> MaterialTheme.colorScheme.surface
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
    }

    val borderStroke = when {
        isToday -> BorderStroke(1.5.dp, AccentGold)
        isFriday -> BorderStroke(1.dp, AccentGold.copy(alpha = 0.45f))
        else -> BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline)
    }

    val primaryText = if (isToday) Color.White else MaterialTheme.colorScheme.onSurface
    val secondaryText = if (isToday) Color(0xFFF6E3A1) else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = borderStroke,
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (isPast && !isExpanded) 0.62f else 1f)
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1.45f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "${day.date.dayOfMonth} ${turkishShortDayName(day.date.dayOfWeek)}",
                        fontSize = 12.sp,
                        fontWeight = if (isToday || isFriday) FontWeight.Bold else FontWeight.SemiBold,
                        color = primaryText,
                        maxLines = 1,
                        softWrap = false
                    )
                    if (isToday) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = AccentGold
                        ) {
                            Text(
                                text = "Bugün",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1F1600),
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    } else if (isFriday) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = AccentGold.copy(alpha = 0.25f)
                        ) {
                            Text(
                                text = "Cuma",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF9C7B16),
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                    if (day.hijriDate.isNotBlank()) {
                        Text(
                            text = day.hijriDate.substringBeforeLast(" "),
                            fontSize = 9.sp,
                            color = secondaryText,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                listOf(day.fajr, day.sun, day.dhuhr, day.asr, day.maghrib, day.isha).forEach { time ->
                    Text(
                        text = time,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                        color = primaryText,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HorizontalDivider(
                        color = if (isToday) Color.White.copy(alpha = 0.2f)
                        else MaterialTheme.colorScheme.outline
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ExtraTimeMiniChip("İşrak / Duhâ", day.duhaRange, isToday, Modifier.weight(1f))
                        Spacer(Modifier.width(6.dp))
                        ExtraTimeMiniChip("Kerahat", day.kerahatRange, isToday, Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ExtraTimeMiniChip("Evvâbîn", day.evvabinRange, isToday, Modifier.weight(1f))
                        Spacer(Modifier.width(6.dp))
                        ExtraTimeMiniChip("Teheccüd", day.teheccudRange, isToday, Modifier.weight(1f))
                    }
                    Text(
                        text = "Gece Yarısı: ${day.midnightDisplay}  •  İlk Üçte Bir: ${day.firstThirdDisplay}",
                        style = MaterialTheme.typography.labelSmall,
                        color = secondaryText,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ExtraTimeMiniChip(
    label: String,
    range: String,
    onDarkBg: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = if (onDarkBg) Color.White.copy(alpha = 0.12f)
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (onDarkBg) Color(0xFFF6E3A1) else MaterialTheme.colorScheme.primary
            )
            Text(
                text = range,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                color = if (onDarkBg) Color.White else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

private fun turkishMonthName(month: Int): String = when (month) {
    1 -> "Ocak"
    2 -> "Şubat"
    3 -> "Mart"
    4 -> "Nisan"
    5 -> "Mayıs"
    6 -> "Haziran"
    7 -> "Temmuz"
    8 -> "Ağustos"
    9 -> "Eylül"
    10 -> "Ekim"
    11 -> "Kasım"
    12 -> "Aralık"
    else -> ""
}

private fun turkishShortDayName(dayOfWeek: DayOfWeek): String = when (dayOfWeek) {
    DayOfWeek.MONDAY -> "Pzt"
    DayOfWeek.TUESDAY -> "Sal"
    DayOfWeek.WEDNESDAY -> "Çar"
    DayOfWeek.THURSDAY -> "Per"
    DayOfWeek.FRIDAY -> "Cum"
    DayOfWeek.SATURDAY -> "Cmt"
    DayOfWeek.SUNDAY -> "Paz"
    else -> ""
}
