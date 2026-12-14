package com.example.domain

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

enum class Planet(
  val englishName: String,
  val arabicName: String,
  val symbol: String,
  val element: String,
  val weekdayIndex: Int, // 0=Sunday .. 6=Saturday
) {
  SUN("Sun", "الشمس", "☉", "Fire", 0),
  MOON("Moon", "القمر", "☽", "Water", 1),
  MARS("Mars", "المريخ", "♂", "Fire", 2),
  MERCURY("Mercury", "عطارد", "☿", "Air / Earth", 3),
  JUPITER("Jupiter", "المشتري", "♃", "Air", 4),
  VENUS("Venus", "الزهرة", "♀", "Water / Earth", 5),
  SATURN("Saturn", "زحل", "♄", "Earth", 6);

  companion object {
    // Traditional Chaldean descending planetary order
    val chaldeanOrder = listOf(SATURN, JUPITER, MARS, SUN, VENUS, MERCURY, MOON)

    fun forDayOfWeek(javaDayOfWeekValue: Int): Planet {
      // java.time.DayOfWeek: 1=Monday .. 7=Sunday
      return when (javaDayOfWeekValue) {
        7 -> SUN
        1 -> MOON
        2 -> MARS
        3 -> MERCURY
        4 -> JUPITER
        5 -> VENUS
        6 -> SATURN
        else -> SUN
      }
    }
  }
}

data class PlanetaryHourInfo(
  val hourNumber: Int, // 1..24 (1..12 Day, 13..24 Night)
  val isDayHour: Boolean,
  val planet: Planet,
  val startTimeMillis: Long,
  val endTimeMillis: Long,
)

data class PlanetaryTiming(
  val dayRuler: Planet,
  val planetaryDayDate: LocalDate,
  val sunriseMillis: Long,
  val sunsetMillis: Long,
  val nextSunriseMillis: Long,
  val currentHour: PlanetaryHourInfo,
  val all24Hours: List<PlanetaryHourInfo>,
)

data class SiderealMoonState(
  val tropicalLongitudeDeg: Double,
  val lahiriAyanamsaDeg: Double,
  val siderealLongitudeDeg: Double,
  val mansionIndex: Int, // 1..28
  val degreeInMansion: Double,
  val progressInMansion: Float, // 0f..1f
  val estimatedStartMillis: Long,
  val estimatedEndMillis: Long,
  val illuminationPercent: Int,
  val isWaxing: Boolean,
)

data class CycleSlice(
  val index: Int, // 1-based (1..114 or 1..99)
  val startTimeMillis: Long,
  val endTimeMillis: Long,
  val progress: Float,
)

object AstronomyEngine {
  private const val DEG_TO_RAD = PI / 180.0
  private const val RAD_TO_DEG = 180.0 / PI
  private const val MANSION_SPAN_DEG = 360.0 / 28.0 // 12.857142857142858°

  fun normalizeDeg(deg: Double): Double {
    var d = deg % 360.0
    if (d < 0.0) d += 360.0
    return d
  }

  fun toJulianDay(instantMillis: Long): Double {
    return instantMillis / 86_400_000.0 + 2440587.5
  }

  /**
   * Computes Sunrise & Sunset UTC epoch millis for a given local date and geographic coordinate.
   * Uses NOAA solar declination and equation of time formulas.
   */
  fun computeSunriseSunset(
    date: LocalDate,
    latitude: Double,
    longitude: Double,
    zoneId: ZoneId,
  ): Pair<Long, Long> {
    val noonUtc = ZonedDateTime.of(date, LocalTime.NOON, zoneId).toInstant().toEpochMilli()
    val dayStart = ZonedDateTime.of(date, LocalTime.MIN, zoneId).toInstant().toEpochMilli()
    val jd = toJulianDay(noonUtc)
    val n = jd - 2451545.0
    val jc = n / 36525.0

    val geomMeanLongSun = normalizeDeg(280.46646 + jc * (36000.76983 + jc * 0.0003032))
    val geomMeanAnomSun = 357.52911 + jc * (35999.05029 - 0.0001537 * jc)
    val eccentEarthOrbit = 0.016708634 - jc * (0.000042037 + 0.0000001267 * jc)

    val mRad = geomMeanAnomSun * DEG_TO_RAD
    val sunEqOfCtr = sin(mRad) * (1.914602 - jc * (0.004817 + 0.000014 * jc)) +
      sin(2 * mRad) * (0.019993 - 0.000101 * jc) +
      sin(3 * mRad) * 0.000289

    val sunTrueLong = geomMeanLongSun + sunEqOfCtr
    val sunAppLong = sunTrueLong - 0.00569 - 0.00478 * sin((125.04 - 1934.136 * jc) * DEG_TO_RAD)

    val meanObliqEcliptic = 23.0 + (26.0 + (21.448 - jc * (46.815 + jc * (0.00059 - jc * 0.001813))) / 60.0) / 60.0
    val obliqCorr = meanObliqEcliptic + 0.00256 * cos((125.04 - 1934.136 * jc) * DEG_TO_RAD)

    val sunDeclin = asin(sin(obliqCorr * DEG_TO_RAD) * sin(sunAppLong * DEG_TO_RAD))
    val y = tan((obliqCorr / 2.0) * DEG_TO_RAD).let { it * it }
    val l0Rad = geomMeanLongSun * DEG_TO_RAD
    val eqOfTimeMin = 4.0 * RAD_TO_DEG * (
      y * sin(2 * l0Rad) -
        2 * eccentEarthOrbit * sin(mRad) +
        4 * eccentEarthOrbit * y * sin(mRad) * cos(2 * l0Rad) -
        0.5 * y * y * sin(4 * l0Rad) -
        1.25 * eccentEarthOrbit * eccentEarthOrbit * sin(2 * mRad)
      )

    val latRad = latitude.coerceIn(-89.0, 89.0) * DEG_TO_RAD
    val cosHa = (cos(90.833 * DEG_TO_RAD) / (cos(latRad) * cos(sunDeclin))) -
      tan(latRad) * tan(sunDeclin)

    // Fallback for polar day/night
    if (cosHa > 1.0 || cosHa < -1.0) {
      val sixAm = dayStart + 6 * 3_600_000L
      val sixPm = dayStart + 18 * 3_600_000L
      return sixAm to sixPm
    }

    val haDeg = acos(cosHa) * RAD_TO_DEG
    val offsetHours = zoneId.rules.getOffset(Instant.ofEpochMilli(noonUtc)).totalSeconds / 3600.0
    val solarNoonMin = 720.0 - 4.0 * longitude - eqOfTimeMin + offsetHours * 60.0
    val sunriseMin = solarNoonMin - haDeg * 4.0
    val sunsetMin = solarNoonMin + haDeg * 4.0

    val sunriseMillis = dayStart + (sunriseMin * 60_000.0).toLong()
    val sunsetMillis = dayStart + (sunsetMin * 60_000.0).toLong()
    return sunriseMillis to sunsetMillis
  }

  /**
   * Computes Planetary Day Ruler & all 24 Planetary Hours (12 Day + 12 Night)
   * anchored strictly to the Sunrise-to-Sunrise astronomical day containing [instantMillis].
   */
  fun computePlanetaryTiming(
    instantMillis: Long,
    latitude: Double,
    longitude: Double,
    zoneId: ZoneId,
  ): PlanetaryTiming {
    val zdt = Instant.ofEpochMilli(instantMillis).atZone(zoneId)
    val civilDate = zdt.toLocalDate()
    val (todayRise, todaySet) = computeSunriseSunset(civilDate, latitude, longitude, zoneId)

    val planetaryDate: LocalDate
    val dayStartRise: Long
    val dayEndSet: Long
    val nextDayRise: Long

    if (instantMillis < todayRise) {
      // Before Sunrise -> still in yesterday's Planetary Day!
      planetaryDate = civilDate.minusDays(1)
      val (prevRise, prevSet) = computeSunriseSunset(planetaryDate, latitude, longitude, zoneId)
      dayStartRise = prevRise
      dayEndSet = prevSet
      nextDayRise = todayRise
    } else {
      planetaryDate = civilDate
      dayStartRise = todayRise
      dayEndSet = todaySet
      val (tomorrowRise, _) = computeSunriseSunset(civilDate.plusDays(1), latitude, longitude, zoneId)
      nextDayRise = tomorrowRise
    }

    val dayRuler = Planet.forDayOfWeek(planetaryDate.dayOfWeek.value)
    val startChaldeanIdx = Planet.chaldeanOrder.indexOf(dayRuler)

    val dayHourDuration = (dayEndSet - dayStartRise) / 12.0
    val nightHourDuration = (nextDayRise - dayEndSet) / 12.0

    val all24 = ArrayList<PlanetaryHourInfo>(24)
    for (i in 0 until 24) {
      val isDay = i < 12
      val start = if (isDay) {
        dayStartRise + (i * dayHourDuration).toLong()
      } else {
        dayEndSet + ((i - 12) * nightHourDuration).toLong()
      }
      val end = if (isDay) {
        if (i == 11) dayEndSet else dayStartRise + ((i + 1) * dayHourDuration).toLong()
      } else {
        if (i == 23) nextDayRise else dayEndSet + ((i - 11) * nightHourDuration).toLong()
      }
      val planet = Planet.chaldeanOrder[(startChaldeanIdx + i) % 7]
      all24.add(
        PlanetaryHourInfo(
          hourNumber = i + 1,
          isDayHour = isDay,
          planet = planet,
          startTimeMillis = start,
          endTimeMillis = end,
        )
      )
    }

    val currentHour = all24.firstOrNull {
      instantMillis >= it.startTimeMillis && instantMillis < it.endTimeMillis
    } ?: all24.last()

    return PlanetaryTiming(
      dayRuler = dayRuler,
      planetaryDayDate = planetaryDate,
      sunriseMillis = dayStartRise,
      sunsetMillis = dayEndSet,
      nextSunriseMillis = nextDayRise,
      currentHour = currentHour,
      all24Hours = all24,
    )
  }

  /**
   * Computes Daily & Yearly equal-slice cycles (e.g. 114 Surahs or 99 Names).
   * Daily cycle is anchored to the astronomical Sunrise-to-Sunrise day.
   * Yearly cycle spans Jan 1 00:00 to next Jan 1 00:00 in [zoneId].
   */
  fun computeDailyCycle(
    instantMillis: Long,
    dayStartSunriseMillis: Long,
    nextSunriseMillis: Long,
    totalItems: Int,
  ): CycleSlice {
    val span = (nextSunriseMillis - dayStartSunriseMillis).coerceAtLeast(1L)
    val elapsed = (instantMillis - dayStartSunriseMillis).coerceIn(0L, span - 1L)
    val sliceMs = span.toDouble() / totalItems.toDouble()
    val zeroIdx = floor(elapsed / sliceMs).toInt().coerceIn(0, totalItems - 1)
    val start = dayStartSunriseMillis + (zeroIdx * sliceMs).toLong()
    val end = if (zeroIdx == totalItems - 1) nextSunriseMillis else dayStartSunriseMillis + ((zeroIdx + 1) * sliceMs).toLong()
    val progress = ((instantMillis - start).toDouble() / (end - start).coerceAtLeast(1L).toDouble())
      .toFloat().coerceIn(0f, 1f)
    return CycleSlice(
      index = zeroIdx + 1,
      startTimeMillis = start,
      endTimeMillis = end,
      progress = progress,
    )
  }

  fun computeYearlyCycle(
    instantMillis: Long,
    zoneId: ZoneId,
    totalItems: Int,
  ): CycleSlice {
    val zdt = Instant.ofEpochMilli(instantMillis).atZone(zoneId)
    val yearStart = ZonedDateTime.of(zdt.year, 1, 1, 0, 0, 0, 0, zoneId).toInstant().toEpochMilli()
    val yearEnd = ZonedDateTime.of(zdt.year + 1, 1, 1, 0, 0, 0, 0, zoneId).toInstant().toEpochMilli()
    val span = (yearEnd - yearStart).coerceAtLeast(1L)
    val elapsed = (instantMillis - yearStart).coerceIn(0L, span - 1L)
    val sliceMs = span.toDouble() / totalItems.toDouble()
    val zeroIdx = floor(elapsed / sliceMs).toInt().coerceIn(0, totalItems - 1)
    val start = yearStart + (zeroIdx * sliceMs).toLong()
    val end = if (zeroIdx == totalItems - 1) yearEnd else yearStart + ((zeroIdx + 1) * sliceMs).toLong()
    val progress = ((instantMillis - start).toDouble() / (end - start).coerceAtLeast(1L).toDouble())
      .toFloat().coerceIn(0f, 1f)
    return CycleSlice(
      index = zeroIdx + 1,
      startTimeMillis = start,
      endTimeMillis = end,
      progress = progress,
    )
  }

  /**
   * Computes all [totalItems] start/end windows for a given day or year (used for dropdown schedules).
   */
  fun computeAllDailyWindows(
    dayStartSunriseMillis: Long,
    nextSunriseMillis: Long,
    totalItems: Int,
  ): List<Pair<Long, Long>> {
    val span = (nextSunriseMillis - dayStartSunriseMillis).coerceAtLeast(1L)
    val sliceMs = span.toDouble() / totalItems.toDouble()
    return (0 until totalItems).map { idx ->
      val start = dayStartSunriseMillis + (idx * sliceMs).toLong()
      val end = if (idx == totalItems - 1) nextSunriseMillis else dayStartSunriseMillis + ((idx + 1) * sliceMs).toLong()
      start to end
    }
  }

  fun computeAllYearlyWindows(
    year: Int,
    zoneId: ZoneId,
    totalItems: Int,
  ): List<Pair<Long, Long>> {
    val yearStart = ZonedDateTime.of(year, 1, 1, 0, 0, 0, 0, zoneId).toInstant().toEpochMilli()
    val yearEnd = ZonedDateTime.of(year + 1, 1, 1, 0, 0, 0, 0, zoneId).toInstant().toEpochMilli()
    val span = (yearEnd - yearStart).coerceAtLeast(1L)
    val sliceMs = span.toDouble() / totalItems.toDouble()
    return (0 until totalItems).map { idx ->
      val start = yearStart + (idx * sliceMs).toLong()
      val end = if (idx == totalItems - 1) yearEnd else yearStart + ((idx + 1) * sliceMs).toLong()
      start to end
    }
  }

  /**
   * Computes Tropical Lunar & Solar longitudes (Jean Meeus) and applies Lahiri Ayanamsa
   * to obtain Sidereal Lunar Longitude & exact 28-Mansion position + entry/exit timestamps.
   */
  fun computeSiderealMoon(instantMillis: Long): SiderealMoonState {
    val (tropMoon, tropSun) = computeTropicalMoonAndSunLongitude(instantMillis)
    val jd = toJulianDay(instantMillis)
    val t = (jd - 2451545.0) / 36525.0

    // Lahiri (Chitra Paksha) Ayanamsa: 23° 51' 11" at J2000.0 + precession
    val lahiri = 23.85305556 + 1.39697128 * t + 0.000308 * t * t
    val sidereal = normalizeDeg(tropMoon - lahiri)

    val mansionZeroIdx = floor(sidereal / MANSION_SPAN_DEG).toInt().coerceIn(0, 27)
    val mansionStartDeg = mansionZeroIdx * MANSION_SPAN_DEG
    val mansionEndDeg = (mansionZeroIdx + 1) * MANSION_SPAN_DEG
    val degInMansion = sidereal - mansionStartDeg
    val progress = (degInMansion / MANSION_SPAN_DEG).toFloat().coerceIn(0f, 1f)

    // Estimate instantaneous lunar angular velocity (deg/hour) around instantMillis
    val stepMs = 3_600_000L
    val moonNext = computeTropicalMoonAndSunLongitude(instantMillis + stepMs).first
    var deltaDegPerHour = moonNext - tropMoon
    if (deltaDegPerHour < -180.0) deltaDegPerHour += 360.0
    if (deltaDegPerHour > 180.0) deltaDegPerHour -= 360.0
    val safeRateDegPerHour = deltaDegPerHour.coerceAtLeast(0.42)

    val hoursSinceEntry = degInMansion / safeRateDegPerHour
    val hoursUntilExit = (mansionEndDeg - sidereal) / safeRateDegPerHour
    val startMillis = instantMillis - (hoursSinceEntry * 3_600_000.0).toLong()
    val endMillis = instantMillis + (hoursUntilExit * 3_600_000.0).toLong()

    // Moon phase illumination
    val elongation = normalizeDeg(tropMoon - tropSun)
    val illumination = ((1.0 - cos(elongation * DEG_TO_RAD)) * 50.0).toInt().coerceIn(0, 100)
    val isWaxing = elongation < 180.0

    return SiderealMoonState(
      tropicalLongitudeDeg = tropMoon,
      lahiriAyanamsaDeg = lahiri,
      siderealLongitudeDeg = sidereal,
      mansionIndex = mansionZeroIdx + 1,
      degreeInMansion = degInMansion,
      progressInMansion = progress,
      estimatedStartMillis = startMillis,
      estimatedEndMillis = endMillis,
      illuminationPercent = illumination,
      isWaxing = isWaxing,
    )
  }

  private fun computeTropicalMoonAndSunLongitude(instantMillis: Long): Pair<Double, Double> {
    val jd = toJulianDay(instantMillis)
    val t = (jd - 2451545.0) / 36525.0
    val t2 = t * t
    val t3 = t2 * t
    val t4 = t3 * t

    // Moon's mean longitude L', mean elongation D, Sun anomaly M, Moon anomaly M', arg latitude F
    val lp = normalizeDeg(218.3164477 + 481267.88123421 * t - 0.0015786 * t2 + t3 / 538841.0 - t4 / 65194000.0)
    val d = normalizeDeg(297.8501921 + 445267.1114034 * t - 0.0018819 * t2 + t3 / 545868.0 - t4 / 113065000.0)
    val m = normalizeDeg(357.5291092 + 35999.0502909 * t - 0.0001536 * t2 + t3 / 24490000.0)
    val mp = normalizeDeg(134.9633964 + 477198.8675055 * t + 0.0087414 * t2 + t3 / 69699.0 - t4 / 14712000.0)
    val f = normalizeDeg(93.2720950 + 483202.0175233 * t - 0.0036539 * t2 - t3 / 3526000.0 + t4 / 863310000.0)

    val e = 1.0 - 0.002516 * t - 0.0000074 * t2
    val e2 = e * e

    val dR = d * DEG_TO_RAD
    val mR = m * DEG_TO_RAD
    val mpR = mp * DEG_TO_RAD
    val fR = f * DEG_TO_RAD

    // Principal Meeus periodic terms for lunar longitude (in 10^-6 degrees)
    var sumL = 0.0
    sumL += 6288774.0 * sin(mpR)
    sumL += 1274027.0 * sin(2 * dR - mpR)
    sumL += 658314.0 * sin(2 * dR)
    sumL += 213618.0 * sin(2 * mpR)
    sumL += -185116.0 * e * sin(mR)
    sumL += -114332.0 * sin(2 * fR)
    sumL += 58793.0 * sin(2 * dR - 2 * mpR)
    sumL += 57066.0 * e * sin(2 * dR - mR - mpR)
    sumL += 53322.0 * sin(2 * dR + mpR)
    sumL += 45758.0 * e * sin(2 * dR - mR)
    sumL += -40923.0 * e * sin(mR - mpR)
    sumL += -34720.0 * sin(dR)
    sumL += -30383.0 * e * sin(mR + mpR)
    sumL += 15327.0 * sin(2 * dR - 2 * fR)
    sumL += -12528.0 * sin(mpR + 2 * fR)
    sumL += 10980.0 * sin(mpR - 2 * fR)
    sumL += 10675.0 * sin(4 * dR - mpR)
    sumL += 10034.0 * sin(3 * mpR)
    sumL += 8548.0 * sin(4 * dR - 2 * mpR)
    sumL += -7888.0 * e * sin(2 * dR + mR - mpR)
    sumL += -6766.0 * e * sin(2 * dR + mR)
    sumL += -5163.0 * sin(dR - mpR)
    sumL += 4987.0 * e * sin(dR + mR)
    sumL += 4036.0 * e * sin(2 * dR - mR + mpR)
    sumL += 3994.0 * sin(2 * dR + 2 * mpR)
    sumL += 3861.0 * sin(4 * dR)
    sumL += 3665.0 * sin(2 * dR - 3 * mpR)
    sumL += -2689.0 * e * sin(mR - 2 * mpR)
    sumL += -2602.0 * sin(2 * dR - mpR + 2 * fR)
    sumL += 2390.0 * e * sin(2 * dR - mR - 2 * mpR)
    sumL += -2348.0 * sin(dR + mpR)
    sumL += 2236.0 * e2 * sin(2 * dR - 2 * mR)
    sumL += -2120.0 * e * sin(mR + 2 * mpR)
    sumL += -2069.0 * e2 * sin(2 * mR)
    sumL += 2048.0 * e2 * sin(2 * dR - 2 * mR - mpR)

    val tropMoon = normalizeDeg(lp + sumL / 1_000_000.0)

    // Tropical Sun Longitude
    val sunMeanLong = normalizeDeg(280.46646 + t * (36000.76983 + t * 0.0003032))
    val sunEq = sin(mR) * (1.914602 - t * (0.004817 + 0.000014 * t)) +
      sin(2 * mR) * (0.019993 - 0.000101 * t) +
      sin(3 * mR) * 0.000289
    val tropSun = normalizeDeg(sunMeanLong + sunEq)

    return tropMoon to tropSun
  }
}
