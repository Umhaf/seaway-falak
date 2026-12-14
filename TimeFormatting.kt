package com.example.ui

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object TimeFormatting {
  private val timeWithSecondsFmt = DateTimeFormatter.ofPattern("HH:mm:ss", Locale.US)
  private val dateTimeFmt = DateTimeFormatter.ofPattern("MMM dd, HH:mm:ss", Locale.US)
  private val fullDateFmt = DateTimeFormatter.ofPattern("EEE, MMM dd, yyyy • HH:mm:ss", Locale.US)
  private val yearDateTimeFmt = DateTimeFormatter.ofPattern("MMM dd HH:mm", Locale.US)

  fun formatTime(millis: Long, zoneId: ZoneId): String =
    Instant.ofEpochMilli(millis).atZone(zoneId).format(timeWithSecondsFmt)

  fun formatDateTime(millis: Long, zoneId: ZoneId): String =
    Instant.ofEpochMilli(millis).atZone(zoneId).format(dateTimeFmt)

  fun formatShortDateTime(millis: Long, zoneId: ZoneId): String =
    Instant.ofEpochMilli(millis).atZone(zoneId).format(yearDateTimeFmt)

  fun formatFullDateTime(millis: Long, zoneId: ZoneId): String =
    Instant.ofEpochMilli(millis).atZone(zoneId).format(fullDateFmt)

  fun formatCountdown(remainingMillis: Long): String {
    val totalSec = (remainingMillis / 1000L).coerceAtLeast(0L)
    val days = totalSec / 86400L
    val hours = (totalSec % 86400L) / 3600L
    val minutes = (totalSec % 3600L) / 60L
    val seconds = totalSec % 60L
    return if (days > 0) {
      String.format(Locale.US, "%dd %02d:%02d:%02d", days, hours, minutes, seconds)
    } else {
      String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    }
  }

  fun formatDegreeMin(deg: Double): String {
    val whole = deg.toInt()
    val min = ((deg - whole) * 60.0).toInt().coerceIn(0, 59)
    return String.format(Locale.US, "%d° %02d'", whole, min)
  }

  fun toArabicIndicDigits(number: Int): String {
    val digits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return number.toString().map { ch ->
      if (ch in '0'..'9') digits[ch - '0'] else ch
    }.joinToString("")
  }
}
