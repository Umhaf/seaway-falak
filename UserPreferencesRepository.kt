package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "seaway_falak_prefs")

data class UserSettings(
  val languageCode: String = "en",
  val country: String = WorldLocationsCatalog.defaultCity.country,
  val city: String = WorldLocationsCatalog.defaultCity.city,
  val arabicFontSizeSp: Float = 26f,
  val darkTheme: Boolean = true,
)

class UserPreferencesRepository(private val context: Context) {
  private object Keys {
    val LANGUAGE_CODE = stringPreferencesKey("language_code")
    val COUNTRY = stringPreferencesKey("country")
    val CITY = stringPreferencesKey("city")
    val ARABIC_FONT_SIZE = floatPreferencesKey("arabic_font_size")
    val DARK_THEME = booleanPreferencesKey("dark_theme")
  }

  val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
    UserSettings(
      languageCode = prefs[Keys.LANGUAGE_CODE] ?: "en",
      country = prefs[Keys.COUNTRY] ?: WorldLocationsCatalog.defaultCity.country,
      city = prefs[Keys.CITY] ?: WorldLocationsCatalog.defaultCity.city,
      arabicFontSizeSp = prefs[Keys.ARABIC_FONT_SIZE] ?: 26f,
      darkTheme = prefs[Keys.DARK_THEME] ?: true,
    )
  }

  suspend fun setLanguage(code: String) {
    context.dataStore.edit { it[Keys.LANGUAGE_CODE] = code }
  }

  suspend fun setLocation(country: String, city: String) {
    context.dataStore.edit {
      it[Keys.COUNTRY] = country
      it[Keys.CITY] = city
    }
  }

  suspend fun setArabicFontSize(sizeSp: Float) {
    context.dataStore.edit { it[Keys.ARABIC_FONT_SIZE] = sizeSp.coerceIn(18f, 40f) }
  }

  suspend fun setDarkTheme(dark: Boolean) {
    context.dataStore.edit { it[Keys.DARK_THEME] = dark }
  }
}
