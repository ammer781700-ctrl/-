package com.example.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.LibraryItemEntity
import com.example.data.model.ItemCategory
import com.example.ui.screens.BayanScreen
import com.example.ui.screens.FahmScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IslamicToolsScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.WijhahTheme

object WijhahRoutes {
    const val HOME = "home"
    const val FAHM = "fahm"
    const val BAYAN = "bayan"
    const val LIBRARY = "library"
    const val ISLAMIC = "islamic"
    const val SETTINGS = "settings"
}

private data class NavDestination(
    val route: String,
    val arLabel: String,
    val enLabel: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val primaryDestinations = listOf(
    NavDestination(WijhahRoutes.HOME, "الرئيسية", "Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavDestination(WijhahRoutes.FAHM, "فَهْم", "Fahm", Icons.Rounded.MenuBook, Icons.Outlined.MenuBook, "nav_fahm"),
    NavDestination(WijhahRoutes.BAYAN, "بَيَان", "Bayan", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_bayan"),
    NavDestination(WijhahRoutes.LIBRARY, "المكتبة", "Library", Icons.Rounded.Bookmarks, Icons.Outlined.Bookmarks, "nav_library"),
    NavDestination(WijhahRoutes.ISLAMIC, "الإسلامية", "Islamic", Icons.Rounded.Mosque, Icons.Outlined.Mosque, "nav_islamic")
)

@Composable
fun WijhahApp(viewModel: WijhahViewModel = viewModel()) {
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val allItems by viewModel.allLibraryItems.collectAsStateWithLifecycle()
    val recentItems by viewModel.recentItems.collectAsStateWithLifecycle()
    val totalCount by viewModel.totalCount.collectAsStateWithLifecycle()
    val fahmCount by viewModel.fahmCount.collectAsStateWithLifecycle()
    val bayanCount by viewModel.bayanCount.collectAsStateWithLifecycle()
    val fahmForm by viewModel.fahmForm.collectAsStateWithLifecycle()
    val fahmAiState by viewModel.fahmAiState.collectAsStateWithLifecycle()
    val bayanForm by viewModel.bayanForm.collectAsStateWithLifecycle()
    val bayanAiState by viewModel.bayanAiState.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: WijhahRoutes.HOME
    val snackbarHostState = remember { SnackbarHostState() }
    var pendingLibraryOpen by remember { mutableStateOf<LibraryItemEntity?>(null) }

    LaunchedEffect(Unit) {
        viewModel.snackbarMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    fun navigateToPrimary(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    WijhahTheme(
        themeMode = prefs.themeMode,
        language = prefs.language
    ) {
        val isArabic = prefs.language == AppLanguage.ARABIC
        val showPrimaryNav = currentRoute != WijhahRoutes.SETTINGS

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 720.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                contentWindowInsets = WindowInsets.statusBars,
                bottomBar = {
                    if (showPrimaryNav && !useNavRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 3.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            primaryDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToPrimary(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = if (isArabic) dest.arLabel else dest.enLabel
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = if (isArabic) dest.arLabel else dest.enLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
                                )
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
                    if (showPrimaryNav && useNavRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxHeight()
                                .windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            primaryDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateToPrimary(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = if (isArabic) dest.arLabel else dest.enLabel
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = if (isArabic) dest.arLabel else dest.enLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                            NavigationRailItem(
                                selected = currentRoute == WijhahRoutes.SETTINGS,
                                onClick = { navController.navigate(WijhahRoutes.SETTINGS) },
                                icon = {
                                    Icon(
                                        Icons.Outlined.Settings,
                                        contentDescription = if (isArabic) "الإعدادات" else "Settings"
                                    )
                                },
                                label = {
                                    Text(
                                        if (isArabic) "الإعدادات" else "Settings",
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                }
                            )
                        }
                    }

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Crossfade(targetState = useNavRail, label = "adaptive_container") { rail ->
                            Box(
                                modifier = if (rail) Modifier.widthIn(max = 880.dp).fillMaxSize()
                                else Modifier.fillMaxSize()
                            ) {
                                NavHost(
                                    navController = navController,
                                    startDestination = WijhahRoutes.HOME
                                ) {
                                    composable(WijhahRoutes.HOME) {
                                        HomeScreen(
                                            prefs = prefs,
                                            recentItems = recentItems,
                                            totalCount = totalCount,
                                            fahmCount = fahmCount,
                                            bayanCount = bayanCount,
                                            onNavigateToFahm = { navigateToPrimary(WijhahRoutes.FAHM) },
                                            onNavigateToBayan = { navigateToPrimary(WijhahRoutes.BAYAN) },
                                            onNavigateToLibrary = { navigateToPrimary(WijhahRoutes.LIBRARY) },
                                            onNavigateToIslamic = { navigateToPrimary(WijhahRoutes.ISLAMIC) },
                                            onNavigateToSettings = { navController.navigate(WijhahRoutes.SETTINGS) },
                                            onToggleTheme = {
                                                val next = if (prefs.themeMode == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
                                                viewModel.setThemeMode(next)
                                            },
                                            onSaveInspiration = { title, content, source ->
                                                viewModel.saveManualItem(
                                                    title = title,
                                                    content = content,
                                                    category = ItemCategory.ISLAMIC,
                                                    tags = "إشراقة,إسلاميات",
                                                    sourceName = source
                                                )
                                            },
                                            onOpenLibraryItem = { item ->
                                                pendingLibraryOpen = item
                                                navigateToPrimary(WijhahRoutes.LIBRARY)
                                            },
                                            onToggleFavorite = viewModel::toggleFavorite,
                                            onCopied = viewModel::notifyCopied
                                        )
                                    }

                                    composable(WijhahRoutes.FAHM) {
                                        FahmScreen(
                                            form = fahmForm,
                                            aiState = fahmAiState,
                                            isLiveAiEnabled = viewModel.isLiveAiEnabled,
                                            onImportUri = viewModel::importDocument,
                                            onTitleChange = viewModel::updateFahmTitle,
                                            onTextChange = viewModel::updateFahmText,
                                            onClear = viewModel::clearFahm,
                                            onRunTool = viewModel::runFahmAnalysis,
                                            onSaveOutput = viewModel::saveFahmOutputToLibrary,
                                            onCopied = viewModel::notifyCopied
                                        )
                                    }

                                    composable(WijhahRoutes.BAYAN) {
                                        BayanScreen(
                                            form = bayanForm,
                                            aiState = bayanAiState,
                                            isLiveAiEnabled = viewModel.isLiveAiEnabled,
                                            onTopicChange = viewModel::updateBayanTopic,
                                            onNotesChange = viewModel::updateBayanNotes,
                                            onTypeSelect = viewModel::selectBayanType,
                                            onStyleSelect = viewModel::selectBayanStyle,
                                            onWordCountChange = viewModel::updateBayanWordCount,
                                            onGenerate = viewModel::runBayanGeneration,
                                            onSaveOutput = viewModel::saveBayanOutputToLibrary,
                                            onCopied = viewModel::notifyCopied
                                        )
                                    }

                                    composable(WijhahRoutes.LIBRARY) {
                                        LibraryScreen(
                                            items = allItems,
                                            onAddManualItem = { title, content, category, tags ->
                                                viewModel.saveManualItem(title, content, category, tags)
                                            },
                                            onUpdateItem = viewModel::updateLibraryItem,
                                            onToggleFavorite = viewModel::toggleFavorite,
                                            onDeleteItem = viewModel::deleteLibraryItem,
                                            onCopied = viewModel::notifyCopied,
                                            externalSelectedItem = pendingLibraryOpen,
                                            onClearExternalSelection = { pendingLibraryOpen = null }
                                        )
                                    }

                                    composable(WijhahRoutes.ISLAMIC) {
                                        IslamicToolsScreen(
                                            prefs = prefs,
                                            onIncrementTasbeeh = viewModel::incrementTasbeeh,
                                            onResetTasbeeh = viewModel::resetTasbeeh,
                                            onSelectTasbeehPhrase = viewModel::setTasbeehPhrase,
                                            onSelectTasbeehTarget = viewModel::setTasbeehTarget,
                                            onSelectCity = viewModel::setCityKey,
                                            onSaveIslamicGem = { title, content, source ->
                                                viewModel.saveManualItem(
                                                    title = title,
                                                    content = content,
                                                    category = ItemCategory.ISLAMIC,
                                                    tags = "أذكار,إسلاميات",
                                                    sourceName = source
                                                )
                                            },
                                            onCopied = viewModel::notifyCopied
                                        )
                                    }

                                    composable(WijhahRoutes.SETTINGS) {
                                        SettingsScreen(
                                            prefs = prefs,
                                            libraryItems = allItems,
                                            onBack = { navController.popBackStack() },
                                            onSetThemeMode = viewModel::setThemeMode,
                                            onSetLanguage = viewModel::setLanguage,
                                            onUpdateProfile = viewModel::updateProfile,
                                            onSelectCity = viewModel::setCityKey,
                                            onClearLibrary = viewModel::clearAllLibrary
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
