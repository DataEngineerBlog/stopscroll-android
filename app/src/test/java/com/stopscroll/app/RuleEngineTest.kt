package com.stopscroll.app

import com.stopscroll.app.core.engine.RuleDecision
import com.stopscroll.app.core.engine.RuleEngine
import com.stopscroll.app.core.engine.SessionContext
import com.stopscroll.app.data.model.AppPreferences
import com.stopscroll.app.data.model.BlockingMode
import com.stopscroll.app.data.model.FocusSessionState
import com.stopscroll.app.data.model.Platform
import com.stopscroll.app.data.model.PlatformRule
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class RuleEngineTest {

    private val baseTime = ZonedDateTime.of(2026, 12, 20, 14, 0, 0, 0, ZoneId.of("UTC"))
    private val baseMillis = baseTime.toInstant().toEpochMilli()

    private fun ctx(
        scrolledPastFirstReel: Boolean = false,
        cameFromDmRecently: Boolean = false,
        todayAllowedCountForPlatform: Int = 0,
        tempContinueActive: Boolean = false
    ) = SessionContext(
        nowMillis = baseMillis,
        nowDateTime = baseTime,
        scrolledPastFirstReel = scrolledPastFirstReel,
        cameFromDmRecently = cameFromDmRecently,
        todayAllowedCountForPlatform = todayAllowedCountForPlatform,
        tempContinueActive = tempContinueActive
    )

    @Test
    fun blockAllMode_exitsImmediately() {
        val prefs = AppPreferences()
        val decision = RuleEngine.decide(prefs, Platform.YOUTUBE_SHORTS, ctx())
        assertTrue(decision is RuleDecision.ExitImmediately)
    }

    @Test
    fun oneReelMode_allowsFirst_blocksOnScroll() {
        val prefs = AppPreferences(
            rules = Platform.entries.associateWith {
                PlatformRule(it, enabled = true, mode = BlockingMode.ONE_REEL)
            }
        )
        assertTrue(RuleEngine.decide(prefs, Platform.YOUTUBE_SHORTS, ctx(scrolledPastFirstReel = false)) is RuleDecision.AllowOneReel)
        assertTrue(RuleEngine.decide(prefs, Platform.YOUTUBE_SHORTS, ctx(scrolledPastFirstReel = true)) is RuleDecision.ExitImmediately)
    }

    @Test
    fun dmSharedSingleReel_allowsOneThenBlocksOnSwipe() {
        val prefs = AppPreferences(
            rules = Platform.entries.associateWith {
                PlatformRule(it, enabled = true, mode = BlockingMode.BLOCK_ALL, allowDmSharedSingle = true)
            }
        )
        assertTrue(RuleEngine.decide(prefs, Platform.INSTAGRAM_REELS, ctx(cameFromDmRecently = true, scrolledPastFirstReel = false)) is RuleDecision.AllowOneReel)
        assertTrue(RuleEngine.decide(prefs, Platform.INSTAGRAM_REELS, ctx(cameFromDmRecently = true, scrolledPastFirstReel = true)) is RuleDecision.ExitImmediately)
    }

    @Test
    fun dailyQuota_allowsMindfulCheckUnderLimit_blocksAtLimit() {
        val prefs = AppPreferences(
            rules = Platform.entries.associateWith {
                PlatformRule(it, enabled = true, mode = BlockingMode.DAILY_QUOTA, dailyQuotaLimit = 3)
            }
        )
        assertTrue(RuleEngine.decide(prefs, Platform.INSTAGRAM_REELS, ctx(todayAllowedCountForPlatform = 2)) is RuleDecision.LaunchMindfulPause)
        assertTrue(RuleEngine.decide(prefs, Platform.INSTAGRAM_REELS, ctx(todayAllowedCountForPlatform = 3)) is RuleDecision.ExitImmediately)
    }

    @Test
    fun activeFocusSession_overridesPauseAndMindfulMode() {
        val prefs = AppPreferences(
            globalProtectionEnabled = false,
            pausedUntilMillis = baseMillis + 60_000L,
            focusSession = FocusSessionState(
                isActive = true,
                label = "Deep Focus",
                totalSeconds = 1500,
                endsAtMillis = baseMillis + 600_000L
            ),
            rules = Platform.entries.associateWith {
                PlatformRule(it, enabled = true, mode = BlockingMode.MINDFUL_PAUSE)
            }
        )
        assertTrue(RuleEngine.decide(prefs, Platform.YOUTUBE_SHORTS, ctx(tempContinueActive = true)) is RuleDecision.ExitImmediately)
    }

    @Test
    fun breakPass_allowsWhenNotStrictOrFocused() {
        val prefs = AppPreferences(pausedUntilMillis = baseMillis + 180_000L)
        assertTrue(RuleEngine.decide(prefs, Platform.YOUTUBE_SHORTS, ctx()) is RuleDecision.Allow)
    }

    @Test
    fun strictMode_blocksEvenDuringBreakPass() {
        val prefs = AppPreferences(
            pausedUntilMillis = baseMillis + 180_000L,
            strictModeUntilMillis = baseMillis + 600_000L
        )
        assertTrue(RuleEngine.decide(prefs, Platform.YOUTUBE_SHORTS, ctx()) is RuleDecision.ExitImmediately)
    }
}
