package com.turkoglu.ezanvaktiapp.domain.usecase

import com.turkoglu.ezanvaktiapp.domain.model.Hadith
import com.turkoglu.ezanvaktiapp.domain.model.Tefsir
import kotlinx.datetime.LocalDate
import kotlin.random.Random

data class DailySpiritualPair(
    val tefsir: Tefsir,
    val relatedHadith: Hadith,
    val sharedTheme: String
)

private data class ContextualMapping(
    val theme: String,
    val hadithIds: List<Int>
)

/**
 * Selects a pseudo-random Tefsir for each calendar day (non-repeating within a full cycle,
 * deterministic throughout the same day) paired with a thematically related Hadith.
 */
class GetDailyTefsirAndHadithUseCase {

    private val mappingsByTefsirId: Map<Int, ContextualMapping> = mapOf(
        1 to ContextualMapping("Kulluk, İhlas ve Dua", listOf(9, 1, 23)),
        2 to ContextualMapping("Tevhid ve Allah'ı Anmak", listOf(10, 11, 23)),
        3 to ContextualMapping("İman, Sorumluluk ve İstikrar", listOf(14, 9, 1)),
        4 to ContextualMapping("Kardeşlik ve Toplumsal Birlik", listOf(17, 25, 8)),
        5 to ContextualMapping("Zikir ve Kalp Huzuru", listOf(11, 10, 13)),
        6 to ContextualMapping("Anne-Babaya İyilik ve Aile", listOf(4, 18, 20)),
        7 to ContextualMapping("Rahmet, Güven ve Dua", listOf(20, 9, 12)),
        8 to ContextualMapping("Namaz ve Manevî Arınma", listOf(3, 2, 4)),
        9 to ContextualMapping("Güzel Ahlak ve Öğüt", listOf(5, 2, 6)),
        10 to ContextualMapping("İman ve Kalp Samimiyeti", listOf(24, 23, 1)),
        11 to ContextualMapping("Kardeşlik ve Dil Ahlakı", listOf(25, 19, 17)),
        12 to ContextualMapping("Kur'an, Rahmet ve İlim", listOf(15, 16, 20)),
        13 to ContextualMapping("En Güzel Amel ve Niyet", listOf(1, 24, 14)),
        14 to ContextualMapping("Ümit, Şefkat ve Şükür", listOf(12, 20, 13)),
        15 to ContextualMapping("Zorlukta Kolaylık ve Gayret", listOf(7, 14, 12)),
        16 to ContextualMapping("Kur'an ve Ramazan Bereketi", listOf(15, 21, 16)),
        17 to ContextualMapping("Zaman, Faydalı Amel ve Sabır", listOf(8, 12, 14)),
        18 to ContextualMapping("Şükür, İbadet ve İnfak", listOf(22, 13, 6)),
        19 to ContextualMapping("Saf Tevhid ve İhlas", listOf(23, 10, 24)),
        20 to ContextualMapping("Allah'a Sığınma ve Dua", listOf(9, 11, 10))
    )

    operator fun invoke(
        date: LocalDate,
        tefsirs: List<Tefsir>,
        hadiths: List<Hadith>,
        shuffleSalt: Int = 0
    ): DailySpiritualPair? {
        if (tefsirs.isEmpty() || hadiths.isEmpty()) return null

        val sortedTefsirs = tefsirs.sortedBy { it.id }
        val epochDay = date.toEpochDays().toLong().coerceAtLeast(0L)
        val count = sortedTefsirs.size
        val cycle = epochDay / count
        val daySlot = (epochDay % count).toInt()

        // Shuffle deterministically per cycle so each day gets a random non-repeating tefsir
        val shuffledOrder = sortedTefsirs.indices.toMutableList()
        val cycleRandom = Random(cycle * 7919L + 202601L)
        for (i in shuffledOrder.lastIndex downTo 1) {
            val j = cycleRandom.nextInt(i + 1)
            val tmp = shuffledOrder[i]
            shuffledOrder[i] = shuffledOrder[j]
            shuffledOrder[j] = tmp
        }

        val safeOffset = ((daySlot + shuffleSalt) % count + count) % count
        val selectedTefsir = sortedTefsirs[shuffledOrder[safeOffset]]

        val mapping = mappingsByTefsirId[selectedTefsir.id]
        val hadithById = hadiths.associateBy { it.id }

        val candidates = mapping?.hadithIds
            ?.mapNotNull { hadithById[it] }
            ?.takeIf { it.isNotEmpty() }
            ?: findContextualFallbackHadiths(selectedTefsir, hadiths)

        val hadithRandom = Random(epochDay * 31L + shuffleSalt * 97L + selectedTefsir.id)
        val selectedHadith = candidates[hadithRandom.nextInt(candidates.size)]

        return DailySpiritualPair(
            tefsir = selectedTefsir,
            relatedHadith = selectedHadith,
            sharedTheme = mapping?.theme ?: selectedHadith.category
        )
    }

    private fun findContextualFallbackHadiths(
        tefsir: Tefsir,
        hadiths: List<Hadith>
    ): List<Hadith> {
        val text = "${tefsir.title} ${tefsir.tefsirText} ${tefsir.mealText}".lowercase()
        val preferredCategory = when {
            "namaz" in text -> "Namaz"
            "zikir" in text || "dua" in text -> "Dua ve Zikir"
            "sabır" in text || "şükür" in text -> "Sabır ve Şükür"
            "kardeş" in text || "anne" in text || "aile" in text -> "Aile ve Kardeşlik"
            "ilim" in text || "kur'an" in text -> "İlim"
            "oruç" in text || "ramazan" in text || "sadaka" in text -> "Oruç ve İbadet"
            "tevhid" in text || "iman" in text -> "İman"
            else -> "Ahlak"
        }
        return hadiths.filter { it.category == preferredCategory }.ifEmpty { hadiths }
    }
}
