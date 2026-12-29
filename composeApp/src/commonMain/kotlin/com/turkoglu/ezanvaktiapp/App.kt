package com.turkoglu.ezanvaktiapp

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.turkoglu.ezanvaktiapp.data.local.seed.DatabaseSeeder
import com.turkoglu.ezanvaktiapp.data.repository.PreferencesRepository
import com.turkoglu.ezanvaktiapp.domain.model.ThemeMode
import com.turkoglu.ezanvaktiapp.ui.navigation.AppRoute
import com.turkoglu.ezanvaktiapp.ui.screens.DailyReadingScreen
import com.turkoglu.ezanvaktiapp.ui.screens.HadithScreen
import com.turkoglu.ezanvaktiapp.ui.screens.HomeScreen
import com.turkoglu.ezanvaktiapp.ui.screens.MonthlyPrayerTimesScreen
import com.turkoglu.ezanvaktiapp.ui.screens.QuranListScreen
import com.turkoglu.ezanvaktiapp.ui.screens.QuranReaderScreen
import com.turkoglu.ezanvaktiapp.ui.screens.SettingsScreen
import com.turkoglu.ezanvaktiapp.ui.screens.SplashScreen
import com.turkoglu.ezanvaktiapp.ui.screens.SurahTefsirDetailScreen
import com.turkoglu.ezanvaktiapp.ui.screens.TefsirDetailScreen
import com.turkoglu.ezanvaktiapp.ui.screens.TefsirListScreen
import com.turkoglu.ezanvaktiapp.ui.screens.TrackingScreen
import com.turkoglu.ezanvaktiapp.ui.theme.EzanVaktiTheme
import com.turkoglu.ezanvaktiapp.ui.viewmodel.DailyReadingViewModel
import com.turkoglu.ezanvaktiapp.ui.viewmodel.HadithViewModel
import com.turkoglu.ezanvaktiapp.ui.viewmodel.HomeViewModel
import com.turkoglu.ezanvaktiapp.ui.viewmodel.QuranViewModel
import com.turkoglu.ezanvaktiapp.ui.viewmodel.SettingsViewModel
import com.turkoglu.ezanvaktiapp.ui.viewmodel.TefsirViewModel
import com.turkoglu.ezanvaktiapp.ui.viewmodel.TrackingViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.KoinContext
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

private data class BottomTabItem(
    val label: String,
    val icon: ImageVector,
    val route: AppRoute
)

@Composable
@Preview
fun App() {
    KoinContext {
        val preferencesRepository: PreferencesRepository = koinInject()
        val databaseSeeder: DatabaseSeeder = koinInject()
        val preferences by preferencesRepository.preferences.collectAsStateWithLifecycle()

        var isReady by remember { mutableStateOf(false) }

        LaunchedEffect(Unit) {
            databaseSeeder.ensureCoreSeeded()
            delay(450L)
            isReady = true
        }

        LaunchedEffect(isReady) {
            if (isReady) {
                delay(1_200L)
                withContext(Dispatchers.IO) {
                    databaseSeeder.ensureFullContentSeededInBackground()
                }
            }
        }

        EzanVaktiTheme(themeMode = preferences.themeMode) {
            if (!isReady) {
                SplashScreen(statusText = "Kur'an, Tefsir ve Hadis hazırlanıyor...")
            } else {
                EzanVaktiAppShell()
            }
        }
    }
}

@Composable
private fun EzanVaktiAppShell() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val topLevelTabs = listOf(
        BottomTabItem("Ana Sayfa", Icons.Default.Home, AppRoute.Home),
        BottomTabItem("Tefsir", Icons.Default.Info, AppRoute.TefsirList()),
        BottomTabItem("Kur'an", Icons.AutoMirrored.Filled.List, AppRoute.QuranList),
        BottomTabItem("Hadis", Icons.Default.Star, AppRoute.HadithList()),
        BottomTabItem("Ayarlar", Icons.Default.Settings, AppRoute.Settings)
    )

    val showBottomBar = currentDestination == null ||
        currentDestination.hasRoute<AppRoute.Home>() ||
        currentDestination.hasRoute<AppRoute.TefsirList>() ||
        currentDestination.hasRoute<AppRoute.QuranList>() ||
        currentDestination.hasRoute<AppRoute.HadithList>() ||
        currentDestination.hasRoute<AppRoute.Settings>()

    fun navigateToTopLevelTab(route: AppRoute) {
        if (route is AppRoute.Home) {
            val popped = navController.popBackStack<AppRoute.Home>(inclusive = false)
            if (!popped) {
                navController.navigate(AppRoute.Home) {
                    launchSingleTop = true
                }
            }
        } else {
            navController.navigate(route) {
                popUpTo<AppRoute.Home> {
                    inclusive = false
                    saveState = false
                }
                launchSingleTop = true
                restoreState = false
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    topLevelTabs.forEach { tab ->
                        val selected = when (tab.route) {
                            is AppRoute.Home -> currentDestination?.hasRoute<AppRoute.Home>() == true
                            is AppRoute.TefsirList -> currentDestination?.hasRoute<AppRoute.TefsirList>() == true
                            is AppRoute.QuranList -> currentDestination?.hasRoute<AppRoute.QuranList>() == true
                            is AppRoute.HadithList -> currentDestination?.hasRoute<AppRoute.HadithList>() == true
                            is AppRoute.Settings -> currentDestination?.hasRoute<AppRoute.Settings>() == true
                            else -> false
                        }
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (!selected || tab.route is AppRoute.Home) {
                                    navigateToTopLevelTab(tab.route)
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label,
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppRoute.Home,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable<AppRoute.Home> {
                val viewModel: HomeViewModel = koinViewModel()
                val state by viewModel.state.collectAsStateWithLifecycle()
                HomeScreen(
                    state = state,
                    onRefresh = viewModel::refreshPrayerTimes,
                    onSelectManualCity = viewModel::selectManualCity,
                    onLocationPermissionResult = viewModel::onLocationPermissionResult,
                    onOpenLocationPicker = viewModel::openLocationPicker,
                    onDismissLocationPicker = viewModel::dismissLocationPicker,
                    onOpenMonthlyTimes = {
                        navController.navigate(AppRoute.MonthlyTimes)
                    },
                    onOpenDailyReading = { salt ->
                        navController.navigate(AppRoute.DailyReading(shuffleSalt = salt))
                    },
                    onOpenQuranSurah = { surahNum ->
                        navController.navigate(AppRoute.QuranReader(surahNum))
                    },
                    onOpenTefsir = {
                        navigateToTopLevelTab(AppRoute.TefsirList())
                    },
                    onOpenTefsirDetail = { tefsirId ->
                        navController.navigate(AppRoute.TefsirDetail(tefsirId))
                    },
                    onOpenHadith = {
                        navigateToTopLevelTab(AppRoute.HadithList())
                    },
                    onOpenHadithDetail = { hadithId ->
                        navigateToTopLevelTab(AppRoute.HadithList(highlightHadithId = hadithId))
                    },
                    onShuffleDailyPair = viewModel::shuffleDailyPair,
                    onOpenTracking = {
                        navController.navigate(AppRoute.Tracking)
                    }
                )
            }

            composable<AppRoute.MonthlyTimes> {
                val viewModel: HomeViewModel = koinViewModel()
                val state by viewModel.state.collectAsStateWithLifecycle()
                MonthlyPrayerTimesScreen(
                    locationLabel = state.displayLocationLabel,
                    monthlyTimes = state.monthlyPrayerTimes,
                    onBack = { navController.popBackStack() }
                )
            }

            composable<AppRoute.DailyReading> { entry ->
                val route = entry.toRoute<AppRoute.DailyReading>()
                val viewModel: DailyReadingViewModel = koinViewModel()
                val state by viewModel.state.collectAsStateWithLifecycle()

                LaunchedEffect(route.shuffleSalt) {
                    viewModel.applyInitialShuffleSalt(route.shuffleSalt)
                }

                DailyReadingScreen(
                    state = state,
                    onBack = { navController.popBackStack() },
                    onSelectTab = viewModel::selectTab,
                    onShuffleTopic = viewModel::shuffleNextTopic,
                    onToggleCompleted = viewModel::toggleTodayCompleted,
                    onToggleTefsirFavorite = viewModel::toggleTefsirFavorite,
                    onToggleHadithFavorite = viewModel::toggleHadithFavorite,
                    onIncreaseFont = viewModel::increaseFontScale,
                    onDecreaseFont = viewModel::decreaseFontScale,
                    onOpenFullSurahInQuran = { surahNum ->
                        navController.navigate(AppRoute.QuranReader(surahNum))
                    }
                )
            }

            composable<AppRoute.QuranList> {
                val viewModel: QuranViewModel = koinViewModel()
                val state by viewModel.state.collectAsStateWithLifecycle()
                QuranListScreen(
                    state = state,
                    onSearchChange = viewModel::updateSearchQuery,
                    onToggleOfflineOnly = viewModel::toggleOfflineOnlyFilter,
                    onSelectSurah = { surahNum ->
                        navController.navigate(AppRoute.QuranReader(surahNum))
                    }
                )
            }

            composable<AppRoute.QuranReader> { entry ->
                val route = entry.toRoute<AppRoute.QuranReader>()
                val viewModel: QuranViewModel = koinViewModel()
                val state by viewModel.state.collectAsStateWithLifecycle()

                LaunchedEffect(route.surahNumber) {
                    viewModel.openSurah(route.surahNumber)
                }

                QuranReaderScreen(
                    state = state,
                    onBack = { navController.popBackStack() },
                    onRetry = { viewModel.openSurah(route.surahNumber) },
                    onIncreaseFont = viewModel::increaseFontScale,
                    onDecreaseFont = viewModel::decreaseFontScale,
                    onMarkRead = viewModel::markCurrentSurahAsRead,
                    onOpenTefsirForSurah = { surahNum ->
                        navController.navigate(AppRoute.TefsirList(surahNumber = surahNum))
                    }
                )
            }

            composable<AppRoute.TefsirList> { entry ->
                val route = entry.toRoute<AppRoute.TefsirList>()
                val viewModel: TefsirViewModel = koinViewModel()
                val state by viewModel.state.collectAsStateWithLifecycle()

                LaunchedEffect(route.surahNumber) {
                    viewModel.setSurahFilter(route.surahNumber)
                }

                TefsirListScreen(
                    state = state,
                    onSelectTab = viewModel::selectTab,
                    onSearchChange = viewModel::updateSearchQuery,
                    onToggleFavorites = viewModel::toggleOnlyFavorites,
                    onClearSurahFilter = { viewModel.setSurahFilter(null) },
                    onSelectTefsir = { tefsirId ->
                        navController.navigate(AppRoute.TefsirDetail(tefsirId))
                    },
                    onSelectSurahTefsir = { surahNum ->
                        navController.navigate(AppRoute.SurahTefsir(surahNum))
                    },
                    onToggleItemFavorite = viewModel::toggleFavorite
                )
            }

            composable<AppRoute.SurahTefsir> { entry ->
                val route = entry.toRoute<AppRoute.SurahTefsir>()
                val viewModel: TefsirViewModel = koinViewModel()
                val state by viewModel.state.collectAsStateWithLifecycle()

                LaunchedEffect(route.surahNumber) {
                    viewModel.openSurahTefsir(route.surahNumber)
                }

                SurahTefsirDetailScreen(
                    state = state,
                    onBack = { navController.popBackStack() },
                    onSearchChange = viewModel::updateSurahAyahSearchQuery,
                    onIncreaseFont = viewModel::increaseFontScale,
                    onDecreaseFont = viewModel::decreaseFontScale
                )
            }

            composable<AppRoute.TefsirDetail> { entry ->
                val route = entry.toRoute<AppRoute.TefsirDetail>()
                val viewModel: TefsirViewModel = koinViewModel()
                val state by viewModel.state.collectAsStateWithLifecycle()

                LaunchedEffect(route.tefsirId) {
                    viewModel.selectTefsir(route.tefsirId)
                }

                TefsirDetailScreen(
                    tefsir = state.selectedTefsir,
                    fontScale = state.fontScale,
                    onBack = { navController.popBackStack() },
                    onToggleFavorite = viewModel::toggleFavorite,
                    onIncreaseFont = viewModel::increaseFontScale,
                    onDecreaseFont = viewModel::decreaseFontScale
                )
            }

            composable<AppRoute.HadithList> { entry ->
                val route = entry.toRoute<AppRoute.HadithList>()
                val viewModel: HadithViewModel = koinViewModel()
                val state by viewModel.state.collectAsStateWithLifecycle()

                LaunchedEffect(route.highlightHadithId) {
                    route.highlightHadithId?.let { hadithId ->
                        viewModel.openHadithById(hadithId)
                    }
                }

                HadithScreen(
                    state = state,
                    onSelectCategory = viewModel::selectCategory,
                    onSearchChange = viewModel::updateSearchQuery,
                    onOpenDetail = viewModel::openHadithDetail,
                    onToggleFavorite = viewModel::toggleFavorite
                )
            }

            composable<AppRoute.Tracking> {
                val viewModel: TrackingViewModel = koinViewModel()
                val state by viewModel.state.collectAsStateWithLifecycle()
                TrackingScreen(
                    state = state,
                    onTogglePrayer = viewModel::togglePrayer,
                    onBack = { navController.popBackStack() }
                )
            }

            composable<AppRoute.Settings> {
                val viewModel: SettingsViewModel = koinViewModel()
                val state by viewModel.state.collectAsStateWithLifecycle()
                SettingsScreen(
                    state = state,
                    onSelectCity = viewModel::setManualCity,
                    onLocationPermissionResult = viewModel::onLocationPermissionResult,
                    onSelectTheme = viewModel::setThemeMode,
                    onTogglePrayerAlerts = viewModel::setPrayerAlerts,
                    onTogglePreReminder = viewModel::setPrePrayerReminder,
                    onToggleDailyQuote = viewModel::setDailyQuote,
                    onToggleNotificationWidget = viewModel::setNotificationWidgetEnabled,
                    onToggleLockScreenVerse = viewModel::setShowVerseOnLockScreen,
                    onSyncNow = { viewModel.syncMonthlyTimes() }
                )
            }
        }
    }
}

@Preview
@Composable
fun EzanVaktiThemePreview() {
    EzanVaktiTheme(themeMode = ThemeMode.LIGHT) {
        Text("Ezan Vakti")
    }
}
