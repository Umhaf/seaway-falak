package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.localization.AppLocalization
import com.example.ui.FalakViewModel
import com.example.ui.components.DateTimePickerFlow
import com.example.ui.components.LanguagePickerSheet
import com.example.ui.components.LocationPickerSheet
import com.example.ui.components.SacredHeaderBanner
import com.example.ui.components.UniversalControlBar
import com.example.ui.screens.CosmosMansionsScreen
import com.example.ui.screens.NamesAbjadScreen
import com.example.ui.screens.SurahsScreen
import com.example.ui.screens.TodayDashboardScreen
import com.example.ui.theme.SeawayFalakTheme
import java.time.ZoneId

private enum class AppTab {
  TODAY, SURAHS, NAMES, COSMOS
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: FalakViewModel = viewModel()
      val state by viewModel.uiState.collectAsStateWithLifecycle()

      SeawayFalakTheme(darkTheme = state.settings.darkTheme) {
        SeawayFalakApp(
          state = state,
          onSelectLanguage = viewModel::setLanguage,
          onSelectLocation = viewModel::setLocation,
          onApplyDateTime = viewModel::setCustomDateTime,
          onResetToLive = viewModel::resetToLive,
          onToggleTheme = { viewModel.setDarkTheme(!state.settings.darkTheme) },
          onRequestLoadSurah = viewModel::ensureSurahLoaded,
          onChangeArabicFontSize = viewModel::setArabicFontSize,
          onUpdateCustomAbjad = viewModel::updateCustomAbjadInput,
        )
      }
    }
  }
}

@Composable
private fun SeawayFalakApp(
  state: com.example.ui.FalakUiState,
  onSelectLanguage: (String) -> Unit,
  onSelectLocation: (String, String) -> Unit,
  onApplyDateTime: (java.time.LocalDate, java.time.LocalTime) -> Unit,
  onResetToLive: () -> Unit,
  onToggleTheme: () -> Unit,
  onRequestLoadSurah: (Int) -> Unit,
  onChangeArabicFontSize: (Float) -> Unit,
  onUpdateCustomAbjad: (String) -> Unit,
) {
  var currentTab by rememberSaveable { mutableStateOf(AppTab.TODAY) }
  var showLanguageSheet by remember { mutableStateOf(false) }
  var showLocationSheet by remember { mutableStateOf(false) }
  var showDateTimePicker by remember { mutableStateOf(false) }

  if (currentTab != AppTab.TODAY) {
    BackHandler { currentTab = AppTab.TODAY }
  }

  val strings = remember(state.settings.languageCode) {
    AppLocalization.stringsFor(state.settings.languageCode)
  }
  val isRtlLang = remember(state.settings.languageCode) {
    AppLocalization.supportedLanguages.firstOrNull { it.code == state.settings.languageCode }?.isRtl == true
  }
  val zoneId = remember(state.selectedLocation.timeZoneId) {
    runCatching { ZoneId.of(state.selectedLocation.timeZoneId) }.getOrElse { ZoneId.systemDefault() }
  }

  val navItems = remember(strings) {
    listOf(
      Triple(AppTab.TODAY, strings.tabToday, Icons.Filled.Today to Icons.Outlined.Today),
      Triple(AppTab.SURAHS, strings.tabSurahs, Icons.Filled.MenuBook to Icons.Outlined.MenuBook),
      Triple(AppTab.NAMES, strings.tabNames, Icons.Filled.AutoAwesome to Icons.Outlined.AutoAwesome),
      Triple(AppTab.COSMOS, strings.tabCosmos, Icons.Filled.NightsStay to Icons.Outlined.NightsStay),
    )
  }

  CompositionLocalProvider(
    LocalLayoutDirection provides if (isRtlLang) LayoutDirection.Rtl else LayoutDirection.Ltr
  ) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val useNavRail = maxWidth >= 680.dp

      Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
          if (!useNavRail) {
            NavigationBar(
              modifier = Modifier.navigationBarsPadding(),
              containerColor = MaterialTheme.colorScheme.surface,
            ) {
              navItems.forEach { (tab, label, icons) ->
                val selected = currentTab == tab
                NavigationBarItem(
                  selected = selected,
                  onClick = { currentTab = tab },
                  modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                  icon = {
                    Icon(
                      imageVector = if (selected) icons.first else icons.second,
                      contentDescription = label,
                    )
                  },
                  label = {
                    Text(text = label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  },
                )
              }
            }
          }
        },
      ) { innerPadding ->
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        ) {
          if (useNavRail) {
            NavigationRail(
              modifier = Modifier.fillMaxHeight(),
              containerColor = MaterialTheme.colorScheme.surface,
            ) {
              Spacer(modifier = Modifier.height(16.dp))
              navItems.forEach { (tab, label, icons) ->
                val selected = currentTab == tab
                NavigationRailItem(
                  selected = selected,
                  onClick = { currentTab = tab },
                  modifier = Modifier.testTag("nav_rail_${tab.name.lowercase()}"),
                  icon = {
                    Icon(
                      imageVector = if (selected) icons.first else icons.second,
                      contentDescription = label,
                    )
                  },
                  label = { Text(label, maxLines = 1) },
                )
              }
            }
          }

          Column(
            modifier = Modifier
              .weight(1f)
              .fillMaxHeight()
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              SacredHeaderBanner()

              UniversalControlBar(
                strings = strings,
                languageCode = state.settings.languageCode,
                location = state.selectedLocation,
                isLiveMode = state.isLiveMode,
                activeInstantMillis = state.activeInstantMillis,
                darkTheme = state.settings.darkTheme,
                onOpenLanguagePicker = { showLanguageSheet = true },
                onOpenLocationPicker = { showLocationSheet = true },
                onOpenDateTimePicker = { showDateTimePicker = true },
                onToggleTheme = onToggleTheme,
              )

              when (currentTab) {
                AppTab.TODAY -> TodayDashboardScreen(
                  state = state,
                  strings = strings,
                  zoneId = zoneId,
                  onRequestLoadSurah = onRequestLoadSurah,
                  onChangeArabicFontSize = onChangeArabicFontSize,
                )

                AppTab.SURAHS -> SurahsScreen(
                  state = state,
                  strings = strings,
                  zoneId = zoneId,
                  onRequestLoadSurah = onRequestLoadSurah,
                  onChangeArabicFontSize = onChangeArabicFontSize,
                )

                AppTab.NAMES -> NamesAbjadScreen(
                  state = state,
                  strings = strings,
                  zoneId = zoneId,
                  onUpdateCustomAbjad = onUpdateCustomAbjad,
                )

                AppTab.COSMOS -> CosmosMansionsScreen(
                  state = state,
                  strings = strings,
                  zoneId = zoneId,
                )
              }

              Spacer(modifier = Modifier.height(16.dp))
            }
          }
        }
      }
    }
  }

  if (showLanguageSheet) {
    LanguagePickerSheet(
      strings = strings,
      selectedCode = state.settings.languageCode,
      onSelect = onSelectLanguage,
      onDismiss = { showLanguageSheet = false },
    )
  }

  if (showLocationSheet) {
    LocationPickerSheet(
      strings = strings,
      currentLocation = state.selectedLocation,
      onSelectLocation = onSelectLocation,
      onDismiss = { showLocationSheet = false },
    )
  }

  if (showDateTimePicker) {
    DateTimePickerFlow(
      strings = strings,
      activeInstantMillis = state.activeInstantMillis,
      zoneId = zoneId,
      isLiveMode = state.isLiveMode,
      onApplyDateTime = onApplyDateTime,
      onResetToLive = onResetToLive,
      onDismiss = { showDateTimePicker = false },
    )
  }
}
