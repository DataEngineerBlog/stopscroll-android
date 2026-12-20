package com.stopscroll.app.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.stopscroll.app.data.model.AppPreferences
import com.stopscroll.app.data.model.BlockSchedule
import com.stopscroll.app.data.model.BlockingMode
import com.stopscroll.app.data.model.FocusSessionState
import com.stopscroll.app.data.model.FrictionType
import com.stopscroll.app.data.model.Platform
import com.stopscroll.app.data.model.PlatformRule
import com.stopscroll.app.data.model.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "stopscroll_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val ACCESSIBILITY_DISCLOSURE = booleanPreferencesKey("accessibility_disclosure_accepted")
        val USAGE_DISCLOSURE = booleanPreferencesKey("usage_disclosure_accepted")
        val GLOBAL_ENABLED = booleanPreferencesKey("global_protection_enabled")
        val PAUSED_UNTIL = longPreferencesKey("paused_until_millis")
        val STRICT_UNTIL = longPreferencesKey("strict_until_millis")
        val FRICTION_TYPE = stringPreferencesKey("friction_type")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val BREATHING_SECONDS = intPreferencesKey("breathing_seconds")
        val BREAK_PASSES_TOTAL = intPreferencesKey("break_passes_total")
        val BREAK_PASSES_USED = intPreferencesKey("break_passes_used")
        val BREAK_PASSES_DAY = stringPreferencesKey("break_passes_day")
        val SCHEDULES_ONLY_MODE = booleanPreferencesKey("schedules_only_mode")
        val SHOW_INTERVENTION_SCREEN = booleanPreferencesKey("show_intervention_screen")
        val THEME_PREF = stringPreferencesKey("theme_preference")
        val SCHEDULES_ENCODED = stringPreferencesKey("schedules_encoded")

        val FOCUS_ACTIVE = booleanPreferencesKey("focus_active")
        val FOCUS_LABEL = stringPreferencesKey("focus_label")
        val FOCUS_TOTAL_SEC = intPreferencesKey("focus_total_sec")
        val FOCUS_ENDS_AT = longPreferencesKey("focus_ends_at")

        fun ruleEnabled(id: String) = booleanPreferencesKey("rule_${id}_enabled")
        fun ruleMode(id: String) = stringPreferencesKey("rule_${id}_mode")
        fun ruleQuota(id: String) = intPreferencesKey("rule_${id}_quota")
        fun ruleDmShare(id: String) = booleanPreferencesKey("rule_${id}_dm_share")
    }

    val preferencesFlow: Flow<AppPreferences> = context.dataStore.data.map { prefs ->
        val today = LocalDate.now().toString()
        val storedBreakDay = prefs[Keys.BREAK_PASSES_DAY] ?: ""
        val breakUsed = if (storedBreakDay == today) prefs[Keys.BREAK_PASSES_USED] ?: 0 else 0

        val rules = Platform.entries.associateWith { platform ->
            PlatformRule(
                platform = platform,
                enabled = prefs[Keys.ruleEnabled(platform.id)] ?: platform.defaultEnabled,
                mode = BlockingMode.fromId(prefs[Keys.ruleMode(platform.id)] ?: BlockingMode.BLOCK_ALL.id),
                dailyQuotaLimit = prefs[Keys.ruleQuota(platform.id)] ?: 5,
                allowDmSharedSingle = prefs[Keys.ruleDmShare(platform.id)]
                    ?: (platform == Platform.INSTAGRAM_REELS)
            )
        }

        val rawSchedules = prefs[Keys.SCHEDULES_ENCODED]
        val schedules = if (rawSchedules.isNullOrBlank()) {
            BlockSchedule.defaultSchedules
        } else {
            rawSchedules.split(";").mapNotNull { BlockSchedule.decode(it) }.ifEmpty {
                BlockSchedule.defaultSchedules
            }
        }

        AppPreferences(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            accessibilityDisclosureAccepted = prefs[Keys.ACCESSIBILITY_DISCLOSURE] ?: false,
            usageStatsDisclosureAccepted = prefs[Keys.USAGE_DISCLOSURE] ?: false,
            globalProtectionEnabled = prefs[Keys.GLOBAL_ENABLED] ?: true,
            pausedUntilMillis = prefs[Keys.PAUSED_UNTIL] ?: 0L,
            strictModeUntilMillis = prefs[Keys.STRICT_UNTIL] ?: 0L,
            frictionType = FrictionType.fromId(prefs[Keys.FRICTION_TYPE] ?: FrictionType.HOLD_BUTTON.id),
            pinHash = prefs[Keys.PIN_HASH] ?: "",
            breathingDurationSeconds = prefs[Keys.BREATHING_SECONDS] ?: 6,
            dailyBreakPassesTotal = prefs[Keys.BREAK_PASSES_TOTAL] ?: 3,
            dailyBreakPassesUsed = breakUsed,
            breakPassesDayKey = today,
            schedulesEnabledOnlyMode = prefs[Keys.SCHEDULES_ONLY_MODE] ?: false,
            showInterventionScreen = prefs[Keys.SHOW_INTERVENTION_SCREEN] ?: false,
            themePreference = ThemePreference.fromId(prefs[Keys.THEME_PREF] ?: ThemePreference.SYSTEM.id),
            focusSession = FocusSessionState(
                isActive = prefs[Keys.FOCUS_ACTIVE] ?: false,
                label = prefs[Keys.FOCUS_LABEL] ?: "Deep Focus",
                totalSeconds = prefs[Keys.FOCUS_TOTAL_SEC] ?: 25 * 60,
                endsAtMillis = prefs[Keys.FOCUS_ENDS_AT] ?: 0L
            ),
            rules = rules,
            schedules = schedules
        )
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setAccessibilityDisclosureAccepted(accepted: Boolean) {
        context.dataStore.edit { it[Keys.ACCESSIBILITY_DISCLOSURE] = accepted }
    }

    suspend fun setUsageStatsDisclosureAccepted(accepted: Boolean) {
        context.dataStore.edit { it[Keys.USAGE_DISCLOSURE] = accepted }
    }

    suspend fun setGlobalProtectionEnabled(enabled: Boolean) {
        context.dataStore.edit {
            it[Keys.GLOBAL_ENABLED] = enabled
            if (enabled) it[Keys.PAUSED_UNTIL] = 0L
        }
    }

    suspend fun pauseProtectionFor(durationMillis: Long) {
        context.dataStore.edit {
            it[Keys.PAUSED_UNTIL] = System.currentTimeMillis() + durationMillis
        }
    }

    suspend fun consumeBreakPass(durationMillis: Long): Boolean {
        var granted = false
        val today = LocalDate.now().toString()
        context.dataStore.edit { prefs ->
            val total = prefs[Keys.BREAK_PASSES_TOTAL] ?: 3
            val storedDay = prefs[Keys.BREAK_PASSES_DAY] ?: ""
            val used = if (storedDay == today) prefs[Keys.BREAK_PASSES_USED] ?: 0 else 0
            if (used < total) {
                prefs[Keys.BREAK_PASSES_DAY] = today
                prefs[Keys.BREAK_PASSES_USED] = used + 1
                prefs[Keys.PAUSED_UNTIL] = System.currentTimeMillis() + durationMillis
                granted = true
            }
        }
        return granted
    }

    suspend fun setStrictModeUntil(untilMillis: Long) {
        context.dataStore.edit { it[Keys.STRICT_UNTIL] = untilMillis }
    }

    suspend fun setFrictionType(type: FrictionType) {
        context.dataStore.edit { it[Keys.FRICTION_TYPE] = type.id }
    }

    suspend fun setPinHash(hash: String) {
        context.dataStore.edit { it[Keys.PIN_HASH] = hash }
    }

    suspend fun setBreathingDuration(seconds: Int) {
        context.dataStore.edit { it[Keys.BREATHING_SECONDS] = seconds.coerceIn(4, 15) }
    }

    suspend fun setDailyBreakPassesTotal(total: Int) {
        context.dataStore.edit { it[Keys.BREAK_PASSES_TOTAL] = total.coerceIn(0, 10) }
    }

    suspend fun setSchedulesOnlyMode(onlySchedules: Boolean) {
        context.dataStore.edit { it[Keys.SCHEDULES_ONLY_MODE] = onlySchedules }
    }

    suspend fun setShowInterventionScreen(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_INTERVENTION_SCREEN] = show }
    }

    suspend fun setThemePreference(theme: ThemePreference) {
        context.dataStore.edit { it[Keys.THEME_PREF] = theme.id }
    }

    suspend fun updateRule(rule: PlatformRule) {
        context.dataStore.edit {
            it[Keys.ruleEnabled(rule.platform.id)] = rule.enabled
            it[Keys.ruleMode(rule.platform.id)] = rule.mode.id
            it[Keys.ruleQuota(rule.platform.id)] = rule.dailyQuotaLimit.coerceIn(1, 50)
            it[Keys.ruleDmShare(rule.platform.id)] = rule.allowDmSharedSingle
        }
    }

    suspend fun saveSchedules(schedules: List<BlockSchedule>) {
        val encoded = schedules.joinToString(";") { it.encode() }
        context.dataStore.edit { it[Keys.SCHEDULES_ENCODED] = encoded }
    }

    suspend fun startFocusSession(label: String, totalSeconds: Int) {
        val endsAt = System.currentTimeMillis() + totalSeconds * 1000L
        context.dataStore.edit {
            it[Keys.FOCUS_ACTIVE] = true
            it[Keys.FOCUS_LABEL] = label
            it[Keys.FOCUS_TOTAL_SEC] = totalSeconds
            it[Keys.FOCUS_ENDS_AT] = endsAt
            it[Keys.GLOBAL_ENABLED] = true
            it[Keys.PAUSED_UNTIL] = 0L
        }
    }

    suspend fun stopFocusSession() {
        context.dataStore.edit {
            it[Keys.FOCUS_ACTIVE] = false
            it[Keys.FOCUS_ENDS_AT] = 0L
        }
    }

    suspend fun resetAllPreferences() {
        context.dataStore.edit { it.clear() }
    }
}
