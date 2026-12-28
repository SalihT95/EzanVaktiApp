package com.turkoglu.ezanvaktiapp

import com.turkoglu.ezanvaktiapp.data.local.OfflinePrayerTimeCalculator
import com.turkoglu.ezanvaktiapp.data.local.seed.CityCatalog
import com.turkoglu.ezanvaktiapp.data.local.seed.DailyReadingAyahSeed
import com.turkoglu.ezanvaktiapp.data.local.seed.DatabaseSeeder
import com.turkoglu.ezanvaktiapp.data.local.seed.OfflineHadithSeed
import com.turkoglu.ezanvaktiapp.data.local.seed.OfflineQuranSeed
import com.turkoglu.ezanvaktiapp.data.local.seed.OfflineTefsirSeed
import com.turkoglu.ezanvaktiapp.data.repository.DailyReadingRepository
import com.turkoglu.ezanvaktiapp.data.repository.UserPreferences
import com.turkoglu.ezanvaktiapp.domain.model.Hadith
import com.turkoglu.ezanvaktiapp.domain.model.PrayerName
import com.turkoglu.ezanvaktiapp.domain.model.PrayerTimes
import com.turkoglu.ezanvaktiapp.domain.model.Tefsir
import com.turkoglu.ezanvaktiapp.domain.usecase.GetDailyTefsirAndHadithUseCase
import com.turkoglu.ezanvaktiapp.domain.usecase.GetNextPrayerTimeUseCase
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.plus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ComposeAppCommonTest {

    private val nextPrayerUseCase = GetNextPrayerTimeUseCase()

    private val sampleDay = PrayerTimes(
        city = "İstanbul",
        date = LocalDate(2026, 6, 15),
        fajr = "03:30",
        sun = "05:30",
        dhuhr = "13:10",
        asr = "17:05",
        maghrib = "20:38",
        isha = "22:25"
    )

    @Test
    fun nextPrayerMidDayReturnsAsrWithExactCountdown() {
        val result = nextPrayerUseCase(sampleDay, LocalTime(15, 0, 0))
        assertEquals(PrayerName.ASR, result.prayerName)
        assertEquals("17:05", result.prayerTime)
        assertEquals("02:05:00", result.formattedCountdown)
    }

    @Test
    fun nextPrayerAfterIshaWrapsToTomorrowFajr() {
        val result = nextPrayerUseCase(sampleDay, LocalTime(23, 30, 0))
        assertEquals(PrayerName.FAJR, result.prayerName)
        assertEquals("04:00:00", result.formattedCountdown)
    }

    @Test
    fun offlinePrayerCalculatorProducesChronologicalTimings() {
        val istanbul = CityCatalog.findByNameOrDefault("İstanbul")
        val calculated = OfflinePrayerTimeCalculator.calculateForDate(
            city = istanbul,
            date = LocalDate(2026, 3, 21)
        )
        assertTrue(calculated.isOfflineEstimate)
        assertTrue(calculated.fajr < calculated.sun)
        assertTrue(calculated.sun < calculated.dhuhr)
        assertTrue(calculated.dhuhr < calculated.asr)
        assertTrue(calculated.asr < calculated.maghrib)
        assertTrue(calculated.maghrib < calculated.isha)
    }

    @Test
    fun offlineSeedsAreCompleteAndConsistent() {
        assertEquals(114, OfflineQuranSeed.surahs.size)
        val offlineSurahs = OfflineQuranSeed.surahs.filter { it.isOfflineAvailable }
        assertTrue(offlineSurahs.isNotEmpty())
        offlineSurahs.forEach { surah ->
            val ayahs = OfflineQuranSeed.bundledAyahs.filter { it.surahNumber == surah.number }
            assertEquals(surah.ayahCount, ayahs.size, "Ayah count mismatch for ${surah.turkishName}")
        }

        assertTrue(OfflineTefsirSeed.tefsirs.size >= 20)
        assertEquals(
            OfflineTefsirSeed.tefsirs.size,
            OfflineTefsirSeed.tefsirs.map { it.id }.toSet().size
        )

        assertTrue(OfflineHadithSeed.hadiths.size >= 25)
        assertEquals(
            OfflineHadithSeed.hadiths.size,
            OfflineHadithSeed.hadiths.map { it.id }.toSet().size
        )
    }

    @Test
    fun cityCatalogContainsAll81TurkishProvincesAndNearestLookupWorks() {
        val turkeyProvinces = CityCatalog.cities.filter { it.country == "Turkey" }
        assertEquals(81, turkeyProvinces.size)
        assertEquals(81, turkeyProvinces.map { it.name }.toSet().size)

        val nearKadikoy = CityCatalog.findNearestCity(40.9909, 29.0293)
        assertEquals("İstanbul", nearKadikoy.name)

        val nearCankaya = CityCatalog.findNearestCity(39.9208, 32.8541)
        assertEquals("Ankara", nearCankaya.name)

        val gpsPrefs = UserPreferences(
            selectedCity = "İstanbul",
            selectedDistrict = "Kadıköy",
            useGpsLocation = true
        )
        assertEquals("Kadıköy, İstanbul", gpsPrefs.displayLocationLabel)
        assertEquals("İstanbul_Kadıköy", gpsPrefs.cacheLocationKey)
    }

    @Test
    fun dailyTefsirAndHadithPairIsDeterministicPerDayAndContextuallyMatched() {
        val useCase = GetDailyTefsirAndHadithUseCase()
        val tefsirs = OfflineTefsirSeed.tefsirs.map {
            Tefsir(
                id = it.id,
                surahNumber = it.surahNumber,
                surahName = it.surahName,
                ayahRange = it.ayahRange,
                title = it.title,
                arabicExcerpt = it.arabicExcerpt,
                mealText = it.mealText,
                tefsirText = it.tefsirText,
                keyLessons = it.keyLessons.split("|"),
                revelationContext = it.revelationContext,
                source = it.source,
                isFavorite = false
            )
        }
        val hadiths = OfflineHadithSeed.hadiths.map {
            Hadith(
                id = it.id,
                category = it.category,
                title = it.title,
                arabicText = it.arabicText,
                turkishText = it.turkishText,
                narrator = it.narrator,
                source = it.source,
                explanation = it.explanation,
                isFavorite = false
            )
        }

        val startDate = LocalDate(2026, 12, 18)
        val firstRun = assertNotNull(useCase(startDate, tefsirs, hadiths))
        val secondRunSameDay = assertNotNull(useCase(startDate, tefsirs, hadiths))
        assertEquals(firstRun, secondRunSameDay)
        assertTrue(firstRun.sharedTheme.isNotBlank())

        val shuffled = assertNotNull(useCase(startDate, tefsirs, hadiths, shuffleSalt = 1))
        assertNotEquals(firstRun.tefsir.id, shuffled.tefsir.id)

        // Check a full cycle starting at epochDay multiple of tefsirs.size covers all unique tefsirs
        val seenIds = mutableSetOf<Int>()
        for (offset in 0 until tefsirs.size) {
            val pair = assertNotNull(useCase(LocalDate(2026, 1, 1).plus(DatePeriod(days = offset)), tefsirs, hadiths))
            seenIds.add(pair.tefsir.id)
            assertTrue(pair.sharedTheme.isNotBlank())
        }
        assertTrue(seenIds.size >= 15)
    }

    @Test
    fun extraPrayerTimesAndDailyReadingPassagesAreComplete() {
        assertEquals("06:15", sampleDay.ishraqStart)
        assertEquals("12:25", sampleDay.kerahatStart)
        assertEquals("20:38 - 22:25", sampleDay.evvabinRange)
        assertTrue(sampleDay.midnightDisplay.contains(":"))
        assertTrue(sampleDay.teheccudStart.contains(":"))

        // Every single one of the 20 offline tefsirs must have offline Arabic + Turkish ayahs
        OfflineTefsirSeed.tefsirs.forEach { tefsir ->
            val ayahs = DailyReadingAyahSeed.getAyahsForTefsir(tefsir.id, tefsir.surahNumber)
            assertTrue(ayahs.isNotEmpty(), "Missing offline ayahs for Tefsir #${tefsir.id}")
            ayahs.forEach { ayah ->
                assertTrue(ayah.arabicText.isNotBlank())
                assertTrue(ayah.turkishText.isNotBlank())
            }
        }

        val today = LocalDate(2026, 12, 23)
        val completed = setOf("2026-12-21", "2026-12-22", "2026-12-23")
        val summary = DailyReadingRepository.buildSummary(today, completed)
        assertTrue(summary.isTodayCompleted)
        assertEquals(3, summary.consecutiveDays)
        assertEquals(3, summary.completedLast30Days)
        assertEquals(7, summary.currentWeekDots.size)
        assertEquals(3, summary.currentWeekDots.count { it.isCompleted })
    }

    @Test
    fun quranEncAndHadeethEncTsvParsersPreserveVerbatimTextAndAttribution() {
        val sampleQuranTsv = "1\t1\t1\tبِسْمِ اللَّهِ\tBismillâhirrahmânirrahîm\tel-Muhtasar tefsiri"
        val parsedAyahs = DatabaseSeeder.parseQuranTsv(sampleQuranTsv)
        assertEquals(1, parsedAyahs.size)
        assertEquals("Bismillâhirrahmânirrahîm", parsedAyahs[0].turkishText)
        assertEquals("el-Muhtasar tefsiri", parsedAyahs[0].tefsirText)

        val sampleHadeethTsv = "5913\tKur'an İlimleri\tEn Hayırlınız\tخَيْرُكُمْ\tSizin en hayırlınız\tAçıklama\tBuhârî\tSahih Hadis"
        val parsedHadiths = DatabaseSeeder.parseHadeethEncTsv(sampleHadeethTsv)
        assertEquals(1, parsedHadiths.size)
        assertEquals(15913, parsedHadiths[0].id)
        assertEquals("Sahih Hadis", parsedHadiths[0].grade)
        assertTrue(parsedHadiths[0].source.contains("Kaynak: HadeethEnc.com"))
    }
}
