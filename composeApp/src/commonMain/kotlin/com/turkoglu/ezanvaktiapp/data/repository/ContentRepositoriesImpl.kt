package com.turkoglu.ezanvaktiapp.data.repository

import com.turkoglu.ezanvaktiapp.core.domain.DataError
import com.turkoglu.ezanvaktiapp.core.domain.Result
import com.turkoglu.ezanvaktiapp.data.local.dao.HadithDao
import com.turkoglu.ezanvaktiapp.data.local.dao.QuranDao
import com.turkoglu.ezanvaktiapp.data.local.dao.TefsirDao
import com.turkoglu.ezanvaktiapp.data.local.entity.HadithEntity
import com.turkoglu.ezanvaktiapp.data.local.entity.QuranAyahEntity
import com.turkoglu.ezanvaktiapp.data.local.entity.QuranSurahEntity
import com.turkoglu.ezanvaktiapp.data.local.entity.TefsirEntity
import com.turkoglu.ezanvaktiapp.data.local.seed.DatabaseSeeder
import com.turkoglu.ezanvaktiapp.data.remote.QuranApiService
import com.turkoglu.ezanvaktiapp.domain.model.Ayah
import com.turkoglu.ezanvaktiapp.domain.model.Hadith
import com.turkoglu.ezanvaktiapp.domain.model.Surah
import com.turkoglu.ezanvaktiapp.domain.model.Tefsir
import com.turkoglu.ezanvaktiapp.domain.repository.HadithRepository
import com.turkoglu.ezanvaktiapp.domain.repository.QuranRepository
import com.turkoglu.ezanvaktiapp.domain.repository.TefsirRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class QuranRepositoryImpl(
    private val quranDao: QuranDao,
    private val quranApiService: QuranApiService,
    private val seeder: DatabaseSeeder
) : QuranRepository {

    override suspend fun ensureInitialized() {
        seeder.ensureSeeded()
    }

    override fun observeAllSurahs(): Flow<List<Surah>> {
        return quranDao.observeAllSurahs().map { list -> list.map { it.toDomain() } }
    }

    override fun observeAyahs(surahNumber: Int): Flow<List<Ayah>> {
        return quranDao.observeAyahs(surahNumber).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun loadSurahAyahs(surahNumber: Int): Result<List<Ayah>, DataError> {
        seeder.ensureCoreSeeded()
        val cached = quranDao.getAyahs(surahNumber)
        if (cached.isNotEmpty()) {
            return Result.Success(cached.map { it.toDomain() })
        }

        seeder.ensureSurahSeededOnDemand(surahNumber)
        val seededOnDemand = quranDao.getAyahs(surahNumber)
        if (seededOnDemand.isNotEmpty()) {
            return Result.Success(seededOnDemand.map { it.toDomain() })
        }

        // Not bundled offline yet -> download Arabic + Turkish Diyanet and persist permanently in Room
        return when (val remote = quranApiService.getSurahArabicAndTurkish(surahNumber)) {
            is Result.Success -> {
                val editions = remote.data.data
                if (editions.size < 2) {
                    return Result.Error(DataError.SERIALIZATION_ERROR)
                }
                val arabicAyahs = editions[0].ayahs
                val turkishAyahs = editions[1].ayahs
                val entities = arabicAyahs.mapIndexed { idx, ar ->
                    val tr = turkishAyahs.getOrNull(idx)
                    QuranAyahEntity(
                        numberInQuran = ar.number,
                        surahNumber = surahNumber,
                        numberInSurah = ar.numberInSurah,
                        arabicText = ar.text,
                        turkishText = tr?.text.orEmpty(),
                        juz = ar.juz,
                        page = ar.page
                    )
                }
                if (entities.isEmpty()) {
                    Result.Error(DataError.SERIALIZATION_ERROR)
                } else {
                    quranDao.upsertAyahs(entities)
                    quranDao.markSurahOfflineAvailable(surahNumber)
                    Result.Success(entities.map { it.toDomain() })
                }
            }
            is Result.Error -> remote
        }
    }

    private fun QuranSurahEntity.toDomain() = Surah(
        number = number,
        arabicName = arabicName,
        turkishName = turkishName,
        meaning = meaning,
        ayahCount = ayahCount,
        revelationType = revelationType,
        juzNumber = juzNumber,
        isOfflineAvailable = isOfflineAvailable
    )

    private fun QuranAyahEntity.toDomain() = Ayah(
        numberInQuran = numberInQuran,
        surahNumber = surahNumber,
        numberInSurah = numberInSurah,
        arabicText = arabicText,
        turkishText = turkishText,
        tefsirText = tefsirText,
        juz = juz,
        page = page
    )
}

class TefsirRepositoryImpl(
    private val tefsirDao: TefsirDao,
    private val seeder: DatabaseSeeder
) : TefsirRepository {

    override suspend fun ensureInitialized() {
        seeder.ensureSeeded()
    }

    override fun observeAllTefsirs(): Flow<List<Tefsir>> {
        return tefsirDao.observeAllTefsirs().map { list -> list.map { it.toDomain() } }
    }

    override fun observeTefsirsBySurah(surahNumber: Int): Flow<List<Tefsir>> {
        return tefsirDao.observeTefsirsBySurah(surahNumber).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getTefsirById(id: Int): Tefsir? {
        seeder.ensureSeeded()
        return tefsirDao.getTefsirById(id)?.toDomain()
    }

    override suspend fun toggleFavorite(id: Int, isFavorite: Boolean) {
        tefsirDao.updateFavorite(id, isFavorite)
    }

    private fun TefsirEntity.toDomain() = Tefsir(
        id = id,
        surahNumber = surahNumber,
        surahName = surahName,
        ayahRange = ayahRange,
        title = title,
        arabicExcerpt = arabicExcerpt,
        mealText = mealText,
        tefsirText = tefsirText,
        keyLessons = keyLessons.split("|").filter { it.isNotBlank() },
        revelationContext = revelationContext,
        source = source,
        isFavorite = isFavorite
    )
}

class HadithRepositoryImpl(
    private val hadithDao: HadithDao,
    private val seeder: DatabaseSeeder
) : HadithRepository {

    override suspend fun ensureInitialized() {
        seeder.ensureSeeded()
    }

    override fun observeAllHadiths(): Flow<List<Hadith>> {
        return hadithDao.observeAllHadiths().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getHadithById(id: Int): Hadith? {
        seeder.ensureSeeded()
        return hadithDao.getHadithById(id)?.toDomain()
    }

    override suspend fun toggleFavorite(id: Int, isFavorite: Boolean) {
        hadithDao.updateFavorite(id, isFavorite)
    }

    private fun HadithEntity.toDomain() = Hadith(
        id = id,
        category = category,
        title = title,
        arabicText = arabicText,
        turkishText = turkishText,
        narrator = narrator,
        source = source,
        explanation = explanation,
        grade = grade,
        attributionNote = attributionNote,
        isFavorite = isFavorite
    )
}
