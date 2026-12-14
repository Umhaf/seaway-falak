package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import com.example.data.AsmaUlHusnaCatalog
import com.example.localization.LocalizedStrings
import com.example.ui.FalakUiState
import com.example.ui.TimeFormatting
import com.example.ui.components.DivineNameMovementCard
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.time.ZoneId

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NamesAbjadScreen(
  state: FalakUiState,
  strings: LocalizedStrings,
  zoneId: ZoneId,
  onUpdateCustomAbjad: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var allNamesExpanded by rememberSaveable { mutableStateOf(true) }
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var expandedNameNumber by rememberSaveable { mutableStateOf<Int?>(null) }

  val filteredNames = remember(searchQuery) {
    val q = searchQuery.trim().lowercase()
    if (q.isEmpty()) AsmaUlHusnaCatalog.allNames
    else AsmaUlHusnaCatalog.allNames.filter {
      it.number.toString() == q ||
        it.transliteration.lowercase().contains(q) ||
        it.meaningEn.lowercase().contains(q) ||
        it.arabic.contains(q) ||
        it.abjad.totalValue.toString() == q
    }
  }

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    DivineNameMovementCard(
      title = strings.dailyNameMovement,
      name = state.dailyName,
      slice = state.dailyNameSlice,
      activeInstantMillis = state.activeInstantMillis,
      zoneId = zoneId,
      strings = strings,
      isYearly = false,
    )

    DivineNameMovementCard(
      title = strings.yearlyNameMovement,
      name = state.yearlyName,
      slice = state.yearlyNameSlice,
      activeInstantMillis = state.activeInstantMillis,
      zoneId = zoneId,
      strings = strings,
      isYearly = true,
    )

    // Interactive Custom Abjad Calculator (excluding ال)
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Text(
          text = strings.customAbjadCalculator,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
          value = state.customAbjadInput,
          onValueChange = onUpdateCustomAbjad,
          label = { Text(strings.enterArabicTextHint) },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("custom_abjad_input"),
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = strings.abjadBreakdownTitle,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (state.customAbjadResult.strippedArabic.isNotBlank()) {
              CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                  text = state.customAbjadResult.strippedArabic,
                  fontFamily = AmiriFontFamily,
                  fontSize = 20.sp,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
          Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(12.dp),
          ) {
            Text(
              text = "${state.customAbjadResult.totalValue}",
              fontFamily = JetBrainsMonoFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 24.sp,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
          }
        }
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          state.customAbjadResult.letterBreakdown.forEach { item ->
            Surface(
              color = MaterialTheme.colorScheme.surfaceVariant,
              shape = RoundedCornerShape(6.dp),
            ) {
              Text(
                text = "${item.letter}=${item.value}",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              )
            }
          }
        }
      }
    }

    // All 99 Names Touchable Dropdown List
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
            .clickable { allNamesExpanded = !allNamesExpanded }
            .testTag("all_99_names_dropdown_toggle"),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = strings.all99NamesDropdown,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
            )
            Icon(
              imageVector = if (allNamesExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
              contentDescription = strings.all99NamesDropdown,
              tint = MaterialTheme.colorScheme.primary,
            )
          }
        }

        AnimatedVisibility(visible = allNamesExpanded) {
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
              filteredNames.forEach { name ->
                val isOpen = expandedNameNumber == name.number
                val isDaily = name.number == state.dailyName.number
                val isYearly = name.number == state.yearlyName.number
                val dailyWin = state.dailyNameWindows.getOrNull(name.number - 1)
                val yearlyWin = state.yearlyNameWindows.getOrNull(name.number - 1)

                Surface(
                  color = if (isOpen || isDaily || isYearly) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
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
                          expandedNameNumber = if (isOpen) null else name.number
                        }
                        .testTag("divine_name_item_${name.number}"),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Column(modifier = Modifier.weight(1f)) {
                        Text(
                          text = "${name.number}. ${name.transliteration}",
                          style = MaterialTheme.typography.titleMedium,
                          color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                          text = name.meaningEn,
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

                      Column(horizontalAlignment = Alignment.End) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                          Text(
                            text = name.arabic,
                            fontFamily = AmiriFontFamily,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                          )
                        }
                        Surface(
                          color = MaterialTheme.colorScheme.primaryContainer,
                          shape = RoundedCornerShape(6.dp),
                        ) {
                          Text(
                            text = "Abjad: ${name.abjad.totalValue}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                          )
                        }
                      }
                    }

                    AnimatedVisibility(visible = isOpen) {
                      Column(modifier = Modifier.padding(top = 8.dp)) {
                        Text(
                          text = "${strings.abjadBreakdownTitle}: ${name.abjad.strippedArabic} = ${name.abjad.totalValue}",
                          style = MaterialTheme.typography.labelMedium,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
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
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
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
      }
    }
  }
}
