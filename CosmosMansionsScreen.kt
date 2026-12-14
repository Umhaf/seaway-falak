package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import com.example.localization.LocalizedStrings
import com.example.ui.FalakUiState
import com.example.ui.TimeFormatting
import com.example.ui.components.PlanetaryRulerCard
import com.example.ui.components.SiderealMansionCard
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.time.ZoneId

@Composable
fun CosmosMansionsScreen(
  state: FalakUiState,
  strings: LocalizedStrings,
  zoneId: ZoneId,
  modifier: Modifier = Modifier,
) {
  var hoursExpanded by rememberSaveable { mutableStateOf(true) }
  var mansionsExpanded by rememberSaveable { mutableStateOf(true) }

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    PlanetaryRulerCard(
      timing = state.planetaryTiming,
      activeInstantMillis = state.activeInstantMillis,
      zoneId = zoneId,
      strings = strings,
    )

    // Touchable Dropdown for all 24 Planetary Hours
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
            .clickable { hoursExpanded = !hoursExpanded }
            .testTag("planetary_hours_dropdown_toggle"),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = strings.all24PlanetaryHours,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
            )
            Icon(
              imageVector = if (hoursExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
              contentDescription = strings.all24PlanetaryHours,
              tint = MaterialTheme.colorScheme.primary,
            )
          }
        }

        AnimatedVisibility(visible = hoursExpanded) {
          Column(
            modifier = Modifier.padding(top = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            state.planetaryTiming.all24Hours.forEach { hr ->
              val isCurrent = hr.hourNumber == state.planetaryTiming.currentHour.hourNumber
              Surface(
                color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.background.copy(alpha = 0.55f),
                shape = RoundedCornerShape(10.dp),
                border = if (isCurrent) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                      imageVector = if (hr.isDayHour) Icons.Default.WbSunny else Icons.Default.NightlightRound,
                      contentDescription = null,
                      tint = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                      Text(
                        text = "${strings.hourShort} ${hr.hourNumber} • ${hr.planet.symbol} ${hr.planet.englishName}",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                      )
                      Text(
                        text = if (hr.isDayHour) strings.dayHourLabel else strings.nightHourLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }

                  Column(horizontalAlignment = Alignment.End) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                      Text(
                        text = hr.planet.arabicName,
                        fontFamily = AmiriFontFamily,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                      )
                    }
                    Text(
                      text = "${TimeFormatting.formatTime(hr.startTimeMillis, zoneId)} – ${TimeFormatting.formatTime(hr.endTimeMillis, zoneId)}",
                      fontFamily = JetBrainsMonoFontFamily,
                      fontSize = 11.sp,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }
          }
        }
      }
    }

    SiderealMansionCard(
      moonState = state.siderealMoon,
      mansion = state.currentMansion,
      activeInstantMillis = state.activeInstantMillis,
      zoneId = zoneId,
      strings = strings,
      isDropdownExpanded = mansionsExpanded,
      onToggleDropdown = { mansionsExpanded = !mansionsExpanded },
    )
  }
}
