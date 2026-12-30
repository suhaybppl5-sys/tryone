package com.example

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.HabitRepository
import com.example.data.PreferencesDataStore
import com.example.data.TryOneDatabase
import com.example.ui.TryOneRoute
import com.example.ui.TryOneViewModel
import com.example.ui.UiEvent
import com.example.ui.components.FloatingPillNavBar
import com.example.ui.components.MainTab
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.AppearanceScreen
import com.example.ui.screens.CalendarTabScreen
import com.example.ui.screens.CreateHabitScreen
import com.example.ui.screens.ExperimentDetailScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.GroupListScreen
import com.example.ui.screens.PinLockScreen
import com.example.ui.screens.PinSetupScreen
import com.example.ui.screens.ResultsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SetupScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.TryOneTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = TryOneDatabase.getInstance(applicationContext)
        val repository = HabitRepository(db.habitDao())
        val preferencesStore = PreferencesDataStore(applicationContext)

        setContent {
            val viewModel: TryOneViewModel = viewModel(
                factory = TryOneViewModel.Factory(repository, preferencesStore)
            )
            TryOneApp(viewModel = viewModel)
        }
    }
}

@Composable
fun TryOneApp(viewModel: TryOneViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentRoute by viewModel.currentRoute.collectAsStateWithLifecycle()
    val reviewedDay by viewModel.reviewedDay.collectAsStateWithLifecycle()
    val showCheckInSheet by viewModel.showCheckInSheet.collectAsStateWithLifecycle()
    val isLocked by viewModel.isLocked.collectAsStateWithLifecycle()

    val prefs = uiState.preferences
    val strings = remember(prefs.language) { stringsFor(prefs.language) }
    val snackbarHostState = remember { SnackbarHostState() }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> viewModel.onAppBackgrounded()
                Lifecycle.Event.ON_START -> viewModel.onAppResumed()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val view = LocalView.current
    val isDark = prefs.themeMode == AppThemeMode.DARK
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            val detailDarkHeader = currentRoute is TryOneRoute.ExperimentDetail
            controller.isAppearanceLightStatusBars = !isDark && !detailDarkHeader
            controller.isAppearanceLightNavigationBars = !isDark
        }
    }

    LaunchedEffect(strings) {
        viewModel.events.collect { event ->
            val msg = when (event) {
                UiEvent.ShowTomorrowChance -> strings.tomorrowChance
                UiEvent.ShowFutureDateBlocked -> strings.futureDateBlocked
                UiEvent.ShowAlreadyCompleted -> strings.checkedInFollowed
            }
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    TryOneTheme(
        themeMode = prefs.themeMode,
        accentColor = prefs.accentColor,
        fontFamily = prefs.fontFamily,
        fontScale = prefs.fontScale
    ) {
        if (isLocked && prefs.hasPinEnabled) {
            PinLockScreen(
                strings = strings,
                onAttemptUnlock = viewModel::tryUnlock
            )
            return@TryOneTheme
        }

        val activeTab = when (currentRoute) {
            TryOneRoute.Today -> MainTab.TODAY
            TryOneRoute.Explore -> MainTab.EXPLORE
            TryOneRoute.Calendar -> MainTab.CALENDAR
            TryOneRoute.Results -> MainTab.RESULTS
            else -> null
        }

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = if (activeTab != null) 88.dp else 16.dp)
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        shape = RoundedCornerShape(16.dp),
                        containerColor = MaterialTheme.colorScheme.onBackground,
                        contentColor = MaterialTheme.colorScheme.background
                    )
                }
            }
        ) { _ ->
            Box(modifier = Modifier.fillMaxSize()) {
                AnimatedContent(
                    targetState = currentRoute,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "route_transition",
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                ) { route ->
                    when (route) {
                        TryOneRoute.Today -> TodayScreen(
                            isLoading = uiState.isLoading,
                            progress = uiState.activeProgress,
                            trackerStyle = prefs.trackerStyle,
                            userName = prefs.userName,
                            strings = strings,
                            showCheckInSheet = showCheckInSheet,
                            reviewedDay = reviewedDay,
                            onOpenSettings = { viewModel.pushRoute(TryOneRoute.Settings) },
                            onAddHabitClick = { viewModel.pushRoute(TryOneRoute.CreateCustom) },
                            onOpenAppearance = { viewModel.pushRoute(TryOneRoute.Appearance) },
                            onChooseExperiment = { viewModel.selectMainTab(TryOneRoute.Explore) },
                            onStarterClick = { exp ->
                                viewModel.pushRoute(TryOneRoute.ExperimentDetail(exp.id))
                            },
                            onCheckInClick = viewModel::openCheckInSheet,
                            onSubmitCheckIn = viewModel::submitCheckIn,
                            onDismissCheckInSheet = viewModel::dismissCheckInSheet,
                            onDayTap = viewModel::onDayTapped,
                            onDismissReviewedDay = viewModel::dismissReviewedDay
                        )
                        TryOneRoute.Explore -> ExploreScreen(
                            strings = strings,
                            onGroupClick = { group ->
                                viewModel.pushRoute(TryOneRoute.GroupList(group.id))
                            },
                            onExperimentClick = { exp ->
                                viewModel.pushRoute(TryOneRoute.ExperimentDetail(exp.id))
                            },
                            onCreateCustomClick = { viewModel.pushRoute(TryOneRoute.CreateCustom) }
                        )
                        TryOneRoute.Calendar -> CalendarTabScreen(
                            progress = uiState.activeProgress,
                            strings = strings,
                            onCheckInClick = viewModel::openCheckInSheet,
                            onExploreClick = { viewModel.selectMainTab(TryOneRoute.Explore) }
                        )
                        TryOneRoute.Results -> ResultsScreen(
                            progress = uiState.activeProgress,
                            history = uiState.history,
                            strings = strings,
                            onContinue = viewModel::continueHabit,
                            onChangeHabit = { viewModel.selectMainTab(TryOneRoute.Explore) },
                            onStopHabitConfirmed = viewModel::stopActiveHabit
                        )
                        is TryOneRoute.GroupList -> GroupListScreen(
                            groupId = route.groupId,
                            strings = strings,
                            onBack = viewModel::navigateBack,
                            onExperimentClick = { exp ->
                                viewModel.pushRoute(TryOneRoute.ExperimentDetail(exp.id))
                            }
                        )
                        is TryOneRoute.ExperimentDetail -> ExperimentDetailScreen(
                            experimentId = route.experimentId,
                            strings = strings,
                            onBack = viewModel::navigateBack,
                            onTryItClick = { days ->
                                viewModel.pushRoute(TryOneRoute.ExperimentSetup(route.experimentId, days))
                            }
                        )
                        is TryOneRoute.ExperimentSetup -> SetupScreen(
                            experimentId = route.experimentId,
                            initialDays = route.initialDays,
                            strings = strings,
                            onBack = viewModel::navigateBack,
                            onStartExperiment = { days, baseline ->
                                val template = com.example.domain.ExperimentCatalog.experimentById(route.experimentId)
                                    ?: com.example.domain.ExperimentCatalog.experiments.first()
                                viewModel.startFromTemplate(template, days, baseline, prefs.language)
                            }
                        )
                        TryOneRoute.CreateCustom -> CreateHabitScreen(
                            strings = strings,
                            onBack = viewModel::navigateBack,
                            onStartHabit = viewModel::startCustomHabit
                        )
                        TryOneRoute.Settings -> SettingsScreen(
                            preferences = prefs,
                            strings = strings,
                            onBack = viewModel::navigateBack,
                            onOpenAppearance = { viewModel.pushRoute(TryOneRoute.Appearance) },
                            onOpenPinSetup = { viewModel.pushRoute(TryOneRoute.PinSetup) },
                            onSelectAutoLock = viewModel::setAutoLockTimeout,
                            onSelectLanguage = viewModel::setLanguage,
                            onSaveUserName = viewModel::setUserName
                        )
                        TryOneRoute.Appearance -> AppearanceScreen(
                            preferences = prefs,
                            strings = strings,
                            onBack = viewModel::navigateBack,
                            onSelectTrackerStyle = viewModel::setTrackerStyle,
                            onSelectThemeMode = viewModel::setThemeMode,
                            onSelectAccentColor = viewModel::setAccentColor,
                            onSelectFontFamily = viewModel::setFontFamily,
                            onFontScaleChange = viewModel::setFontScale,
                            onResetAppearance = viewModel::resetAppearance
                        )
                        TryOneRoute.PinSetup -> PinSetupScreen(
                            hasExistingPin = prefs.hasPinEnabled,
                            strings = strings,
                            onBack = viewModel::navigateBack,
                            onPinConfirmed = viewModel::saveNewPin,
                            onRemovePin = viewModel::removePin
                        )
                    }
                }

                // Floating 4-tab Pill Bottom Navigation Bar (Screenshots 1, 2, 3, 4, 8)
                if (activeTab != null) {
                    FloatingPillNavBar(
                        selectedTab = activeTab,
                        onSelectTab = { tab ->
                            val target = when (tab) {
                                MainTab.TODAY -> TryOneRoute.Today
                                MainTab.EXPLORE -> TryOneRoute.Explore
                                MainTab.CALENDAR -> TryOneRoute.Calendar
                                MainTab.RESULTS -> TryOneRoute.Results
                            }
                            viewModel.selectMainTab(target)
                        },
                        todayLabel = strings.navToday,
                        exploreLabel = strings.navExplore,
                        calendarLabel = strings.navCalendar,
                        resultsLabel = strings.navResults,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }
    }
}
