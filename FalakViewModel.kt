package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AsmaUlHusnaCatalog
import com.example.data.CityLocation
import com.example.data.DivineName
import com.example.data.LunarMansionInfo
import com.example.data.LunarMansionsCatalog
import com.example.data.QuranApiService
import com.example.data.QuranRepository
import com.example.data.SurahCatalog
import com.example.data.SurahInfo
import com.example.data.SurahTextState
import com.example.data.UserPreferencesRepository
import com.example.data.UserSettings
import com.example.data.WorldLocationsCatalog
import com.example.data.local.SurahCacheDatabase
import com.example.domain.AbjadCalculator
import com.example.domain.AbjadResult
import com.example.domain.AstronomyEngine
import com.example.domain.CycleSlice
import com.example.domain.PlanetaryTiming
import com.example.domain.SiderealMoonState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

data class FalakUiState(
  val settings: UserSettings = UserSettings(),
  val selectedLocation: CityLocation = WorldLocationsCatalog.defaultCity,
  val isLiveMode: Boolean = true,
  val activeInstantMillis: Long = System.currentTimeMillis(),
  val planetaryTiming: PlanetaryTiming,
  val dailySurahSlice: CycleSlice,
  val dailySurah: SurahInfo,
  val yearlySurahSlice: CycleSlice,
  val yearlySurah: SurahInfo,
  val dailyNameSlice: CycleSlice,
  val dailyName: DivineName,
  val yearlyNameSlice: CycleSlice,
  val yearlyName: DivineName,
  val siderealMoon: SiderealMoonState,
  val currentMansion: LunarMansionInfo,
  val dailySurahWindows: List<Pair<Long, Long>>,
  val yearlySurahWindows: List<Pair<Long, Long>>,
  val dailyNameWindows: List<Pair<Long, Long>>,
  val yearlyNameWindows: List<Pair<Long, Long>>,
  val surahTextStates: Map<Int, SurahTextState> = emptyMap(),
  val customAbjadInput: String = "رفيع درجة ودود",
  val customAbjadResult: AbjadResult = AbjadCalculator.calculate("رفيع درجة ودود"),
)

class FalakViewModel(application: Application) : AndroidViewModel(application) {
  private val prefsRepo = UserPreferencesRepository(application)
  private val quranRepo = QuranRepository(
    api = QuranApiService.create(),
    dao = SurahCacheDatabase.getInstance(application).surahCacheDao(),
  )

  private val _uiState = MutableStateFlow(
    computeState(
      settings = UserSettings(),
      location = WorldLocationsCatalog.defaultCity,
      isLive = true,
      instantMillis = System.currentTimeMillis(),
    )
  )
  val uiState: StateFlow<FalakUiState> = _uiState.asStateFlow()

  private var cachedSettings = UserSettings()
  private var cachedLocation = WorldLocationsCatalog.defaultCity
  private var isLiveMode = true
  private var customInstantMillis = System.currentTimeMillis()
  private var lastScheduleKey: String = ""
  private var cachedDailySurahWindows: List<Pair<Long, Long>> = emptyList()
  private var cachedYearlySurahWindows: List<Pair<Long, Long>> = emptyList()
  private var cachedDailyNameWindows: List<Pair<Long, Long>> = emptyList()
  private var cachedYearlyNameWindows: List<Pair<Long, Long>> = emptyList()

  init {
    viewModelScope.launch {
      prefsRepo.settingsFlow.collect { settings ->
        cachedSettings = settings
        cachedLocation = WorldLocationsCatalog.allCities.firstOrNull {
          it.country == settings.country && it.city == settings.city
        } ?: WorldLocationsCatalog.defaultCity
        refreshNow()
      }
    }

    viewModelScope.launch {
      while (true) {
        if (isLiveMode) {
          refreshNow()
        }
        delay(1000L)
      }
    }
  }

  private fun refreshNow() {
    val instant = if (isLiveMode) System.currentTimeMillis() else customInstantMillis
    val next = computeState(
      settings = cachedSettings,
      location = cachedLocation,
      isLive = isLiveMode,
      instantMillis = instant,
      existingTextStates = _uiState.value.surahTextStates,
      customInput = _uiState.value.customAbjadInput,
      customResult = _uiState.value.customAbjadResult,
    )
    _uiState.value = next
  }

  private fun computeState(
    settings: UserSettings,
    location: CityLocation,
    isLive: Boolean,
    instantMillis: Long,
    existingTextStates: Map<Int, SurahTextState> = emptyMap(),
    customInput: String = "رفيع درجة ودود",
    customResult: AbjadResult = AbjadCalculator.calculate("رفيع درجة ودود"),
  ): FalakUiState {
    val zoneId = runCatching { ZoneId.of(location.timeZoneId) }.getOrElse { ZoneId.systemDefault() }
    val planetary = AstronomyEngine.computePlanetaryTiming(
      instantMillis = instantMillis,
      latitude = location.latitude,
      longitude = location.longitude,
      zoneId = zoneId,
    )

    val dailySurahSlice = AstronomyEngine.computeDailyCycle(
      instantMillis = instantMillis,
      dayStartSunriseMillis = planetary.sunriseMillis,
      nextSunriseMillis = planetary.nextSunriseMillis,
      totalItems = 114,
    )
    val yearlySurahSlice = AstronomyEngine.computeYearlyCycle(
      instantMillis = instantMillis,
      zoneId = zoneId,
      totalItems = 114,
    )

    val dailyNameSlice = AstronomyEngine.computeDailyCycle(
      instantMillis = instantMillis,
      dayStartSunriseMillis = planetary.sunriseMillis,
      nextSunriseMillis = planetary.nextSunriseMillis,
      totalItems = 99,
    )
    val yearlyNameSlice = AstronomyEngine.computeYearlyCycle(
      instantMillis = instantMillis,
      zoneId = zoneId,
      totalItems = 99,
    )

    val moon = AstronomyEngine.computeSiderealMoon(instantMillis)
    val currentMansion = LunarMansionsCatalog.getByIndex(moon.mansionIndex)

    val zdt = Instant.ofEpochMilli(instantMillis).atZone(zoneId)
    val scheduleKey = "${location.city}_${planetary.planetaryDayDate}_${zdt.year}"
    if (scheduleKey != lastScheduleKey) {
      lastScheduleKey = scheduleKey
      cachedDailySurahWindows = AstronomyEngine.computeAllDailyWindows(
        planetary.sunriseMillis, planetary.nextSunriseMillis, 114
      )
      cachedYearlySurahWindows = AstronomyEngine.computeAllYearlyWindows(zdt.year, zoneId, 114)
      cachedDailyNameWindows = AstronomyEngine.computeAllDailyWindows(
        planetary.sunriseMillis, planetary.nextSunriseMillis, 99
      )
      cachedYearlyNameWindows = AstronomyEngine.computeAllYearlyWindows(zdt.year, zoneId, 99)
    }

    return FalakUiState(
      settings = settings,
      selectedLocation = location,
      isLiveMode = isLive,
      activeInstantMillis = instantMillis,
      planetaryTiming = planetary,
      dailySurahSlice = dailySurahSlice,
      dailySurah = SurahCatalog.getByNumber(dailySurahSlice.index),
      yearlySurahSlice = yearlySurahSlice,
      yearlySurah = SurahCatalog.getByNumber(yearlySurahSlice.index),
      dailyNameSlice = dailyNameSlice,
      dailyName = AsmaUlHusnaCatalog.getByNumber(dailyNameSlice.index),
      yearlyNameSlice = yearlyNameSlice,
      yearlyName = AsmaUlHusnaCatalog.getByNumber(yearlyNameSlice.index),
      siderealMoon = moon,
      currentMansion = currentMansion,
      dailySurahWindows = cachedDailySurahWindows,
      yearlySurahWindows = cachedYearlySurahWindows,
      dailyNameWindows = cachedDailyNameWindows,
      yearlyNameWindows = cachedYearlyNameWindows,
      surahTextStates = existingTextStates,
      customAbjadInput = customInput,
      customAbjadResult = customResult,
    )
  }

  fun setLanguage(code: String) {
    viewModelScope.launch { prefsRepo.setLanguage(code) }
  }

  fun setLocation(country: String, city: String) {
    viewModelScope.launch { prefsRepo.setLocation(country, city) }
  }

  fun setArabicFontSize(sizeSp: Float) {
    viewModelScope.launch { prefsRepo.setArabicFontSize(sizeSp) }
  }

  fun setDarkTheme(dark: Boolean) {
    viewModelScope.launch { prefsRepo.setDarkTheme(dark) }
  }

  fun setCustomDateTime(date: LocalDate, time: LocalTime) {
    val zoneId = runCatching { ZoneId.of(cachedLocation.timeZoneId) }.getOrElse { ZoneId.systemDefault() }
    customInstantMillis = ZonedDateTime.of(date, time, zoneId).toInstant().toEpochMilli()
    isLiveMode = false
    refreshNow()
  }

  fun resetToLive() {
    isLiveMode = true
    refreshNow()
  }

  fun ensureSurahLoaded(surahNumber: Int, forceReload: Boolean = false) {
    val current = _uiState.value.surahTextStates[surahNumber]
    if (!forceReload && (current is SurahTextState.Success || current is SurahTextState.Loading)) {
      return
    }
    _uiState.update { state ->
      state.copy(surahTextStates = state.surahTextStates + (surahNumber to SurahTextState.Loading))
    }
    viewModelScope.launch {
      val result = quranRepo.loadSurahArabicText(surahNumber)
      _uiState.update { state ->
        state.copy(surahTextStates = state.surahTextStates + (surahNumber to result))
      }
    }
  }

  fun updateCustomAbjadInput(input: String) {
    val result = AbjadCalculator.calculate(input)
    _uiState.update { it.copy(customAbjadInput = input, customAbjadResult = result) }
  }
}
