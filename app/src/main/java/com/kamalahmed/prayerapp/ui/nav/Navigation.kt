package com.kamalahmed.prayerapp.ui.nav

import com.kamalahmed.prayerapp.core.i18n.L
import com.kamalahmed.prayerapp.R

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.kamalahmed.prayerapp.ui.adaptive.AdaptiveSpec
import com.kamalahmed.prayerapp.ui.adaptive.LocalAdaptive
import com.kamalahmed.prayerapp.ui.adaptive.MaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.kamalahmed.prayerapp.history.HistoryNav
import com.kamalahmed.prayerapp.history.HistoryRequest
import com.kamalahmed.prayerapp.ui.streaks.StreaksScreen
import com.kamalahmed.prayerapp.ui.streaks.TodayTracker
import androidx.hilt.navigation.compose.hiltViewModel
import com.kamalahmed.prayerapp.ui.settings.NotificationSettingsScreen
import com.kamalahmed.prayerapp.ui.settings.SettingsDest
import com.kamalahmed.prayerapp.ui.settings.HistoryTipsSettings
import com.kamalahmed.prayerapp.ui.settings.SettingsScreen
import com.kamalahmed.prayerapp.ui.settings.SoundSettingsScreen
import com.kamalahmed.prayerapp.ui.settings.SystemScreen
import com.kamalahmed.prayerapp.ui.prayers.PrayersScreen
import com.kamalahmed.prayerapp.ui.qibla.QiblaScreen
import com.kamalahmed.prayerapp.ui.times.HolidaysScreen
import com.kamalahmed.prayerapp.ui.times.MonthlyCalendarScreen
import com.kamalahmed.prayerapp.ui.times.TimesScreen
import com.kamalahmed.prayerapp.ui.theme.Card

enum class TopDest(val route: String, private val labelRes: Int, val icon: ImageVector) {
    PRAYERS("prayers", R.string.nav_prayers, Icons.Filled.History),
    TIMES("times", R.string.nav_times, Icons.AutoMirrored.Filled.List),
    STREAKS("streaks", R.string.streaks_title, Icons.Outlined.BarChart),
    QIBLA("qibla", R.string.qibla_title, Icons.Filled.Navigation),
    SETTINGS("settings", R.string.nav_settings, Icons.Filled.Settings);
    val label: String get() = L.s(labelRes)
}

val availableSettings = SettingsDest.entries.toSet()

object Routes {
    const val CALENDAR = "calendar"
    const val HOLIDAYS = "holidays"
    /** Retired Your day / Your week page; kept so old links redirect to Streaks › History. */
    const val SUMMARIES = "summaries"
}

@Composable
fun PrayerAppRoot() {
    val rootVm: com.kamalahmed.prayerapp.ui.settings.SettingsViewModel = hiltViewModel()
    val rootSettings by rootVm.settings.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { rootVm.autoRefreshIfEnabled() }
    val st = rootSettings ?: return
    if (!st.onboardingDone) {
        com.kamalahmed.prayerapp.ui.onboarding.OnboardingScreen(rootVm)
        return
    }
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val current = backStack?.destination?.route
    val detailOpen by ImmersiveNav.detail.collectAsStateWithLifecycle()
    val logTarget by ImmersiveNav.log.collectAsStateWithLifecycle()
    val immersive = (detailOpen && current == TopDest.STREAKS.route) || logTarget != null
    val back: () -> Unit = { nav.popBackStack() }
    val goTop: (TopDest) -> Unit = { d ->
        nav.navigate(d.route) {
            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    // Window size drives the chrome; recomputed on fold/unfold, rotation and resizing.
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val spec = AdaptiveSpec(maxWidth.value, maxHeight.value)
        CompositionLocalProvider(LocalAdaptive provides spec) {
            val snackbar = androidx.compose.runtime.remember { androidx.compose.material3.SnackbarHostState() }
            val appError by com.kamalahmed.prayerapp.core.safety.AppErrors.latest.collectAsStateWithLifecycle()
            LaunchedEffect(appError) {
                appError?.let { snackbar.showSnackbar(it, withDismissAction = true); com.kamalahmed.prayerapp.core.safety.AppErrors.latest.value = null }
            }
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { androidx.compose.material3.SnackbarHost(snackbar) },
                bottomBar = {
                    if (!spec.useRail && !immersive) NavigationBar(containerColor = Card) {
                        TopDest.entries.forEach { d ->
                            NavigationBarItem(
                                selected = current == d.route, onClick = { goTop(d) },
                                icon = { Icon(d.icon, contentDescription = null) }, label = { Text(d.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                ),
                            )
                        }
                    }
                },
            ) { padding ->
                Row(Modifier.fillMaxSize().padding(padding)) {
                    if (spec.useRail && !immersive) {
                        NavigationRail(containerColor = Card, modifier = Modifier.fillMaxHeight()) {
                            Spacer(Modifier.weight(1f))
                            TopDest.entries.forEach { d ->
                                NavigationRailItem(
                                    selected = current == d.route, onClick = { goTop(d) },
                                    icon = { Icon(d.icon, contentDescription = null) }, label = { Text(d.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    ),
                                )
                            }
                            Spacer(Modifier.weight(1f))
                        }
                    }
                    Box(Modifier.weight(1f).fillMaxHeight()) {
                        Box(Modifier.fillMaxSize().then(if (logTarget != null) Modifier.clearAndSetSemantics { } else Modifier)) {
                            AppNavHost(nav, back, spec)
                        }
                        logTarget?.let { target ->
                            LogHost(target, onBack = { ImmersiveNav.closeLog() }, onHistory = { range ->
                                ImmersiveNav.closeLog()
                                HistoryNav.open(HistoryRequest(range, java.time.LocalDate.now()))
                                nav.navigate(TopDest.STREAKS.route) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppNavHost(nav: androidx.navigation.NavHostController, back: () -> Unit, spec: AdaptiveSpec) {
    val openUpdates by com.kamalahmed.prayerapp.update.UpdateNav.openRequested.collectAsStateWithLifecycle()
    LaunchedEffect(openUpdates) {
        if (openUpdates) { com.kamalahmed.prayerapp.update.UpdateNav.openRequested.value = false; ImmersiveNav.closeLog(); nav.navigate(SettingsDest.APP.route) }
    }
    val openHistory: (HistoryRequest) -> Unit = { request ->
        HistoryNav.open(request)
        if (nav.currentDestination?.route != TopDest.STREAKS.route) {
            nav.navigate(TopDest.STREAKS.route) {
                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }
    val summaryRequest by com.kamalahmed.prayerapp.summary.SummaryNav.openRequested.collectAsStateWithLifecycle()
    LaunchedEffect(summaryRequest) {
        summaryRequest?.let { request ->
            com.kamalahmed.prayerapp.summary.SummaryNav.openRequested.value=null
            ImmersiveNav.closeLog()
            openHistory(HistoryNav.fromSummary(request))
        }
    }
    NavHost(nav, startDestination = TopDest.PRAYERS.route) {
        composable(TopDest.PRAYERS.route) {
            Column(Modifier.fillMaxSize()) {
                com.kamalahmed.prayerapp.update.TodayUpdateBanner()
                Box(Modifier.weight(1f)) { PrayersScreen(trackerContent = {
                    Column {
                        TodayTracker()
                        com.kamalahmed.prayerapp.ui.history.HistoryLink { openHistory(HistoryNav.today()) }
                        PrayersLogLinks()
                    }
                }) }
            }
        }
        composable(TopDest.STREAKS.route) { StreaksScreen(onOpenSettings={ nav.navigate(it.route) }) }
        // Logging moved to Prayers; old logging links open the full-screen logging page over Prayers.
        listOf("qada" to LogTarget.QADA, "nafl" to LogTarget.NAFL, "log/qada" to LogTarget.QADA,
            "log/nafl" to LogTarget.NAFL, "streaks/qada" to LogTarget.QADA, "streaks/nafl" to LogTarget.NAFL).forEach { (route, target) ->
            composable(route) { entry ->
                LaunchedEffect(entry) {
                    if (!nav.popBackStack(TopDest.PRAYERS.route, inclusive = false)) {
                        nav.navigate(TopDest.PRAYERS.route) { popUpTo(route) { inclusive = true }; launchSingleTop = true }
                    }
                    ImmersiveNav.openLog(target, fromHistory = false)
                }
            }
        }
        composable(Routes.SUMMARIES+"?kind={kind}&date={date}",arguments=listOf(
            androidx.navigation.navArgument("kind") { type=androidx.navigation.NavType.StringType;defaultValue="DAY" },
            androidx.navigation.navArgument("date") { type=androidx.navigation.NavType.StringType;defaultValue="" },
        )) { entry ->
            LaunchedEffect(entry) {
                val request = HistoryNav.fromLegacyRoute(entry.arguments?.getString("kind"), entry.arguments?.getString("date"))
                nav.popBackStack()
                openHistory(request)
            }
        }
        composable(TopDest.TIMES.route) {
            TimesScreen(onCalendar = { nav.navigate(Routes.CALENDAR) }, onHolidays = { nav.navigate(Routes.HOLIDAYS) })
        }
        composable(TopDest.QIBLA.route) { QiblaScreen(onOpenLocation = { nav.navigate(SettingsDest.LOCATION.route) }) }
        composable(TopDest.SETTINGS.route) {
            if (spec.listDetail) SettingsListDetail()
            else MaxWidth { SettingsList(open = { nav.navigate(it.route) }, openApp = { nav.navigate(SettingsDest.APP.route) }) }
        }
        SettingsDest.entries.forEach { d ->
            composable(d.route) { SettingsDetail(d, onBack = back, open = { nav.navigate(it.route) }) }
        }
        composable(Routes.CALENDAR) { MonthlyCalendarScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.HOLIDAYS) { HolidaysScreen(onBack = { nav.popBackStack() }) }
    }
}

@Composable
private fun SettingsList(open: (SettingsDest) -> Unit, openApp: () -> Unit, selected: SettingsDest? = null) {
    val uvm: com.kamalahmed.prayerapp.update.UpdateViewModel = hiltViewModel()
    SettingsScreen(hiltViewModel(), open = open, available = availableSettings, selected = selected,
        banner = { com.kamalahmed.prayerapp.update.UpdateBanner(uvm) { openApp() } })
}

/** Wide screens: settings list on the left, the chosen page on the right (selection survives fold/rotation). */
@Composable
private fun SettingsListDetail() {
    var selected by rememberSaveable { mutableStateOf(SettingsDest.NOTIFICATIONS) }
    Row(Modifier.fillMaxSize()) {
        Box(Modifier.width(AdaptiveSpec.SETTINGS_LIST_WIDTH.dp).fillMaxHeight()) {
            SettingsList(open = { selected = it }, openApp = { selected = SettingsDest.APP }, selected = selected)
        }
        VerticalDivider()
        Box(Modifier.weight(1f).fillMaxHeight()) {
            androidx.compose.runtime.key(selected) {
                // In the detail pane only "Adhan sound" (opened from Notifications) has a back arrow.
                val nested = selected == SettingsDest.SOUND
                CompositionLocalProvider(com.kamalahmed.prayerapp.ui.common.LocalShowBack provides nested) {
                    SettingsDetail(selected, onBack = { selected = SettingsDest.NOTIFICATIONS }, open = { selected = it })
                }
            }
        }
    }
}

@Composable
private fun SettingsDetail(d: SettingsDest, onBack: () -> Unit, open: (SettingsDest) -> Unit) {
    MaxWidth {
        when (d) {
            SettingsDest.NOTIFICATIONS -> NotificationSettingsScreen(hiltViewModel(), onBack = onBack, onSound = { open(SettingsDest.SOUND) })
            SettingsDest.SOUND -> SoundSettingsScreen(hiltViewModel(), onBack = onBack)
            SettingsDest.SYSTEM -> SystemScreen(hiltViewModel(), onBack = onBack)
            SettingsDest.CALCULATION -> com.kamalahmed.prayerapp.ui.settings.CalculationScreen(hiltViewModel(), onBack = onBack)
            SettingsDest.LOCATION -> com.kamalahmed.prayerapp.ui.settings.LocationScreen(hiltViewModel(), onBack = onBack)
            SettingsDest.TIME -> com.kamalahmed.prayerapp.ui.settings.TimeSettingsScreen(hiltViewModel(), onBack = onBack)
            SettingsDest.IQAMA -> com.kamalahmed.prayerapp.ui.settings.IqamaScreen(hiltViewModel(), onBack = onBack)
            SettingsDest.APP -> {
                val vm: com.kamalahmed.prayerapp.ui.settings.SettingsViewModel = hiltViewModel()
                com.kamalahmed.prayerapp.ui.settings.AppScreen(vm, onBack = onBack, onOnboarding = { vm.update { it.copy(onboardingDone = false) } }, updateVm = hiltViewModel())
            }
            SettingsDest.BACKUP -> com.kamalahmed.prayerapp.backup.BackupScreen(hiltViewModel(), onBack = onBack)
            SettingsDest.WIDGETS -> com.kamalahmed.prayerapp.ui.widgets.WidgetStudioScreen(onBack = onBack)
            SettingsDest.QURAN -> com.kamalahmed.prayerapp.hafezi.QuranSettingsScreen(onBack = onBack)
            SettingsDest.HISTORY -> HistoryTipsSettings(onBack)
        }
    }
}
