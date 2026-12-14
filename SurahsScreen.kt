package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SurahCatalog
import com.example.localization.LocalizedStrings
import com.example.ui.FalakUiState
import com.example.ui.TimeFormatting
import com.example.ui.components.SurahArabicReaderBody
import com.example.ui.components.SurahMovementCard
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.time.ZoneId

@Composable
fun SurahsScreen(
  state: FalakUiState,
  strings: LocalizedStrings,
  zoneId: ZoneId,
  onRequestLoadSurah: (Int) -> Unit,
  onChangeArabicFontSize: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  var dailyExpanded by rememberSaveable { mutableStateOf(false) }
  var yearlyExpanded by rememberSaveable { mutableStateOf(false) }
  var allSurahsDropdownExpanded by rememberSaveable { mutableStateOf(true) }
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var selectedSurahToRead by rememberSaveable { mutableStateOf<Int?>(state.dailySurah.number) }

  val filteredSurahs = remember(searchQuery) {
    val q = searchQuery.trim().lowercase()
    if (q.isEmpty()) SurahCatalog.allSurahs
    else SurahCatalog.allSurahs.filter {
      it.number.toString() == q ||
        it.transliteration.lowercase().contains(q) ||
        it.englishName.lowercase().contains(q) ||
        it.arabicName.contains(q)
    }
  }

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    SurahMovementCard(
      title = strings.dailySurahMovement,
      surah = state.dailySurah,
      slice = state.dailySurahSlice,
      activeInstantMillis = state.activeInstantMillis,
      zoneId = zoneId,
      strings = strings,
      isYearly = false,
      isExpanded = dailyExpanded,
      surahTextState = state.surahTextStates[state.dailySurah.number],
      arabicFontSizeSp = state.settings.arabicFontSizeSp,
      onToggleExpand = { dailyExpanded = !dailyExpanded },
      onRequestLoadSurah = { onRequestLoadSurah(state.dailySurah.number) },
      onChangeArabicFontSize = onChangeArabicFontSize,
      testTagPrefix = "surah_tab_daily",
    )

    SurahMovementCard(
      title = strings.yearlySurahMovement,
      surah = state.yearlySurah,
      slice = state.yearlySurahSlice,
      activeInstantMillis = state.activeInstantMillis,
      zoneId = zoneId,
      strings = strings,
      isYearly = true,
      isExpanded = yearlyExpanded,
      surahTextState = state.surahTextStates[state.yearlySurah.number],
      arabicFontSizeSp = state.settings.arabicFontSizeSp,
      onToggleExpand = { yearlyExpanded = !yearlyExpanded },
      onRequestLoadSurah = { onRequestLoadSurah(state.yearlySurah.number) },
      onChangeArabicFontSize = onChangeArabicFontSize,
      testTagPrefix = "surah_tab_yearly",
    )

    // Touchable Dropdown for all 114 Surahs
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable { allSurahsDropdownExpanded = !allSurahsDropdownExpanded }
            .testTag("all_surahs_dropdown_toggle"),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = strings.selectAnySurahDropdown,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
            )
            Icon(
              imageVector = if (allSurahsDropdownExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
              contentDescription = strings.selectAnySurahDropdown,
              tint = MaterialTheme.colorScheme.primary,
            )
          }
        }

        AnimatedVisibility(visible = allSurahsDropdownExpanded) {
          Column(modifier = Modifier.padding(top = 12.dp)) {
            OutlinedTextField(
              value = searchQuery,
              onValueChange = { searchQuery = it },
              leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
              placeholder = { Text(strings.searchHint) },
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              filteredSurahs.forEach { surah ->
                val isOpen = selectedSurahToRead == surah.number
                val isDailyActive = surah.number == state.dailySurah.number
                val isYearlyActive = surah.number == state.yearlySurah.number
                val dailyWin = state.dailySurahWindows.getOrNull(surah.number - 1)
                val yearlyWin = state.yearlySurahWindows.getOrNull(surah.number - 1)

                LaunchedEffect(isOpen) {
                  if (isOpen) onRequestLoadSurah(surah.number)
                }

                Surface(
                  color = if (isOpen || isDailyActive || isYearlyActive) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                  } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                  },
                  shape = RoundedCornerShape(12.dp),
                  border = if (isOpen) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                      modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clickable {
                          selectedSurahToRead = if (isOpen) null else surah.number
                        }
                        .testTag("surah_item_${surah.number}"),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Column(modifier = Modifier.weight(1f)) {
                        Text(
                          text = "${surah.number}. ${surah.transliteration} • ${surah.englishName}",
                          style = MaterialTheme.typography.titleMedium,
                          color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                          text = "${surah.ayahCount} ${strings.ayahsLabel} • ${if (surah.isMakki) "Makki" else "Madani"}",
                          style = MaterialTheme.typography.bodyMedium,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (dailyWin != null) {
                          Text(
                            text = "Daily: ${TimeFormatting.formatTime(dailyWin.first, zoneId)} – ${TimeFormatting.formatTime(dailyWin.second, zoneId)}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.secondary,
                          )
                        }
                        if (yearlyWin != null) {
                          Text(
                            text = "Yearly: ${TimeFormatting.formatShortDateTime(yearlyWin.first, zoneId)} – ${TimeFormatting.formatShortDateTime(yearlyWin.second, zoneId)}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                          )
                        }
                      }
                      Row(verticalAlignment = Alignment.CenterVertically) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                          Text(
                            text = surah.arabicName,
                            fontFamily = AmiriFontFamily,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                          )
                        }
                        Icon(
                          imageVector = if (isOpen) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                          contentDescription = null,
                          tint = MaterialTheme.colorScheme.primary,
                        )
                      }
                    }

                    AnimatedVisibility(visible = isOpen) {
                      SurahArabicReaderBody(
                        surah = surah,
                        textState = state.surahTextStates[surah.number],
                        arabicFontSizeSp = state.settings.arabicFontSizeSp,
                        strings = strings,
                        onChangeFontSize = onChangeArabicFontSize,
                        onRetry = { onRequestLoadSurah(surah.number) },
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
  }
}
