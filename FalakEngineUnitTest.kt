package com.example

import com.example.data.AsmaUlHusnaCatalog
import com.example.data.LunarMansionsCatalog
import com.example.data.SurahCatalog
import com.example.domain.AbjadCalculator
import com.example.domain.AstronomyEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class FalakEngineUnitTest {
  @Test
  fun abjadExcludesDefiniteArticleAlAccurately() {
    assertEquals(298, AbjadCalculator.calculate("الرحمن").totalValue)
    assertEquals(258, AbjadCalculator.calculate("الرحيم").totalValue)
    assertEquals(129, AbjadCalculator.calculate("اللطيف").totalValue)
    assertEquals(20, AbjadCalculator.calculate("الودود").totalValue)
    assertEquals(360, AbjadCalculator.calculate("الرفيع").totalValue)
    assertEquals(37, AbjadCalculator.calculate("الأول").totalValue)
    assertEquals(1038, AbjadCalculator.calculate("ذو الجلال والإكرام").totalValue)
    assertEquals(99, AsmaUlHusnaCatalog.allNames.size)
    assertTrue(AsmaUlHusnaCatalog.allNames.all { it.abjad.totalValue > 0 })
  }

  @Test
  fun surahAndMansionCatalogsAreComplete() {
    assertEquals(114, SurahCatalog.allSurahs.size)
    assertEquals(28, LunarMansionsCatalog.allMansions.size)
  }

  @Test
  fun planetaryTimingProducesContiguous24HoursAndCycles() {
    val zone = ZoneId.of("Asia/Riyadh")
    val zdt = ZonedDateTime.of(LocalDate.of(2026, 12, 10), LocalTime.of(13, 15), zone)
    val instant = zdt.toInstant().toEpochMilli()

    val timing = AstronomyEngine.computePlanetaryTiming(
      instantMillis = instant,
      latitude = 21.4225,
      longitude = 39.8262,
      zoneId = zone,
    )

    assertEquals(24, timing.all24Hours.size)
    assertTrue(timing.sunriseMillis < timing.sunsetMillis)
    assertTrue(timing.sunsetMillis < timing.nextSunriseMillis)
    assertEquals(timing.sunriseMillis, timing.all24Hours.first().startTimeMillis)
    assertEquals(timing.nextSunriseMillis, timing.all24Hours.last().endTimeMillis)

    val dailySurah = AstronomyEngine.computeDailyCycle(instant, timing.sunriseMillis, timing.nextSunriseMillis, 114)
    val yearlySurah = AstronomyEngine.computeYearlyCycle(instant, zone, 114)
    val dailyName = AstronomyEngine.computeDailyCycle(instant, timing.sunriseMillis, timing.nextSunriseMillis, 99)
    val yearlyName = AstronomyEngine.computeYearlyCycle(instant, zone, 99)

    assertTrue(dailySurah.index in 1..114)
    assertTrue(yearlySurah.index in 1..114)
    assertTrue(dailyName.index in 1..99)
    assertTrue(yearlyName.index in 1..99)
  }

  @Test
  fun siderealMoonCalculatesValidMansionAndBounds() {
    val instant = ZonedDateTime.of(2026, 12, 10, 12, 0, 0, 0, ZoneId.of("UTC")).toInstant().toEpochMilli()
    val moon = AstronomyEngine.computeSiderealMoon(instant)

    assertTrue(moon.siderealLongitudeDeg in 0.0..360.0)
    assertTrue(moon.mansionIndex in 1..28)
    assertTrue(moon.estimatedStartMillis < instant)
    assertTrue(moon.estimatedEndMillis > instant)
    assertTrue(moon.illuminationPercent in 0..100)
  }
}
