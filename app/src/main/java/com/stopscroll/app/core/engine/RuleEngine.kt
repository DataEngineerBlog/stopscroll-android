package com.stopscroll.app.core.engine

import com.stopscroll.app.data.model.AppPreferences
import com.stopscroll.app.data.model.BlockingMode
import com.stopscroll.app.data.model.Platform
import java.time.ZonedDateTime

sealed class RuleDecision {
    data object Allow : RuleDecision()
    data class ExitImmediately(val reason: String, val actionTag: String) : RuleDecision()
    data class LaunchMindfulPause(val reason: String, val actionTag: String) : RuleDecision()
    data class AllowOneReel(val reason: String) : RuleDecision()
}

data class SessionContext(
    val nowMillis: Long,
    val nowDateTime: ZonedDateTime,
    val scrolledPastFirstReel: Boolean,
    val cameFromDmRecently: Boolean,
    val todayAllowedCountForPlatform: Int,
    val tempContinueActive: Boolean
)

/**
 * Pure policy decision engine combining global state, focus mode, strict schedules,
 * One Reel mode, DM-share allowance, daily quotas, and Mindful Pause interventions.
 */
object RuleEngine {

    fun decide(
        prefs: AppPreferences,
        platform: Platform,
        ctx: SessionContext
    ): RuleDecision {
        // 1. Respect global master toggle (unless an active Focus Session overrides)
        val focusActive = prefs.focusSession.isActive && prefs.focusSession.endsAtMillis > ctx.nowMillis
        if (!prefs.globalProtectionEnabled && !focusActive) {
            return RuleDecision.Allow
        }

        // 2. Respect temporary Break Pass / pause window (unless Focus Session or Strict Mode is active)
        val strictActive = prefs.strictModeUntilMillis > ctx.nowMillis ||
            ScheduleEvaluator.hasActiveStrictSchedule(prefs.schedules, ctx.nowDateTime)
        if (!focusActive && !strictActive && prefs.pausedUntilMillis > ctx.nowMillis) {
            return RuleDecision.Allow
        }

        // 3. Respect "Block Only During Schedules" mode when no schedule or focus session is active
        val activeSchedules = ScheduleEvaluator.activeSchedules(prefs.schedules, ctx.nowDateTime)
        if (prefs.schedulesEnabledOnlyMode && !focusActive && activeSchedules.isEmpty()) {
            return RuleDecision.Allow
        }

        // 4. Platform-level toggle
        val rule = prefs.rules[platform] ?: return RuleDecision.Allow
        if (!rule.enabled) {
            return RuleDecision.Allow
        }

        // 5. Temporary Mindful Pause continue grant (e.g. "Continue for 2 min")
        if (ctx.tempContinueActive && !focusActive) {
            return RuleDecision.Allow
        }

        // 6. Active Focus Session enforces immediate strict blocking
        if (focusActive) {
            return RuleDecision.ExitImmediately(
                reason = "Blocked during ${prefs.focusSession.label} session",
                actionTag = "BACK_EXIT"
            )
        }

        // 7. Friend-shared DM single-reel exception (ShortBlocker feature)
        if (platform == Platform.INSTAGRAM_REELS && rule.allowDmSharedSingle && ctx.cameFromDmRecently) {
            return if (!ctx.scrolledPastFirstReel) {
                RuleDecision.AllowOneReel("Friend-shared reel allowed (1 video only)")
            } else {
                RuleDecision.ExitImmediately(
                    reason = "Single shared reel finished — swipe blocked",
                    actionTag = "ONE_REEL_BLOCK"
                )
            }
        }

        // 8. Evaluate platform blocking mode
        return when (rule.mode) {
            BlockingMode.BLOCK_ALL -> {
                if (prefs.showInterventionScreen) {
                    RuleDecision.LaunchMindfulPause(
                        reason = "${platform.displayName} blocked",
                        actionTag = "BACK_EXIT"
                    )
                } else {
                    RuleDecision.ExitImmediately(
                        reason = "${platform.displayName} blocked",
                        actionTag = "BACK_EXIT"
                    )
                }
            }

            BlockingMode.ONE_REEL -> {
                if (!ctx.scrolledPastFirstReel) {
                    RuleDecision.AllowOneReel("One Reel mode: 1 video allowed")
                } else {
                    RuleDecision.ExitImmediately(
                        reason = "One Reel limit reached",
                        actionTag = "ONE_REEL_BLOCK"
                    )
                }
            }

            BlockingMode.DAILY_QUOTA -> {
                if (ctx.todayAllowedCountForPlatform < rule.dailyQuotaLimit) {
                    RuleDecision.LaunchMindfulPause(
                        reason = "Quota: ${ctx.todayAllowedCountForPlatform}/${rule.dailyQuotaLimit} used today",
                        actionTag = "QUOTA_CHECK"
                    )
                } else {
                    RuleDecision.ExitImmediately(
                        reason = "Daily quota (${rule.dailyQuotaLimit}) reached for ${platform.displayName}",
                        actionTag = "QUOTA_BLOCK"
                    )
                }
            }

            BlockingMode.MINDFUL_PAUSE -> {
                RuleDecision.LaunchMindfulPause(
                    reason = "Take a calm breath before scrolling ${platform.displayName}",
                    actionTag = "MINDFUL_PAUSE"
                )
            }
        }
    }
}
