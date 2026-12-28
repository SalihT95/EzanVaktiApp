package com.turkoglu.ezanvaktiapp.data.local.seed

import com.turkoglu.ezanvaktiapp.data.local.AppDatabase
import com.turkoglu.ezanvaktiapp.data.local.entity.HadithEntity
import com.turkoglu.ezanvaktiapp.data.local.entity.QuranAyahEntity
import ezanvaktiapp.composeapp.generated.resources.Res
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.ExperimentalResourceApi

class DatabaseSeeder(
    private val database: AppDatabase
) {
    private val coreMutex = Mutex()
    private val fullMutex = Mutex()
    private val coreSeeded = MutableStateFlow(false)
    private val fullSeeded = MutableStateFlow(false)

    /**
     * Fast startup seed (<30 ms): populates only lightweight core tables needed
     * for Home, Tefsir, Daily Reading, and core Hadith so the UI renders immediately
     * without CPU/disk I/O spikes.
     */
    suspend fun ensureSeeded() {
        ensureCoreSeeded()
    }

    suspend fun ensureCoreSeeded() {
        if (coreSeeded.value) return
        coreMutex.withLock {
            if (coreSeeded.value) return
            withContext(Dispatchers.IO) {
                val quranDao = database.quranDao()
                if (quranDao.countSurahs() < OfflineQuranSeed.surahs.size) {
                    quranDao.upsertSurahs(OfflineQuranSeed.surahs)
                }
                if (quranDao.countAyahs() == 0) {
                    quranDao.upsertAyahs(OfflineQuranSeed.bundledAyahs)
                }

                val tefsirDao = database.tefsirDao()
                if (tefsirDao.countTefsirs() < OfflineTefsirSeed.tefsirs.size) {
                    tefsirDao.insertAllIgnore(OfflineTefsirSeed.tefsirs)
                }

                val hadithDao = database.hadithDao()
                if (hadithDao.countHadiths() < OfflineHadithSeed.hadiths.size) {
                    hadithDao.insertAllIgnore(OfflineHadithSeed.hadiths)
                }
            }
            coreSeeded.value = true
        }
    }

    /**
     * Streams the full 6,236-ayah QuranEnc dataset and 144 HadeethEnc hadiths into Room
     * in gentle background batches after the Home screen is already interactive.
     */
    @OptIn(ExperimentalResourceApi::class)
    suspend fun ensureFullContentSeededInBackground() {
        ensureCoreSeeded()
        if (fullSeeded.value) return
        fullMutex.withLock {
            if (fullSeeded.value) return
            withContext(Dispatchers.IO) {
                val quranDao = database.quranDao()
                if (quranDao.countAyahs() < 6000) {
                    val surahJuzMap = OfflineQuranSeed.surahs.associate { it.number to it.juzNumber }
                    runCatching {
                        val raw = Res.readBytes("files/quran_complete_tr.tsv").decodeToString()
                        val batch = ArrayList<QuranAyahEntity>(400)
                        raw.lineSequence().forEach { line ->
                            val entity = parseQuranLine(line, surahJuzMap) ?: return@forEach
                            batch.add(entity)
                            if (batch.size >= 400) {
                                quranDao.upsertAyahs(batch.toList())
                                batch.clear()
                                delay(25L)
                            }
                        }
                        if (batch.isNotEmpty()) {
                            quranDao.upsertAyahs(batch.toList())
                            batch.clear()
                        }
                        quranDao.markAllSurahsOfflineAvailable()
                    }
                } else {
                    quranDao.markAllSurahsOfflineAvailable()
                }

                val hadithDao = database.hadithDao()
                if (hadithDao.countHadiths() < 100) {
                    runCatching {
                        val raw = Res.readBytes("files/hadeethenc_tr.tsv").decodeToString()
                        val batch = ArrayList<HadithEntity>(50)
                        raw.lineSequence().forEach { line ->
                            val entity = parseHadeethEncLine(line) ?: return@forEach
                            batch.add(entity)
                            if (batch.size >= 50) {
                                hadithDao.insertAllIgnore(batch.toList())
                                batch.clear()
                                delay(15L)
                            }
                        }
                        if (batch.isNotEmpty()) {
                            hadithDao.insertAllIgnore(batch.toList())
                            batch.clear()
                        }
                    }
                }
            }
            fullSeeded.value = true
        }
    }

    /**
     * If a user opens a surah in the first ~2 seconds before background seeding finishes,
     * immediately imports just that surah from the bundled TSV (~15 ms).
     */
    @OptIn(ExperimentalResourceApi::class)
    suspend fun ensureSurahSeededOnDemand(surahNumber: Int) {
        ensureCoreSeeded()
        withContext(Dispatchers.IO) {
            val quranDao = database.quranDao()
            if (quranDao.getAyahs(surahNumber).isNotEmpty()) return@withContext

            val surahJuzMap = OfflineQuranSeed.surahs.associate { it.number to it.juzNumber }
            val targetEntities = runCatching {
                val raw = Res.readBytes("files/quran_complete_tr.tsv").decodeToString()
                val matches = ArrayList<QuranAyahEntity>(64)
                val surahToken = "\t$surahNumber\t"
                raw.lineSequence().forEach { line ->
                    if (line.contains(surahToken)) {
                        val entity = parseQuranLine(line, surahJuzMap)
                        if (entity != null && entity.surahNumber == surahNumber) {
                            matches.add(entity)
                        }
                    }
                }
                matches
            }.getOrDefault(emptyList())

            if (targetEntities.isNotEmpty()) {
                quranDao.upsertAyahs(targetEntities)
                quranDao.markSurahOfflineAvailable(surahNumber)
            }
        }
    }

    companion object {
        private fun parseQuranLine(
            line: String,
            surahJuzMap: Map<Int, Int>
        ): QuranAyahEntity? {
            if (line.isBlank()) return null
            val cols = line.split('\t')
            if (cols.size < 5) return null
            val id = cols[0].toIntOrNull() ?: return null
            val sura = cols[1].toIntOrNull() ?: return null
            val aya = cols[2].toIntOrNull() ?: return null
            val arabic = cols[3].replace("\\n", "\n")
            val meal = cols[4].replace("\\n", "\n")
            val tefsir = cols.getOrNull(5)?.replace("\\n", "\n").orEmpty()
            val approxPage = ((id - 1) * 604 / 6236 + 1).coerceIn(1, 604)
            return QuranAyahEntity(
                numberInQuran = id,
                surahNumber = sura,
                numberInSurah = aya,
                arabicText = arabic,
                turkishText = meal,
                tefsirText = tefsir,
                juz = surahJuzMap[sura] ?: 1,
                page = approxPage
            )
        }

        private fun parseHadeethEncLine(line: String): HadithEntity? {
            if (line.isBlank()) return null
            val cols = line.split('\t')
            if (cols.size < 6) return null
            val rawId = cols[0].toIntOrNull() ?: return null
            val category = cols[1].trim().ifBlank { "Genel" }
            val title = cols[2].replace("\\n", "\n").trim()
            val arabic = cols[3].replace("\\n", "\n").trim()
            val turkish = cols[4].replace("\\n", "\n").trim()
            val explanation = cols[5].replace("\\n", "\n").trim()
            val attribution = cols.getOrNull(6)?.replace("\\n", "\n")?.trim().orEmpty()
            val grade = cols.getOrNull(7)?.replace("\\n", "\n")?.trim().orEmpty()
            if (turkish.isBlank()) return null

            return HadithEntity(
                id = 10_000 + rawId,
                category = category,
                title = title.ifBlank { turkish.take(80) },
                arabicText = arabic,
                turkishText = turkish,
                narrator = attribution.ifBlank { "HadeethEnc" },
                source = if (attribution.isNotBlank()) "$attribution • Kaynak: HadeethEnc.com"
                else "Kaynak: HadeethEnc.com",
                explanation = explanation,
                grade = grade,
                attributionNote = "Kaynak: HadeethEnc.com",
                isFavorite = false
            )
        }

        fun parseQuranTsv(raw: String): List<QuranAyahEntity> {
            val surahJuzMap = OfflineQuranSeed.surahs.associate { it.number to it.juzNumber }
            val result = ArrayList<QuranAyahEntity>(6236)
            raw.lineSequence().forEach { line ->
                parseQuranLine(line, surahJuzMap)?.let { result.add(it) }
            }
            return result
        }

        fun parseHadeethEncTsv(raw: String): List<HadithEntity> {
            val result = ArrayList<HadithEntity>(200)
            raw.lineSequence().forEach { line ->
                parseHadeethEncLine(line)?.let { result.add(it) }
            }
            return result
        }
    }
}
