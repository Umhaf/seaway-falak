package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase

@Entity(tableName = "cached_ayahs")
data class CachedAyahEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val surahNumber: Int,
  val numberInSurah: Int,
  val arabicText: String,
  val juz: Int,
  val page: Int,
)

@Dao
interface SurahCacheDao {
  @Query("SELECT * FROM cached_ayahs WHERE surahNumber = :surahNumber ORDER BY numberInSurah ASC")
  suspend fun getAyahsForSurah(surahNumber: Int): List<CachedAyahEntity>

  @Query("DELETE FROM cached_ayahs WHERE surahNumber = :surahNumber")
  suspend fun deleteSurah(surahNumber: Int)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(ayahs: List<CachedAyahEntity>)
}

@Database(entities = [CachedAyahEntity::class], version = 1, exportSchema = false)
abstract class SurahCacheDatabase : RoomDatabase() {
  abstract fun surahCacheDao(): SurahCacheDao

  companion object {
    @Volatile private var instance: SurahCacheDatabase? = null

    fun getInstance(context: Context): SurahCacheDatabase {
      return instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(
          context.applicationContext,
          SurahCacheDatabase::class.java,
          "seaway_falak_quran_cache.db",
        ).build().also { instance = it }
      }
    }
  }
}
