package com.stopscroll.app.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.stopscroll.app.StopScrollApp
import com.stopscroll.app.core.engine.ScheduleEvaluator
import com.stopscroll.app.core.security.PinHasher
import com.stopscroll.app.core.usage.AppUsageSummary
import com.stopscroll.app.core.usage.UsageStatsHelper
import com.stopscroll.app.data.db.BlockEventEntity
import com.stopscroll.app.data.db.DayCountRow
import com.stopscroll.app.data.db.FocusSessionEntity
import com.stopscroll.app.data.db.HourCountRow
import com.stopscroll.app.data.db.PlatformCountRow
import com.stopscroll.app.data.model.AppPreferences
import com.stopscroll.app.data.model.BlockSchedule
import com.stopscroll.app.data.model.FrictionType
import com.stopscroll.app.data.model.PlatformRule
import com.stopscroll.app.data.model.ThemePreference
import com.stopscroll.app.service.ServicePermissions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZonedDateTime

data class DailyChartPoint(
    val dayKey: String,
    val label: String,
    val count: Int,
    val savedSeconds: Int
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as StopScrollApp
    private val prefsRepo = app.preferencesRepository
    private val blockDao = app.database.blockEventDao()
    private val focusDao = app.database.focusSessionDao()

    private val todayKey = LocalDate.now().toString()
    private val sevenDaysAgoKey = LocalDate.now().minusDays(6).toString()

    val preferences: StateFlow<AppPreferences> = prefsRepo.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppPreferences()
    )

    val blockedToday: StateFlow<Int> = blockDao.observeBlockedCountForDay(todayKey).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val savedSecondsToday: StateFlow<Int> = blockDao.observeSavedSecondsForDay(todayKey).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val totalBlocked: StateFlow<Int> = blockDao.observeTotalBlocked().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val totalSavedSeconds: StateFlow<Int> = blockDao.observeTotalSavedSeconds().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val focusMinutesToday: StateFlow<Int> = focusDao.observeFocusMinutesForDay(todayKey).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val totalFocusCompleted: StateFlow<Int> = focusDao.observeTotalCompleted().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val weeklySeries: StateFlow<List<DailyChartPoint>> = blockDao.observeDailyStatsSince(sevenDaysAgoKey)
        .map { rows -> buildSevenDaySeries(rows) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = buildSevenDaySeries(emptyList())
        )

    val platformBreakdown: StateFlow<List<PlatformCountRow>> =
        blockDao.observePlatformBreakdownSince(sevenDaysAgoKey).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val hourlyDistribution: StateFlow<List<HourCountRow>> =
        blockDao.observeHourlyDistributionSince(sevenDaysAgoKey).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val recentEvents: StateFlow<List<BlockEventEntity>> = blockDao.observeRecent(30).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val recentFocusSessions: StateFlow<List<FocusSessionEntity>> = focusDao.observeRecent(10).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val currentStreakDays: StateFlow<Int> = blockDao.observeActiveDays()
        .map { computeStreak(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    private val _accessibilityEnabled = MutableStateFlow(false)
    val accessibilityEnabled: StateFlow<Boolean> = _accessibilityEnabled.asStateFlow()

    private val _usageStatsEnabled = MutableStateFlow(false)
    val usageStatsEnabled: StateFlow<Boolean> = _usageStatsEnabled.asStateFlow()

    private val _usageSummaries = MutableStateFlow<List<AppUsageSummary>>(emptyList())
    val usageSummaries: StateFlow<List<AppUsageSummary>> = _usageSummaries.asStateFlow()

    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    val nowMillis: StateFlow<Long> = _nowMillis.asStateFlow()

    init {
        refreshPermissions()
        // Lightweight 1-second tick for active Focus countdown & pause timers
        viewModelScope.launch {
            while (true) {
                val now = System.currentTimeMillis()
                _nowMillis.value = now
                val session = preferences.value.focusSession
                if (session.isActive && session.endsAtMillis in 1..now) {
                    completeActiveFocusSession(session.label, session.totalSeconds / 60, session.endsAtMillis)
                }
                delay(1000L)
            }
        }
    }

    fun refreshPermissions() {
        val acc = ServicePermissions.isAccessibilityEnabled(app)
        val usage = ServicePermissions.isUsageStatsEnabled(app)
        _accessibilityEnabled.value = acc
        _usageStatsEnabled.value = usage
        if (usage) {
            viewModelScope.launch(Dispatchers.IO) {
                _usageSummaries.value = UsageStatsHelper.getTodayUsage(app)
            }
        }
    }

    fun isStrictLocked(): Boolean {
        val now = System.currentTimeMillis()
        val prefs = preferences.value
        val focusActive = prefs.focusSession.isActive && prefs.focusSession.endsAtMillis > now
        return focusActive ||
            prefs.strictModeUntilMillis > now ||
            ScheduleEvaluator.hasActiveStrictSchedule(prefs.schedules, ZonedDateTime.now())
    }

    fun completeOnboarding() = viewModelScope.launch {
        prefsRepo.setOnboardingCompleted(true)
    }

    fun acceptAccessibilityDisclosure() = viewModelScope.launch {
        prefsRepo.setAccessibilityDisclosureAccepted(true)
    }

    fun acceptUsageStatsDisclosure() = viewModelScope.launch {
        prefsRepo.setUsageStatsDisclosureAccepted(true)
    }

    fun setGlobalProtection(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setGlobalProtectionEnabled(enabled)
    }

    fun consumeBreakPass(minutes: Int = 5, onResult: (Boolean) -> Unit = {}) = viewModelScope.launch {
        val ok = prefsRepo.consumeBreakPass(minutes * 60_000L)
        onResult(ok)
    }

    fun updateRule(rule: PlatformRule) = viewModelScope.launch {
        prefsRepo.updateRule(rule)
    }

    fun saveSchedule(schedule: BlockSchedule) = viewModelScope.launch {
        val current = preferences.value.schedules.toMutableList()
        val index = current.indexOfFirst { it.id == schedule.id }
        if (index >= 0) current[index] = schedule else current.add(schedule)
        prefsRepo.saveSchedules(current)
    }

    fun deleteSchedule(id: String) = viewModelScope.launch {
        val updated = preferences.value.schedules.filterNot { it.id == id }
        prefsRepo.saveSchedules(updated)
    }

    fun setSchedulesOnlyMode(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setSchedulesOnlyMode(enabled)
    }

    fun setShowInterventionScreen(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setShowInterventionScreen(enabled)
    }

    fun setBreathingDuration(seconds: Int) = viewModelScope.launch {
        prefsRepo.setBreathingDuration(seconds)
    }

    fun setDailyBreakPassesTotal(total: Int) = viewModelScope.launch {
        prefsRepo.setDailyBreakPassesTotal(total)
    }

    fun setFrictionType(type: FrictionType) = viewModelScope.launch {
        prefsRepo.setFrictionType(type)
    }

    fun savePin(pin: String) = viewModelScope.launch {
        prefsRepo.setPinHash(PinHasher.hash(pin))
        prefsRepo.setFrictionType(FrictionType.PIN_CODE)
    }

    fun enableStrictModeFor(minutes: Int) = viewModelScope.launch {
        prefsRepo.setStrictModeUntil(System.currentTimeMillis() + minutes * 60_000L)
    }

    fun unlockStrictMode() = viewModelScope.launch {
        prefsRepo.setStrictModeUntil(0L)
    }

    fun setThemePreference(pref: ThemePreference) = viewModelScope.launch {
        prefsRepo.setThemePreference(pref)
    }

    fun startFocusSession(label: String, minutes: Int) = viewModelScope.launch {
        prefsRepo.startFocusSession(label = label, totalSeconds = minutes * 60)
    }

    fun stopFocusSessionEarly() = viewModelScope.launch {
        val session = preferences.value.focusSession
        prefsRepo.stopFocusSession()
        if (session.isActive) {
            focusDao.insert(
                FocusSessionEntity(
                    startedAtMillis = session.endsAtMillis - session.totalSeconds * 1000L,
                    endedAtMillis = System.currentTimeMillis(),
                    dayKey = LocalDate.now().toString(),
                    durationMinutes = maxOf(1, session.totalSeconds / 60),
                    label = session.label,
                    completed = false
                )
            )
        }
    }

    private fun completeActiveFocusSession(label: String, durationMinutes: Int, endsAtMillis: Long) =
        viewModelScope.launch {
            prefsRepo.stopFocusSession()
            focusDao.insert(
                FocusSessionEntity(
                    startedAtMillis = endsAtMillis - durationMinutes * 60_000L,
                    endedAtMillis = System.currentTimeMillis(),
                    dayKey = LocalDate.now().toString(),
                    durationMinutes = maxOf(1, durationMinutes),
                    label = label,
                    completed = true
                )
            )
        }

    fun clearLocalData() = viewModelScope.launch(Dispatchers.IO) {
        blockDao.clearAll()
        focusDao.clearAll()
    }

    private fun buildSevenDaySeries(rows: List<DayCountRow>): List<DailyChartPoint> {
        val map = rows.associateBy { it.dayKey }
        val today = LocalDate.now()
        return (6 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong())
            val key = date.toString()
            val row = map[key]
            DailyChartPoint(
                dayKey = key,
                label = date.dayOfWeek.name.take(3).lowercase().replaceFirstChar { it.uppercase() },
                count = row?.count ?: 0,
                savedSeconds = row?.savedSeconds ?: 0
            )
        }
    }

    private fun computeStreak(activeDaysDesc: List<String>): Int {
        if (activeDaysDesc.isEmpty()) return 0
        val set = activeDaysDesc.toSet()
        var cursor = LocalDate.now()
        if (cursor.toString() !in set) {
            // Allow streak to continue if yesterday was active and today hasn't had a block yet
            cursor = cursor.minusDays(1)
            if (cursor.toString() !in set) return 0
        }
        var streak = 0
        while (cursor.toString() in set) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return streak
    }
}
