package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.HabitEntryEntity
import com.example.data.HabitRepository
import com.example.data.PinHasher
import com.example.data.PreferencesDataStore
import com.example.domain.AppPreferences
import com.example.domain.AutoLockTimeout
import com.example.domain.DayCell
import com.example.domain.DayTrackerStyle
import com.example.domain.ExperimentCatalog
import com.example.domain.ExperimentTemplate
import com.example.domain.HabitProgress
import com.example.domain.HistoricalHabitSummary
import com.example.ui.i18n.AppLanguage
import com.example.ui.theme.AppAccentColor
import com.example.ui.theme.AppFontFamily
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface TryOneRoute {
    data object Today : TryOneRoute
    data object Explore : TryOneRoute
    data object Calendar : TryOneRoute
    data object Results : TryOneRoute
    data class GroupList(val groupId: String) : TryOneRoute
    data class ExperimentDetail(val experimentId: String) : TryOneRoute
    data class ExperimentSetup(val experimentId: String, val initialDays: Int) : TryOneRoute
    data object CreateCustom : TryOneRoute
    data object Settings : TryOneRoute
    data object Appearance : TryOneRoute
    data object PinSetup : TryOneRoute
}

sealed interface UiEvent {
    data object ShowTomorrowChance : UiEvent
    data object ShowFutureDateBlocked : UiEvent
    data object ShowAlreadyCompleted : UiEvent
}

data class TryOneUiState(
    val isLoading: Boolean = true,
    val activeProgress: HabitProgress? = null,
    val history: List<HistoricalHabitSummary> = emptyList(),
    val preferences: AppPreferences = AppPreferences()
)

class TryOneViewModel(
    private val repository: HabitRepository,
    private val preferencesStore: PreferencesDataStore
) : ViewModel() {

    val uiState: StateFlow<TryOneUiState> = combine(
        repository.activeHabitProgress,
        repository.historySummaries,
        preferencesStore.preferences
    ) { active, history, prefs ->
        TryOneUiState(
            isLoading = false,
            activeProgress = active,
            history = history,
            preferences = prefs
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TryOneUiState(isLoading = true)
    )

    private val backStack = mutableListOf<TryOneRoute>(TryOneRoute.Today)
    private val _currentRoute = MutableStateFlow<TryOneRoute>(TryOneRoute.Today)
    val currentRoute: StateFlow<TryOneRoute> = _currentRoute.asStateFlow()

    private val _reviewedDay = MutableStateFlow<DayCell?>(null)
    val reviewedDay: StateFlow<DayCell?> = _reviewedDay.asStateFlow()

    private val _showCheckInSheet = MutableStateFlow(false)
    val showCheckInSheet: StateFlow<Boolean> = _showCheckInSheet.asStateFlow()

    private val _isLocked = MutableStateFlow(false)
    val isLocked: StateFlow<Boolean> = _isLocked.asStateFlow()
    private var lastBackgroundedAtMillis: Long = 0L
    private var pinCheckedOnLaunch = false

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            val prefs = preferencesStore.preferences.first()
            if (prefs.hasPinEnabled && !pinCheckedOnLaunch) {
                _isLocked.value = true
            }
            pinCheckedOnLaunch = true
        }
    }

    fun onAppBackgrounded() {
        lastBackgroundedAtMillis = System.currentTimeMillis()
    }

    fun onAppResumed() {
        val prefs = uiState.value.preferences
        if (!prefs.hasPinEnabled) {
            _isLocked.value = false
            return
        }
        val timeout = prefs.autoLockTimeout
        if (timeout == AutoLockTimeout.OFF || lastBackgroundedAtMillis == 0L) return
        val elapsed = System.currentTimeMillis() - lastBackgroundedAtMillis
        if (elapsed >= timeout.millis) {
            _isLocked.value = true
        }
    }

    fun tryUnlock(pin: String): Boolean {
        val prefs = uiState.value.preferences
        val salt = prefs.pinSalt ?: return true
        val hash = prefs.pinHash ?: return true
        val ok = PinHasher.verify(pin, salt, hash)
        if (ok) {
            _isLocked.value = false
            lastBackgroundedAtMillis = 0L
        }
        return ok
    }

    fun saveNewPin(pin: String) {
        viewModelScope.launch {
            preferencesStore.setPin(pin)
            _isLocked.value = false
            navigateBack()
        }
    }

    fun removePin() {
        viewModelScope.launch {
            preferencesStore.clearPin()
            _isLocked.value = false
            navigateBack()
        }
    }

    fun setAutoLockTimeout(timeout: AutoLockTimeout) {
        viewModelScope.launch { preferencesStore.setAutoLockTimeout(timeout) }
    }

    fun selectMainTab(route: TryOneRoute) {
        backStack.clear()
        backStack.add(route)
        _currentRoute.value = route
    }

    fun pushRoute(route: TryOneRoute) {
        if (backStack.lastOrNull() != route) {
            backStack.add(route)
            _currentRoute.value = route
        }
    }

    fun navigateBack() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
            _currentRoute.value = backStack.last()
        } else if (_currentRoute.value != TryOneRoute.Today) {
            backStack.clear()
            backStack.add(TryOneRoute.Today)
            _currentRoute.value = TryOneRoute.Today
        }
    }

    fun openCheckInSheet() {
        val progress = uiState.value.activeProgress ?: return
        if (progress.isCycleFinished) {
            selectMainTab(TryOneRoute.Results)
        } else {
            _showCheckInSheet.value = true
        }
    }

    fun dismissCheckInSheet() {
        _showCheckInSheet.value = false
    }

    fun onDayTapped(day: DayCell) {
        if (day.isFuture) {
            _events.tryEmit(UiEvent.ShowFutureDateBlocked)
        } else {
            _reviewedDay.value = day
        }
    }

    fun dismissReviewedDay() {
        _reviewedDay.value = null
    }

    fun startFromTemplate(
        template: ExperimentTemplate,
        durationDays: Int,
        baselineRating: Int,
        language: AppLanguage
    ) {
        val group = ExperimentCatalog.groupById(template.groupId)
        val colorHex = (group.color.value shr 32).toLong()
        viewModelScope.launch {
            repository.startNewHabit(
                title = template.title(language),
                durationDays = durationDays,
                groupId = group.id,
                experimentId = template.id,
                iconKey = template.iconKey,
                accentHex = colorHex,
                baselineRating = baselineRating,
                ratingLabel = group.title(language)
            )
            selectMainTab(TryOneRoute.Today)
        }
    }

    fun startCustomHabit(
        title: String,
        durationDays: Int,
        iconKey: String = "spark",
        accentHex: Long = 0xFFD6156CL
    ) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            repository.startNewHabit(
                title = clean,
                durationDays = durationDays,
                groupId = "custom",
                experimentId = null,
                iconKey = iconKey,
                accentHex = accentHex,
                baselineRating = 3,
                ratingLabel = "Progress"
            )
            selectMainTab(TryOneRoute.Today)
        }
    }

    fun submitCheckIn(followed: Boolean, rating: Int?) {
        val habit = uiState.value.activeProgress?.habit ?: return
        val status = if (followed) HabitEntryEntity.STATUS_COMPLETED else HabitEntryEntity.STATUS_MISSED
        viewModelScope.launch {
            val changed = repository.markToday(habit, status, rating)
            _showCheckInSheet.value = false
            if (!followed && changed) {
                _events.tryEmit(UiEvent.ShowTomorrowChance)
            } else if (followed && !changed) {
                _events.tryEmit(UiEvent.ShowAlreadyCompleted)
            }
        }
    }

    fun continueHabit() {
        val progress = uiState.value.activeProgress ?: run {
            selectMainTab(TryOneRoute.Today)
            return
        }
        if (progress.isCycleFinished) {
            viewModelScope.launch {
                repository.restartSameHabit(progress.habit)
                selectMainTab(TryOneRoute.Today)
            }
        } else {
            selectMainTab(TryOneRoute.Today)
        }
    }

    fun stopActiveHabit() {
        viewModelScope.launch {
            repository.stopActiveHabit()
            selectMainTab(TryOneRoute.Today)
        }
    }

    fun setTrackerStyle(style: DayTrackerStyle) {
        viewModelScope.launch { preferencesStore.setTrackerStyle(style) }
    }

    fun setFontFamily(fontFamily: AppFontFamily) {
        viewModelScope.launch { preferencesStore.setFontFamily(fontFamily) }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch { preferencesStore.setFontScale(scale) }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { preferencesStore.setThemeMode(mode) }
    }

    fun setAccentColor(accent: AppAccentColor) {
        viewModelScope.launch { preferencesStore.setAccentColor(accent) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { preferencesStore.setLanguage(language) }
    }

    fun setUserName(name: String) {
        viewModelScope.launch { preferencesStore.setUserName(name) }
    }

    fun resetAppearance() {
        viewModelScope.launch { preferencesStore.resetAppearance() }
    }

    class Factory(
        private val repository: HabitRepository,
        private val preferencesStore: PreferencesDataStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TryOneViewModel(repository, preferencesStore) as T
        }
    }
}
