package com.example.data

import com.example.data.local.CachedAyahEntity
import com.example.data.local.SurahCacheDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class SurahAyah(
  val numberInSurah: Int,
  val arabicText: String,
)

sealed interface SurahTextState {
  data object Loading : SurahTextState
  data class Success(val surahNumber: Int, val ayahs: List<SurahAyah>, val fromOfflineCache: Boolean) : SurahTextState
  data class Error(val surahNumber: Int, val message: String) : SurahTextState
}

class QuranRepository(
  private val api: QuranApiService,
  private val dao: SurahCacheDao,
) {
  suspend fun loadSurahArabicText(surahNumber: Int): SurahTextState = withContext(Dispatchers.IO) {
    // 1. Check Room local cache first
    val cached = dao.getAyahsForSurah(surahNumber)
    if (cached.isNotEmpty()) {
      return@withContext SurahTextState.Success(
        surahNumber = surahNumber,
        ayahs = cached.map { SurahAyah(it.numberInSurah, it.arabicText) },
        fromOfflineCache = true,
      )
    }

    // 2. Fetch full Uthmani Arabic text from API and persist in Room
    try {
      val response = api.getSurahUthmani(surahNumber)
      val entities = response.data.ayahs.map { dto ->
        CachedAyahEntity(
          surahNumber = surahNumber,
          numberInSurah = dto.numberInSurah,
          arabicText = dto.text,
          juz = dto.juz,
          page = dto.page,
        )
      }
      if (entities.isNotEmpty()) {
        dao.deleteSurah(surahNumber)
        dao.insertAll(entities)
        return@withContext SurahTextState.Success(
          surahNumber = surahNumber,
          ayahs = entities.map { SurahAyah(it.numberInSurah, it.arabicText) },
          fromOfflineCache = false,
        )
      }
    } catch (e: Exception) {
      // 3. Fallback to bundled offline verses if available
      val fallback = SurahCatalog.offlineFallbackVerses[surahNumber]
      if (fallback != null) {
        return@withContext SurahTextState.Success(
          surahNumber = surahNumber,
          ayahs = fallback.map { SurahAyah(it.numberInSurah, it.text) },
          fromOfflineCache = true,
        )
      }
      return@withContext SurahTextState.Error(
        surahNumber = surahNumber,
        message = e.localizedMessage ?: "Unable to load Surah text. Check internet connection.",
      )
    }

    SurahTextState.Error(surahNumber, "Empty Surah response received.")
  }
}
