package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CityLocation
import com.example.data.WorldLocationsCatalog
import com.example.localization.AppLocalization
import com.example.localization.LocalizedStrings
import com.example.ui.TimeFormatting
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CelestialGold
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MidnightIndigo
import com.example.ui.theme.WarmParchmentCream
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset

@Composable
fun SacredHeaderBanner(
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(20.dp))
      .border(1.dp, CelestialGold.copy(alpha = 0.45f), RoundedCornerShape(20.dp)),
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_celestial_banner_1796932802823),
      contentDescription = "Celestial geometric sacred header",
      contentScale = ContentScale.Crop,
      modifier = Modifier
        .matchParentSize(),
    )
    Box(
      modifier = Modifier
        .matchParentSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(
              MidnightIndigo.copy(alpha = 0.86f),
              MidnightIndigo.copy(alpha = 0.78f),
              MidnightIndigo.copy(alpha = 0.92f),
            )
          )
        ),
    )
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
          text = "بسم الله الرحمن الرحيم",
          fontFamily = AmiriFontFamily,
          fontSize = 22.sp,
          lineHeight = 30.sp,
          color = CelestialGold,
          textAlign = TextAlign.Center,
          fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "اللهم صل على سيدنا محمد واله وسلم رفيع درجة ودود",
          fontFamily = AmiriFontFamily,
          fontSize = 18.sp,
          lineHeight = 26.sp,
          color = WarmParchmentCream,
          textAlign = TextAlign.Center,
        )
      }
      Spacer(modifier = Modifier.height(6.dp))
      HorizontalDivider(
        color = CelestialGold.copy(alpha = 0.30f),
        thickness = 1.dp,
        modifier = Modifier.fillMaxWidth(0.75f),
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "Seaway technology (07065072691) seawayreal@gmail.com",
        style = MaterialTheme.typography.labelMedium,
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 11.5.sp,
        color = CelestialGold.copy(alpha = 0.95f),
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun UniversalControlBar(
  strings: LocalizedStrings,
  languageCode: String,
  location: CityLocation,
  isLiveMode: Boolean,
  activeInstantMillis: Long,
  darkTheme: Boolean,
  onOpenLanguagePicker: () -> Unit,
  onOpenLocationPicker: () -> Unit,
  onOpenDateTimePicker: () -> Unit,
  onToggleTheme: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val zoneId = remember(location.timeZoneId) {
    runCatching { ZoneId.of(location.timeZoneId) }.getOrElse { ZoneId.systemDefault() }
  }
  val langObj = remember(languageCode) {
    AppLocalization.supportedLanguages.firstOrNull { it.code == languageCode }
      ?: AppLocalization.supportedLanguages.first()
  }

  Row(
    modifier = modifier
      .fillMaxWidth()
      .horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    FilterChip(
      selected = false,
      onClick = onOpenLanguagePicker,
      modifier = Modifier
        .minimumInteractiveComponentSize()
        .testTag("language_picker_chip"),
      leadingIcon = {
        Icon(Icons.Default.Language, contentDescription = strings.selectLanguage, modifier = Modifier.size(18.dp))
      },
      label = {
        Text(text = langObj.nativeName, maxLines = 1)
      },
      colors = FilterChipDefaults.filterChipColors(
        containerColor = MaterialTheme.colorScheme.surface,
        labelColor = MaterialTheme.colorScheme.onSurface,
        iconColor = MaterialTheme.colorScheme.primary,
      ),
    )

    FilterChip(
      selected = false,
      onClick = onOpenLocationPicker,
      modifier = Modifier
        .minimumInteractiveComponentSize()
        .testTag("location_picker_chip"),
      leadingIcon = {
        Icon(Icons.Default.LocationOn, contentDescription = strings.selectCountryCity, modifier = Modifier.size(18.dp))
      },
      label = {
        Text(text = "${location.city}, ${location.countryCode}", maxLines = 1)
      },
      colors = FilterChipDefaults.filterChipColors(
        containerColor = MaterialTheme.colorScheme.surface,
        labelColor = MaterialTheme.colorScheme.onSurface,
        iconColor = MaterialTheme.colorScheme.secondary,
      ),
    )

    FilterChip(
      selected = !isLiveMode,
      onClick = onOpenDateTimePicker,
      modifier = Modifier
        .minimumInteractiveComponentSize()
        .testTag("datetime_picker_chip"),
      leadingIcon = {
        Icon(Icons.Default.AccessTime, contentDescription = strings.selectDateTime, modifier = Modifier.size(18.dp))
      },
      label = {
        val label = if (isLiveMode) {
          "${strings.liveNow} • ${TimeFormatting.formatTime(activeInstantMillis, zoneId)}"
        } else {
          TimeFormatting.formatShortDateTime(activeInstantMillis, zoneId)
        }
        Text(text = label, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, maxLines = 1)
      },
      colors = FilterChipDefaults.filterChipColors(
        containerColor = MaterialTheme.colorScheme.surface,
        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        labelColor = MaterialTheme.colorScheme.onSurface,
        iconColor = MaterialTheme.colorScheme.primary,
      ),
    )

    IconButton(
      onClick = onToggleTheme,
      modifier = Modifier
        .minimumInteractiveComponentSize()
        .testTag("theme_toggle_button"),
    ) {
      Icon(
        imageVector = if (darkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
        contentDescription = "Toggle Light/Dark theme",
        tint = MaterialTheme.colorScheme.primary,
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguagePickerSheet(
  strings: LocalizedStrings,
  selectedCode: String,
  onSelect: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  var query by remember { mutableStateOf("") }
  val filtered = remember(query) {
    val q = query.trim().lowercase()
    if (q.isEmpty()) AppLocalization.supportedLanguages
    else AppLocalization.supportedLanguages.filter {
      it.nativeName.lowercase().contains(q) ||
        it.englishName.lowercase().contains(q) ||
        it.code.lowercase().contains(q)
    }
  }

  ModalBottomSheet(onDismissRequest = onDismiss) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp)
        .padding(bottom = 24.dp),
    ) {
      Text(
        text = strings.selectLanguage,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary,
      )
      Spacer(modifier = Modifier.height(10.dp))
      OutlinedTextField(
        value = query,
        onValueChange = { query = it },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        placeholder = { Text(strings.searchHint) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(modifier = Modifier.height(10.dp))
      LazyColumn(modifier = Modifier.heightIn(max = 380.dp)) {
        items(filtered, key = { it.code }) { lang ->
          val selected = lang.code == selectedCode
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .clickable {
                onSelect(lang.code)
                onDismiss()
              }
              .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
              .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column {
              Text(
                text = lang.nativeName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = lang.englishName,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            if (selected) {
              Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Selected",
                tint = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationPickerSheet(
  strings: LocalizedStrings,
  currentLocation: CityLocation,
  onSelectLocation: (String, String) -> Unit,
  onDismiss: () -> Unit,
) {
  var selectedCountry by remember { mutableStateOf(currentLocation.country) }
  var searchQuery by remember { mutableStateOf("") }

  val matchingCities = remember(searchQuery, selectedCountry) {
    val q = searchQuery.trim().lowercase()
    if (q.isNotEmpty()) {
      WorldLocationsCatalog.allCities.filter {
        it.city.lowercase().contains(q) || it.country.lowercase().contains(q)
      }
    } else {
      WorldLocationsCatalog.citiesForCountry(selectedCountry)
    }
  }

  ModalBottomSheet(onDismissRequest = onDismiss) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp)
        .padding(bottom = 24.dp),
    ) {
      Text(
        text = strings.selectCountryCity,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary,
      )
      Spacer(modifier = Modifier.height(10.dp))
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        placeholder = { Text("${strings.searchHint} (${strings.countryLabel} / ${strings.cityLabel})") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )
      if (searchQuery.isBlank()) {
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = strings.countryLabel,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          WorldLocationsCatalog.countries.forEach { country ->
            FilterChip(
              selected = country == selectedCountry,
              onClick = { selectedCountry = country },
              label = { Text(country) },
            )
          }
        }
      }
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = strings.cityLabel,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(6.dp))
      LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
        items(matchingCities, key = { "${it.country}_${it.city}" }) { city ->
          val isSelected = city.city == currentLocation.city && city.country == currentLocation.country
          Surface(
            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .fillMaxWidth()
              .clickable {
                onSelectLocation(city.country, city.city)
                onDismiss()
              },
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text(
                  text = "${city.city}, ${city.country}",
                  style = MaterialTheme.typography.titleMedium,
                )
                Text(
                  text = "${city.timeZoneId} • ${String.format("%.2f°, %.2f°", city.latitude, city.longitude)}",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              if (isSelected) {
                Icon(Icons.Default.Check, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateTimePickerFlow(
  strings: LocalizedStrings,
  activeInstantMillis: Long,
  zoneId: ZoneId,
  isLiveMode: Boolean,
  onApplyDateTime: (LocalDate, LocalTime) -> Unit,
  onResetToLive: () -> Unit,
  onDismiss: () -> Unit,
) {
  val currentZdt = remember(activeInstantMillis, zoneId) {
    Instant.ofEpochMilli(activeInstantMillis).atZone(zoneId)
  }
  var step by remember { mutableStateOf(0) } // 0 = DatePicker, 1 = TimePicker
  var pickedDate by remember { mutableStateOf(currentZdt.toLocalDate()) }

  val initialDateUtcMillis = remember(currentZdt) {
    currentZdt.toLocalDate().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
  }
  val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialDateUtcMillis)
  val timePickerState = rememberTimePickerState(
    initialHour = currentZdt.hour,
    initialMinute = currentZdt.minute,
    is24Hour = true,
  )

  if (step == 0) {
    DatePickerDialog(
      onDismissRequest = onDismiss,
      confirmButton = {
        TextButton(
          onClick = {
            val ms = datePickerState.selectedDateMillis
            if (ms != null) {
              pickedDate = Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate()
            }
            step = 1
          },
        ) {
          Text(strings.timeLabel)
        }
      },
      dismissButton = {
        Row {
          if (!isLiveMode) {
            TextButton(
              onClick = {
                onResetToLive()
                onDismiss()
              },
            ) {
              Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text(strings.resetToLive)
            }
          }
          TextButton(onClick = onDismiss) {
            Text(strings.closeLabel)
          }
        }
      },
    ) {
      DatePicker(state = datePickerState)
    }
  } else {
    AlertDialog(
      onDismissRequest = onDismiss,
      title = { Text("${strings.selectDateTime} ($pickedDate)") },
      text = {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
          TimePicker(state = timePickerState)
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            onApplyDateTime(pickedDate, LocalTime.of(timePickerState.hour, timePickerState.minute))
            onDismiss()
          },
        ) {
          Text(strings.applyLabel)
        }
      },
      dismissButton = {
        TextButton(onClick = { step = 0 }) {
          Text(strings.dateLabel)
        }
      },
    )
  }
}
