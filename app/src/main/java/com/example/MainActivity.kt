package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.ImportContacts
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.ImportContacts
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.ReaderViewMode
import com.example.ui.screens.AppUpdateCallbacks
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.CollectionsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MushafScreen
import com.example.ui.screens.ParahScreen
import com.example.ui.screens.ReaderScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.AasanQuranTheme
import com.example.ui.theme.LocalAasanColors
import com.example.ui.viewmodel.BookmarksViewModel
import com.example.ui.viewmodel.CollectionsViewModel
import com.example.ui.viewmodel.HomeViewModel
import com.example.ui.viewmodel.ReaderViewModel
import com.example.ui.viewmodel.SearchViewModel

object Routes {
    const val COLLECTIONS = "collections?tab={tab}"
    const val PARAH = "parah"
    const val HOME = "home"
    const val MUSHAF = "mushaf"
    const val BOOKMARKS = "bookmarks?tab={tab}"
    const val SEARCH = "search"
    const val READER_SURAH = "reader_surah/{surahId}?ayah={ayahNumber}&mushaf={mushaf}"
    const val READER_PARAH = "reader_parah/{parahNumber}"

    fun collections(tab: Int = 0): String = "collections?tab=$tab"
    fun bookmarks(tab: Int = 0): String = "bookmarks?tab=$tab"
    fun readerSurah(surahId: Int, ayahNumber: Int = 1, mushaf: Boolean = false): String =
        "reader_surah/$surahId?ayah=$ayahNumber&mushaf=$mushaf"
    fun readerParah(parahNumber: Int): String =
        "reader_parah/$parahNumber"
}

private data class TopLevelDestination(
    val baseRoute: String,
    val navRoute: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

// Exact 5-tab order from reference screenshots: Collections | Parah | Quran (center) | Mushaf | Bookmarks
private val TOP_LEVEL_DESTINATIONS = listOf(
    TopLevelDestination(
        baseRoute = Routes.COLLECTIONS,
        navRoute = Routes.collections(0),
        label = "Collections",
        selectedIcon = Icons.Filled.Folder,
        unselectedIcon = Icons.Outlined.Folder,
        testTag = "nav_collections"
    ),
    TopLevelDestination(
        baseRoute = Routes.PARAH,
        navRoute = Routes.PARAH,
        label = "Parah",
        selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
        unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
        testTag = "nav_parah"
    ),
    TopLevelDestination(
        baseRoute = Routes.HOME,
        navRoute = Routes.HOME,
        label = "Quran",
        selectedIcon = Icons.Filled.AutoStories,
        unselectedIcon = Icons.Outlined.AutoStories,
        testTag = "nav_home"
    ),
    TopLevelDestination(
        baseRoute = Routes.MUSHAF,
        navRoute = Routes.MUSHAF,
        label = "Mushaf",
        selectedIcon = Icons.Filled.ImportContacts,
        unselectedIcon = Icons.Outlined.ImportContacts,
        testTag = "nav_mushaf"
    ),
    TopLevelDestination(
        baseRoute = Routes.BOOKMARKS,
        navRoute = Routes.bookmarks(0),
        label = "Bookmarks",
        selectedIcon = Icons.Filled.Bookmark,
        unselectedIcon = Icons.Outlined.BookmarkBorder,
        testTag = "nav_bookmarks"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AasanQuranApp()
        }
    }
}

@Composable
fun AasanQuranApp() {
    val homeViewModel: HomeViewModel = viewModel()
    val readerSettings by homeViewModel.readerSettings.collectAsStateWithLifecycle()
    val homeUiState by homeViewModel.uiState.collectAsStateWithLifecycle()
    val audioState by homeViewModel.audioState.collectAsStateWithLifecycle()
    val updateState by homeViewModel.updateState.collectAsStateWithLifecycle()

    val updateCallbacks = AppUpdateCallbacks(
        updateState = updateState,
        currentVersionName = homeViewModel.currentVersionName,
        onCheckForUpdates = homeViewModel::checkForUpdatesManual,
        onDownloadUpdate = homeViewModel::downloadUpdate,
        canInstallPackages = homeViewModel::canInstallPackages,
        buildInstallPermissionIntent = homeViewModel::buildInstallPermissionIntent,
        buildInstallApkIntent = homeViewModel::buildInstallApkIntent
    )

    AasanQuranTheme(readingTheme = readerSettings.readingTheme) {
        val colors = LocalAasanColors.current
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route
        val showTopLevelNav = currentRoute in setOf(
            Routes.COLLECTIONS,
            Routes.PARAH,
            Routes.HOME,
            Routes.MUSHAF,
            Routes.BOOKMARKS
        )

        fun navigateTopLevel(route: String) {
            navController.navigate(route) {
                popUpTo(Routes.HOME) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 600.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (showTopLevelNav && !useNavRail) {
                        Column {
                            HorizontalDivider(
                                thickness = 0.7.dp,
                                color = colors.cardDivider
                            )
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 0.dp
                            ) {
                                TOP_LEVEL_DESTINATIONS.forEach { dest ->
                                    val selected = currentRoute == dest.baseRoute
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            if (!selected) navigateTopLevel(dest.navRoute)
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = dest.label,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                                    fontSize = 11.sp
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            indicatorColor = Color.Transparent
                                        ),
                                        modifier = Modifier.testTag(dest.testTag)
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (showTopLevelNav && useNavRail) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            TOP_LEVEL_DESTINATIONS.forEach { dest ->
                                val selected = currentRoute == dest.baseRoute
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        if (!selected) navigateTopLevel(dest.navRoute)
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = { Text(dest.label) },
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME,
                        modifier = Modifier.weight(1f)
                    ) {
                        composable(Routes.HOME) {
                            HomeScreen(
                                uiState = homeUiState,
                                settings = readerSettings,
                                audioState = audioState,
                                updateCallbacks = updateCallbacks,
                                onFilterQueryChange = homeViewModel::updateSurahFilter,
                                onOpenSurah = { surahId, ayah ->
                                    navController.navigate(Routes.readerSurah(surahId, ayah, mushaf = false))
                                },
                                onPlaySurahAudio = homeViewModel::playSurahRecitation,
                                onOpenSearch = { navController.navigate(Routes.SEARCH) },
                                onOpenNotes = { navController.navigate(Routes.collections(1)) },
                                onToggleQuickNightMode = homeViewModel::toggleQuickNightMode,
                                onThemeChange = homeViewModel::setReadingTheme,
                                onArabicFontSizeChange = homeViewModel::setArabicFontSize,
                                onUrduFontSizeChange = homeViewModel::setUrduFontSize,
                                onTranslatorChange = homeViewModel::setUrduTranslator,
                                onUrduFontChange = homeViewModel::setUrduFontChoice,
                                onCityChange = homeViewModel::setPrayerCityKey,
                                onExportBackup = homeViewModel::exportBackupJson,
                                onImportBackup = homeViewModel::importBackupJson
                            )
                        }

                        composable(Routes.PARAH) {
                            ParahScreen(
                                uiState = homeUiState,
                                settings = readerSettings,
                                updateCallbacks = updateCallbacks,
                                onFilterChange = homeViewModel::updateParahFilter,
                                onOpenParah = { parahNum ->
                                    navController.navigate(Routes.readerParah(parahNum))
                                },
                                onOpenBookmarks = { navigateTopLevel(Routes.bookmarks(0)) },
                                onOpenTranslationTab = { navigateTopLevel(Routes.HOME) },
                                onResumeLastRead = { surahId, ayah ->
                                    navController.navigate(Routes.readerSurah(surahId, ayah, mushaf = false))
                                },
                                onToggleQuickNightMode = homeViewModel::toggleQuickNightMode,
                                onThemeChange = homeViewModel::setReadingTheme,
                                onArabicFontSizeChange = homeViewModel::setArabicFontSize,
                                onUrduFontSizeChange = homeViewModel::setUrduFontSize,
                                onTranslatorChange = homeViewModel::setUrduTranslator,
                                onUrduFontChange = homeViewModel::setUrduFontChoice,
                                onCityChange = homeViewModel::setPrayerCityKey,
                                onExportBackup = homeViewModel::exportBackupJson,
                                onImportBackup = homeViewModel::importBackupJson
                            )
                        }

                        composable(Routes.MUSHAF) {
                            MushafScreen(
                                uiState = homeUiState,
                                settings = readerSettings,
                                updateCallbacks = updateCallbacks,
                                onFilterQueryChange = homeViewModel::updateSurahFilter,
                                onOpenSurahMushaf = { surahId, ayah ->
                                    navController.navigate(Routes.readerSurah(surahId, ayah, mushaf = true))
                                },
                                onPlaySurahAudio = homeViewModel::playSurahRecitation,
                                onOpenSurahBookmarks = { navigateTopLevel(Routes.bookmarks(1)) },
                                onOpenTranslationTab = { navigateTopLevel(Routes.HOME) },
                                onToggleQuickNightMode = homeViewModel::toggleQuickNightMode,
                                onThemeChange = homeViewModel::setReadingTheme,
                                onArabicFontSizeChange = homeViewModel::setArabicFontSize,
                                onUrduFontSizeChange = homeViewModel::setUrduFontSize,
                                onTranslatorChange = homeViewModel::setUrduTranslator,
                                onUrduFontChange = homeViewModel::setUrduFontChoice,
                                onCityChange = homeViewModel::setPrayerCityKey,
                                onExportBackup = homeViewModel::exportBackupJson,
                                onImportBackup = homeViewModel::importBackupJson
                            )
                        }

                        composable(
                            route = Routes.COLLECTIONS,
                            arguments = listOf(
                                navArgument("tab") {
                                    type = NavType.IntType
                                    defaultValue = 0
                                }
                            )
                        ) { entry ->
                            val initialTab = entry.arguments?.getInt("tab") ?: 0
                            val collectionsViewModel: CollectionsViewModel = viewModel()
                            val collections by collectionsViewModel.collections.collectAsStateWithLifecycle()
                            val collectionItems by collectionsViewModel.collectionItems.collectAsStateWithLifecycle()
                            val notes by collectionsViewModel.notes.collectAsStateWithLifecycle()

                            CollectionsScreen(
                                collections = collections,
                                collectionItems = collectionItems,
                                notes = notes,
                                urduFontChoice = readerSettings.urduFontChoice,
                                initialTab = initialTab,
                                onCreateCollection = collectionsViewModel::createCollection,
                                onDeleteCollection = collectionsViewModel::deleteCollection,
                                onRemoveItem = collectionsViewModel::removeItemFromCollection,
                                onDeleteNote = collectionsViewModel::deleteNote,
                                onOpenAyah = { surahId, ayahNumber ->
                                    navController.navigate(Routes.readerSurah(surahId, ayahNumber))
                                }
                            )
                        }

                        composable(
                            route = Routes.BOOKMARKS,
                            arguments = listOf(
                                navArgument("tab") {
                                    type = NavType.IntType
                                    defaultValue = 0
                                }
                            )
                        ) { entry ->
                            val initialTab = entry.arguments?.getInt("tab") ?: 0
                            val bookmarksViewModel: BookmarksViewModel = viewModel()
                            val ayahBookmarks by bookmarksViewModel.ayahBookmarks.collectAsStateWithLifecycle()
                            val surahBookmarks by bookmarksViewModel.surahBookmarks.collectAsStateWithLifecycle()
                            BookmarksScreen(
                                ayahBookmarks = ayahBookmarks,
                                surahBookmarks = surahBookmarks,
                                urduFontChoice = readerSettings.urduFontChoice,
                                initialTab = initialTab,
                                onOpenAyahBookmark = { surahId, ayahNumber ->
                                    navController.navigate(Routes.readerSurah(surahId, ayahNumber))
                                },
                                onOpenSurahBookmark = { surahId ->
                                    navController.navigate(Routes.readerSurah(surahId, 1))
                                },
                                onDeleteAyahBookmark = bookmarksViewModel::removeAyahBookmark,
                                onDeleteSurahBookmark = bookmarksViewModel::removeSurahBookmark
                            )
                        }

                        composable(Routes.SEARCH) {
                            val searchViewModel: SearchViewModel = viewModel()
                            val query by searchViewModel.query.collectAsStateWithLifecycle()
                            val searchScope by searchViewModel.scope.collectAsStateWithLifecycle()
                            val searchState by searchViewModel.uiState.collectAsStateWithLifecycle()
                            SearchScreen(
                                query = query,
                                searchScope = searchScope,
                                uiState = searchState,
                                urduFontChoice = readerSettings.urduFontChoice,
                                onBack = { navController.popBackStack() },
                                onQueryChange = searchViewModel::onQueryChange,
                                onScopeChange = searchViewModel::onScopeChange,
                                onRunSearch = searchViewModel::runSearchNow,
                                onOpenResult = { surahId, ayahNumber ->
                                    navController.navigate(Routes.readerSurah(surahId, ayahNumber))
                                }
                            )
                        }

                        composable(
                            route = Routes.READER_SURAH,
                            arguments = listOf(
                                navArgument("surahId") { type = NavType.IntType },
                                navArgument("ayahNumber") {
                                    type = NavType.IntType
                                    defaultValue = 1
                                },
                                navArgument("mushaf") {
                                    type = NavType.BoolType
                                    defaultValue = false
                                }
                            )
                        ) { entry ->
                            val surahId = entry.arguments?.getInt("surahId") ?: 1
                            val ayahNumber = entry.arguments?.getInt("ayahNumber") ?: 1
                            val openMushaf = entry.arguments?.getBoolean("mushaf") ?: false
                            val readerViewModel: ReaderViewModel = viewModel()
                            LaunchedEffect(surahId, ayahNumber, openMushaf) {
                                if (openMushaf) {
                                    readerViewModel.setReaderViewMode(ReaderViewMode.MUSHAF)
                                } else if (readerSettings.readerViewMode == ReaderViewMode.MUSHAF) {
                                    readerViewModel.setReaderViewMode(ReaderViewMode.WORD_BY_WORD)
                                }
                                readerViewModel.loadSurah(surahId, ayahNumber)
                            }
                            ReaderRouteContent(
                                readerViewModel = readerViewModel,
                                onBack = { navController.popBackStack() },
                                onNavigateSurah = { nextId ->
                                    val stayMushaf = readerSettings.readerViewMode == ReaderViewMode.MUSHAF
                                    navController.navigate(Routes.readerSurah(nextId, 1, mushaf = stayMushaf)) {
                                        popUpTo(Routes.HOME)
                                    }
                                },
                                onNavigateParah = { nextParah ->
                                    navController.navigate(Routes.readerParah(nextParah)) {
                                        popUpTo(Routes.HOME)
                                    }
                                },
                                onJumpToAyah = { sId, aId ->
                                    val stayMushaf = readerSettings.readerViewMode == ReaderViewMode.MUSHAF
                                    navController.navigate(Routes.readerSurah(sId, aId, mushaf = stayMushaf)) {
                                        popUpTo(Routes.HOME)
                                    }
                                }
                            )
                        }

                        composable(
                            route = Routes.READER_PARAH,
                            arguments = listOf(
                                navArgument("parahNumber") { type = NavType.IntType }
                            )
                        ) { entry ->
                            val parahNumber = entry.arguments?.getInt("parahNumber") ?: 1
                            val readerViewModel: ReaderViewModel = viewModel()
                            LaunchedEffect(parahNumber) {
                                readerViewModel.loadParah(parahNumber)
                            }
                            ReaderRouteContent(
                                readerViewModel = readerViewModel,
                                onBack = { navController.popBackStack() },
                                onNavigateSurah = { nextId ->
                                    navController.navigate(Routes.readerSurah(nextId, 1)) {
                                        popUpTo(Routes.HOME)
                                    }
                                },
                                onNavigateParah = { nextParah ->
                                    navController.navigate(Routes.readerParah(nextParah)) {
                                        popUpTo(Routes.HOME)
                                    }
                                },
                                onJumpToAyah = { sId, aId ->
                                    navController.navigate(Routes.readerSurah(sId, aId)) {
                                        popUpTo(Routes.HOME)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReaderRouteContent(
    readerViewModel: ReaderViewModel,
    onBack: () -> Unit,
    onNavigateSurah: (Int) -> Unit,
    onNavigateParah: (Int) -> Unit,
    onJumpToAyah: (Int, Int) -> Unit
) {
    val readerState by readerViewModel.uiState.collectAsStateWithLifecycle()
    val bookmarkedIds by readerViewModel.bookmarkedGlobalNumbers.collectAsStateWithLifecycle()
    val bookmarkedSurahIds by readerViewModel.bookmarkedSurahIds.collectAsStateWithLifecycle()
    val notesMap by readerViewModel.notesByGlobalNumber.collectAsStateWithLifecycle()
    val collections by readerViewModel.collections.collectAsStateWithLifecycle()
    val settings by readerViewModel.readerSettings.collectAsStateWithLifecycle()
    val audioState by readerViewModel.audioState.collectAsStateWithLifecycle()

    ReaderScreen(
        uiState = readerState,
        bookmarkedIds = bookmarkedIds,
        bookmarkedSurahIds = bookmarkedSurahIds,
        notesMap = notesMap,
        collections = collections,
        settings = settings,
        audioState = audioState,
        isSectionDownloaded = readerViewModel::isSectionDownloaded,
        onBack = onBack,
        onNavigateSurah = onNavigateSurah,
        onNavigateParah = onNavigateParah,
        onJumpToAyah = onJumpToAyah,
        onToggleBookmark = readerViewModel::toggleBookmark,
        onToggleSurahBookmark = readerViewModel::toggleSurahBookmark,
        onMarkLastRead = readerViewModel::markLastRead,
        onSaveNote = readerViewModel::saveNote,
        onAddToCollection = readerViewModel::addToCollection,
        onCreateAndAddToCollection = readerViewModel::createAndAddToCollection,
        onPlayFromAyah = readerViewModel::playFromAyah,
        onPlaySection = readerViewModel::playSection,
        onDownloadSectionOffline = readerViewModel::downloadSectionOffline,
        onTogglePlayPause = readerViewModel::togglePlayPause,
        onPreviousAyah = readerViewModel::previousAyah,
        onNextAyah = readerViewModel::nextAyah,
        onSeekTo = readerViewModel::seekTo,
        onSkipBy = readerViewModel::skipBy,
        onToggleRepeat = readerViewModel::toggleRepeatAyah,
        onStopAudio = readerViewModel::stopAudio,
        onArabicFontSizeChange = readerViewModel::setArabicFontSize,
        onUrduFontSizeChange = readerViewModel::setUrduFontSize,
        onShowUrduChange = readerViewModel::setShowUrduTranslation,
        onThemeChange = readerViewModel::setReadingTheme,
        onTranslatorChange = readerViewModel::setUrduTranslator,
        onUrduFontChange = readerViewModel::setUrduFontChoice,
        onViewModeChange = readerViewModel::setReaderViewMode,
        onReciterChange = readerViewModel::setSelectedReciter,
        onPlayUrduAudioChange = readerViewModel::setPlayUrduAudioAfterAyah
    )
}
