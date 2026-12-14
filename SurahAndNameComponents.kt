package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DivineName
import com.example.data.LunarMansionInfo
import com.example.data.LunarMansionsCatalog
import com.example.data.SurahInfo
import com.example.data.SurahTextState
import com.example.domain.CycleSlice
import com.example.domain.PlanetaryTiming
import com.example.domain.SiderealMoonState
import com.example.localization.LocalizedStrings
import com.example.ui.TimeFormatting
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.time.ZoneId

@Composable
fun SurahMovementCard(
  title: String,
  surah: SurahInfo,
  slice: CycleSlice,
  activeInstantMillis: Long,
  zoneId: ZoneId,
  strings: LocalizedStrings,
  isYearly: Boolean,
  isExpanded: Boolean,
  surahTextState: SurahTextState?,
  arabicFontSizeSp: Float,
  onToggleExpand: () -> Unit,
  onRequestLoadSurah: () -> Unit,
  onChangeArabicFontSize: (Float) -> Unit,
  testTagPrefix: String,
  modifier: Modifier = Modifier,
) {
  LaunchedEffect(isExpanded, surah.number) {
    if (isExpanded) onRequestLoadSurah()
  }

  val remaining = (slice.endTimeMillis - activeInstantMillis).coerceAtLeast(0L)

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          color = MaterialTheme.colorScheme.primaryContainer,
          shape = RoundedCornerShape(8.dp),
        ) {
          Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
        Text(
          text = "#${surah.number} / 114 • ${surah.ayahCount} ${strings.ayahsLabel}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = surah.transliteration,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "${surah.englishName} (${if (surah.isMakki) "Makki" else "Madani"})",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
          Text(
            text = "سورة ${surah.arabicName}",
            fontFamily = AmiriFontFamily,
            fontSize = 26.sp,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      TimeWindowAndCountdownGrid(
        startLabel = strings.startTimeLabel,
        startValue = if (isYearly) TimeFormatting.formatShortDateTime(slice.startTimeMillis, zoneId)
        else TimeFormatting.formatTime(slice.startTimeMillis, zoneId),
        endLabel = strings.endTimeLabel,
        endValue = if (isYearly) TimeFormatting.formatShortDateTime(slice.endTimeMillis, zoneId)
        else TimeFormatting.formatTime(slice.endTimeMillis, zoneId),
        countdownLabel = strings.countdownLabel,
        countdownValue = TimeFormatting.formatCountdown(remaining),
      )

      Spacer(modifier = Modifier.height(8.dp))
      LinearProgressIndicator(
        progress = { slice.progress },
        modifier = Modifier
          .fillMaxWidth()
          .height(6.dp)
          .clip(RoundedCornerShape(4.dp)),
        color = MaterialTheme.colorScheme.secondary,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
      )

      Spacer(modifier = Modifier.height(10.dp))

      // Touchable Dropdown Trigger to display full clear readable Arabic Surah text
      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(12.dp))
          .clickable(onClick = onToggleExpand)
          .testTag("${testTagPrefix}_dropdown_toggle"),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = strings.tapToReadFullSurah,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f),
          )
          Icon(
            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
            contentDescription = strings.tapToReadFullSurah,
            tint = MaterialTheme.colorScheme.primary,
          )
        }
      }

      AnimatedVisibility(visible = isExpanded) {
        SurahArabicReaderBody(
          surah = surah,
          textState = surahTextState,
          arabicFontSizeSp = arabicFontSizeSp,
          strings = strings,
          onChangeFontSize = onChangeArabicFontSize,
          onRetry = onRequestLoadSurah,
        )
      }
    }
  }
}

@Composable
fun SurahArabicReaderBody(
  surah: SurahInfo,
  textState: SurahTextState?,
  arabicFontSizeSp: Float,
  strings: LocalizedStrings,
  onChangeFontSize: (Float) -> Unit,
  onRetry: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = 12.dp)
      .clip(RoundedCornerShape(14.dp))
      .background(MaterialTheme.colorScheme.background.copy(alpha = 0.7f))
      .padding(14.dp),
  ) {
    // Font size controls
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "${strings.fontSizeLabel}: ${arabicFontSizeSp.toInt()}sp",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = { onChangeFontSize(arabicFontSizeSp - 2f) },
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Icon(Icons.Default.Remove, contentDescription = "Decrease Arabic font size")
        }
        IconButton(
          onClick = { onChangeFontSize(arabicFontSizeSp + 2f) },
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Icon(Icons.Default.Add, contentDescription = "Increase Arabic font size")
        }
      }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
    Spacer(modifier = Modifier.height(10.dp))

    // Bismillah for all Surahs except Surah 1 (already Ayah 1) and Surah 9 (At-Tawbah)
    if (surah.number != 1 && surah.number != 9) {
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
          text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
          fontFamily = AmiriFontFamily,
          fontSize = (arabicFontSizeSp + 2f).sp,
          lineHeight = (arabicFontSizeSp * 1.85f).sp,
          color = MaterialTheme.colorScheme.primary,
          textAlign = TextAlign.Center,
          modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        )
      }
    }

    when (textState) {
      null, is SurahTextState.Loading -> {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          CircularProgressIndicator(modifier = Modifier.size(28.dp), color = MaterialTheme.colorScheme.primary)
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = strings.loadingSurahText,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      is SurahTextState.Error -> {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = textState.message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(8.dp))
          OutlinedButton(
            onClick = onRetry,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
          ) {
            Text(strings.retryLabel)
          }
        }
      }

      is SurahTextState.Success -> {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            textState.ayahs.forEach { ayah ->
              val ayahDisplay = "${ayah.arabicText}  ﴿${TimeFormatting.toArabicIndicDigits(ayah.numberInSurah)}﴾"
              Text(
                text = ayahDisplay,
                fontFamily = AmiriFontFamily,
                fontSize = arabicFontSizeSp.sp,
                lineHeight = (arabicFontSizeSp * 1.95f).sp,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth(),
              )
              HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DivineNameMovementCard(
  title: String,
  name: DivineName,
  slice: CycleSlice,
  activeInstantMillis: Long,
  zoneId: ZoneId,
  strings: LocalizedStrings,
  isYearly: Boolean,
  modifier: Modifier = Modifier,
) {
  val remaining = (slice.endTimeMillis - activeInstantMillis).coerceAtLeast(0L)

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          color = MaterialTheme.colorScheme.secondaryContainer,
          shape = RoundedCornerShape(8.dp),
        ) {
          Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
        Text(
          text = "#${name.number} / 99",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = name.transliteration,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = name.meaningEn,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
          Text(
            text = name.arabic,
            fontFamily = AmiriFontFamily,
            fontSize = 32.sp,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Abjad Value excluding ال
      Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = strings.abjadValueExcludingAl,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
              text = "${name.abjad.totalValue}",
              fontFamily = JetBrainsMonoFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 20.sp,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            name.abjad.letterBreakdown.forEach { item ->
              Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(6.dp),
              ) {
                Text(
                  text = "${item.letter}=${item.value}",
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      TimeWindowAndCountdownGrid(
        startLabel = strings.startTimeLabel,
        startValue = if (isYearly) TimeFormatting.formatShortDateTime(slice.startTimeMillis, zoneId)
        else TimeFormatting.formatTime(slice.startTimeMillis, zoneId),
        endLabel = strings.endTimeLabel,
        endValue = if (isYearly) TimeFormatting.formatShortDateTime(slice.endTimeMillis, zoneId)
        else TimeFormatting.formatTime(slice.endTimeMillis, zoneId),
        countdownLabel = strings.countdownLabel,
        countdownValue = TimeFormatting.formatCountdown(remaining),
      )

      Spacer(modifier = Modifier.height(8.dp))
      LinearProgressIndicator(
        progress = { slice.progress },
        modifier = Modifier
          .fillMaxWidth()
          .height(6.dp)
          .clip(RoundedCornerShape(4.dp)),
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
      )
    }
  }
}

@Composable
fun PlanetaryRulerCard(
  timing: PlanetaryTiming,
  activeInstantMillis: Long,
  zoneId: ZoneId,
  strings: LocalizedStrings,
  modifier: Modifier = Modifier,
) {
  val hourRemaining = (timing.currentHour.endTimeMillis - activeInstantMillis).coerceAtLeast(0L)
  val hourProgress = (
    (activeInstantMillis - timing.currentHour.startTimeMillis).toDouble() /
      (timing.currentHour.endTimeMillis - timing.currentHour.startTimeMillis).coerceAtLeast(1L).toDouble()
    ).toFloat().coerceIn(0f, 1f)

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // Planetary Day Ruler
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f),
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Text(
              text = strings.planetaryDayRuler,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "${timing.dayRuler.symbol} ${timing.dayRuler.englishName}",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = "${timing.dayRuler.arabicName} • ${timing.dayRuler.element}",
              fontFamily = AmiriFontFamily,
              fontSize = 15.sp,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        // Planetary Hour Ruler
        Surface(
          color = MaterialTheme.colorScheme.primaryContainer,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f),
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = if (timing.currentHour.isDayHour) Icons.Default.WbSunny else Icons.Default.NightlightRound,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = strings.planetaryHourRuler,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "${timing.currentHour.planet.symbol} ${timing.currentHour.planet.englishName}",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = "${timing.currentHour.planet.arabicName} • #${timing.currentHour.hourNumber}/24",
              fontFamily = AmiriFontFamily,
              fontSize = 15.sp,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "☀ ${strings.sunriseLabel}: ${TimeFormatting.formatTime(timing.sunriseMillis, zoneId)}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = "🌇 ${strings.sunsetLabel}: ${TimeFormatting.formatTime(timing.sunsetMillis, zoneId)}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      TimeWindowAndCountdownGrid(
        startLabel = strings.startTimeLabel,
        startValue = TimeFormatting.formatTime(timing.currentHour.startTimeMillis, zoneId),
        endLabel = strings.endTimeLabel,
        endValue = TimeFormatting.formatTime(timing.currentHour.endTimeMillis, zoneId),
        countdownLabel = strings.countdownLabel,
        countdownValue = TimeFormatting.formatCountdown(hourRemaining),
      )

      Spacer(modifier = Modifier.height(8.dp))
      LinearProgressIndicator(
        progress = { hourProgress },
        modifier = Modifier
          .fillMaxWidth()
          .height(6.dp)
          .clip(RoundedCornerShape(4.dp)),
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
      )
    }
  }
}

@Composable
fun SiderealMansionCard(
  moonState: SiderealMoonState,
  mansion: LunarMansionInfo,
  activeInstantMillis: Long,
  zoneId: ZoneId,
  strings: LocalizedStrings,
  isDropdownExpanded: Boolean,
  onToggleDropdown: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val remaining = (moonState.estimatedEndMillis - activeInstantMillis).coerceAtLeast(0L)

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          color = MaterialTheme.colorScheme.secondaryContainer,
          shape = RoundedCornerShape(8.dp),
        ) {
          Text(
            text = strings.siderealLunarMansion,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
        Text(
          text = "#${mansion.index} / 28",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = mansion.transliteration,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "${mansion.englishTitle} • ${mansion.siderealSign} (${mansion.element})",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
          Text(
            text = mansion.arabicName,
            fontFamily = AmiriFontFamily,
            fontSize = 26.sp,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "${strings.siderealLongitudeLabel}: ${TimeFormatting.formatDegreeMin(moonState.siderealLongitudeDeg)}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = "${strings.illuminationLabel}: ${moonState.illuminationPercent}% ${if (moonState.isWaxing) "Waxing" else "Waning"}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Text(
        text = "${strings.ayanamsaLabel}: ${TimeFormatting.formatDegreeMin(moonState.lahiriAyanamsaDeg)} • Span ${TimeFormatting.formatDegreeMin(mansion.startDegree)}–${TimeFormatting.formatDegreeMin(mansion.endDegree)}",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Spacer(modifier = Modifier.height(10.dp))

      TimeWindowAndCountdownGrid(
        startLabel = strings.startTimeLabel,
        startValue = TimeFormatting.formatShortDateTime(moonState.estimatedStartMillis, zoneId),
        endLabel = strings.endTimeLabel,
        endValue = TimeFormatting.formatShortDateTime(moonState.estimatedEndMillis, zoneId),
        countdownLabel = strings.countdownLabel,
        countdownValue = TimeFormatting.formatCountdown(remaining),
      )

      Spacer(modifier = Modifier.height(8.dp))
      LinearProgressIndicator(
        progress = { moonState.progressInMansion },
        modifier = Modifier
          .fillMaxWidth()
          .height(6.dp)
          .clip(RoundedCornerShape(4.dp)),
        color = MaterialTheme.colorScheme.secondary,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
      )

      Spacer(modifier = Modifier.height(10.dp))

      // Touchable Dropdown List for all 28 Sidereal Lunar Mansions
      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(12.dp))
          .clickable(onClick = onToggleDropdown)
          .testTag("lunar_mansions_dropdown_toggle"),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = strings.all28LunarMansionsDropdown,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          Icon(
            imageVector = if (isDropdownExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
            contentDescription = strings.all28LunarMansionsDropdown,
            tint = MaterialTheme.colorScheme.primary,
          )
        }
      }

      AnimatedVisibility(visible = isDropdownExpanded) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          LunarMansionsCatalog.allMansions.forEach { item ->
            val isActive = item.index == mansion.index
            Surface(
              color = if (isActive) MaterialTheme.colorScheme.primaryContainer
              else MaterialTheme.colorScheme.background.copy(alpha = 0.6f),
              shape = RoundedCornerShape(10.dp),
              border = if (isActive) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "${item.index}. ${item.transliteration} (${item.siderealSign})",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = "${TimeFormatting.formatDegreeMin(item.startDegree)} – ${TimeFormatting.formatDegreeMin(item.endDegree)} • ${item.element} • ${item.traditionalNote}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Spacer(modifier = Modifier.width(8.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                  Text(
                    text = item.arabicName,
                    fontFamily = AmiriFontFamily,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.primary,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun TimeWindowAndCountdownGrid(
  startLabel: String,
  startValue: String,
  endLabel: String,
  endValue: String,
  countdownLabel: String,
  countdownValue: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    MetricPill(
      label = startLabel,
      value = startValue,
      highlight = false,
      modifier = Modifier.weight(1f),
    )
    MetricPill(
      label = endLabel,
      value = endValue,
      highlight = false,
      modifier = Modifier.weight(1f),
    )
    MetricPill(
      label = countdownLabel,
      value = countdownValue,
      highlight = true,
      modifier = Modifier.weight(1.1f),
    )
  }
}

@Composable
private fun MetricPill(
  label: String,
  value: String,
  highlight: Boolean,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = if (highlight) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
    shape = RoundedCornerShape(10.dp),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        if (highlight) {
          Icon(
            imageVector = Icons.Default.Schedule,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(12.dp),
          )
          Spacer(modifier = Modifier.width(3.dp))
        }
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          fontSize = 10.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
        )
      }
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = value,
        fontFamily = JetBrainsMonoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
      )
    }
  }
}
