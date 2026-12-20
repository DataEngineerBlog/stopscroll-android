package com.stopscroll.app.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.stopscroll.app.InterventionActivity
import com.stopscroll.app.StopScrollApp
import com.stopscroll.app.core.detection.DetectionStatus
import com.stopscroll.app.core.detection.FeedDetector
import com.stopscroll.app.core.engine.RuleDecision
import com.stopscroll.app.core.engine.RuleEngine
import com.stopscroll.app.core.engine.SessionContext
import com.stopscroll.app.data.db.BlockEventEntity
import com.stopscroll.app.data.model.AppPreferences
import com.stopscroll.app.data.model.Platform
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime
import java.util.concurrent.ConcurrentHashMap

/**
 * Core accessibility service for deterministic, user-enabled short-form feed blocking.
 *
 * Play Store Compliance guarantees:
 * - isAccessibilityTool="false" in accessibility_service_config.xml
 * - Only inspects view IDs, selected tab labels, and browser URL bars in memory
 * - Never reads personal messages, passwords, or keystrokes
 * - Never transmits any data off-device (app declares NO INTERNET permission)
 */
class StopScrollAccessibilityService : AccessibilityService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var latestPrefs: AppPreferences = AppPreferences()

    @Volatile
    private var lastScanTimeMillis = 0L

    @Volatile
    private var lastActionTimeMillis = 0L

    @Volatile
    private var activeShortSessionPlatform: Platform? = null

    @Volatile
    private var scrolledPastFirstReel = false

    @Volatile
    private var lastInstagramDmTimeMillis = 0L

    private val allowedCountCache = ConcurrentHashMap<String, Int>()
    private var cachedDayKey: String = ""

    override fun onServiceConnected() {
        super.onServiceConnected()
        isServiceConnected = true
        val app = application as StopScrollApp
        serviceScope.launch {
            app.preferencesRepository.preferencesFlow.collectLatest { prefs ->
                latestPrefs = prefs
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        // Do nothing until user has explicitly accepted the in-app Prominent Disclosure
        val prefs = latestPrefs
        if (!prefs.accessibilityDisclosureAccepted) return

        val packageName = event.packageName?.toString() ?: return
        val platform = Platform.fromPackage(packageName) ?: return

        val now = System.currentTimeMillis()
        val eventType = event.eventType

        // Track scroll gestures while inside an active One-Reel or DM-shared reel session
        if (eventType == AccessibilityEvent.TYPE_VIEW_SCROLLED) {
            if (activeShortSessionPlatform == platform && !scrolledPastFirstReel) {
                scrolledPastFirstReel = true
            }
            // Also re-evaluate shortly after scrolling in case the user scrolled into Reels
        } else {
            // Throttle non-scroll events to avoid CPU/battery spikes
            if (now - lastScanTimeMillis < SCAN_THROTTLE_MS) return
        }
        lastScanTimeMillis = now

        val root = rootInActiveWindow ?: return
        val snapshot = try {
            AccessibilityNodeAdapter.snapshot(root)
        } finally {
            @Suppress("DEPRECATION")
            root.recycle()
        } ?: return

        val detection = FeedDetector.detect(platform, snapshot)

        when (detection.status) {
            DetectionStatus.DIRECT_MESSAGES_ACTIVE -> {
                if (platform == Platform.INSTAGRAM_REELS) {
                    lastInstagramDmTimeMillis = now
                }
                resetShortSession(platform)
                return
            }

            DetectionStatus.ALLOWED_LONG_FORM -> {
                // Explicitly preserve normal YouTube video playback & watch URLs
                resetShortSession(platform)
                return
            }

            DetectionStatus.NEUTRAL -> {
                if (activeShortSessionPlatform == platform && now - lastActionTimeMillis > SESSION_RESET_MS) {
                    resetShortSession(platform)
                }
                return
            }

            DetectionStatus.SHORT_FEED_DETECTED -> {
                if (activeShortSessionPlatform != platform) {
                    activeShortSessionPlatform = platform
                    scrolledPastFirstReel = false
                }
            }
        }

        // Prevent rapid back-press loops that could accidentally close the host app
        if (now - lastActionTimeMillis < ACTION_COOLDOWN_MS) return

        val todayKey = LocalDate.now().toString()
        if (cachedDayKey != todayKey) {
            cachedDayKey = todayKey
            allowedCountCache.clear()
        }

        val tempContinueUntil = tempContinueMap[platform.id] ?: 0L
        val tempContinueActive = tempContinueUntil > now
        val cameFromDmRecently = platform == Platform.INSTAGRAM_REELS &&
            (now - lastInstagramDmTimeMillis) in 1L..DM_SHARE_WINDOW_MS

        val ctx = SessionContext(
            nowMillis = now,
            nowDateTime = ZonedDateTime.now(),
            scrolledPastFirstReel = scrolledPastFirstReel,
            cameFromDmRecently = cameFromDmRecently,
            todayAllowedCountForPlatform = allowedCountCache[platform.id] ?: 0,
            tempContinueActive = tempContinueActive
        )

        when (val decision = RuleEngine.decide(prefs, platform, ctx)) {
            RuleDecision.Allow, is RuleDecision.AllowOneReel -> {
                // Allowed — either globally off, long-form, temp pass, or first reel in One-Reel mode
            }

            is RuleDecision.ExitImmediately -> {
                lastActionTimeMillis = now
                performGlobalAction(GLOBAL_ACTION_BACK)
                resetShortSession(platform)
                recordEvent(platform, packageName, decision.actionTag, platform.estimatedSecondsSavedPerBlock)
            }

            is RuleDecision.LaunchMindfulPause -> {
                lastActionTimeMillis = now
                launchIntervention(platform, packageName, decision.reason, decision.actionTag)
                recordEvent(platform, packageName, decision.actionTag, platform.estimatedSecondsSavedPerBlock)
            }
        }
    }

    private fun resetShortSession(platform: Platform) {
        if (activeShortSessionPlatform == platform) {
            activeShortSessionPlatform = null
            scrolledPastFirstReel = false
        }
    }

    private fun launchIntervention(
        platform: Platform,
        packageName: String,
        reason: String,
        actionTag: String
    ) {
        val intent = Intent(this, InterventionActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_NO_HISTORY
            )
            putExtra(InterventionActivity.EXTRA_PLATFORM_ID, platform.id)
            putExtra(InterventionActivity.EXTRA_PLATFORM_NAME, platform.displayName)
            putExtra(InterventionActivity.EXTRA_PACKAGE_NAME, packageName)
            putExtra(InterventionActivity.EXTRA_REASON, reason)
            putExtra(InterventionActivity.EXTRA_ACTION_TAG, actionTag)
            putExtra(InterventionActivity.EXTRA_BREATH_SECONDS, latestPrefs.breathingDurationSeconds)
        }
        startActivity(intent)
    }

    private fun recordEvent(
        platform: Platform,
        packageName: String,
        actionTag: String,
        savedSeconds: Int
    ) {
        val app = application as StopScrollApp
        serviceScope.launch {
            app.database.blockEventDao().insert(
                BlockEventEntity(
                    timestampMillis = System.currentTimeMillis(),
                    dayKey = LocalDate.now().toString(),
                    hourOfDay = LocalTime.now().hour,
                    platformId = platform.id,
                    packageName = packageName,
                    actionTaken = actionTag,
                    savedSeconds = savedSeconds
                )
            )
        }
    }

    override fun onInterrupt() {
        // No-op; service remains stateless
    }

    override fun onUnbind(intent: Intent?): Boolean {
        isServiceConnected = false
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        isServiceConnected = false
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val SCAN_THROTTLE_MS = 350L
        private const val ACTION_COOLDOWN_MS = 1200L
        private const val DM_SHARE_WINDOW_MS = 12_000L
        private const val SESSION_RESET_MS = 3_000L

        @Volatile
        var isServiceConnected: Boolean = false
            private set

        private val tempContinueMap = ConcurrentHashMap<String, Long>()

        fun grantTemporaryContinue(platformId: String, durationMillis: Long) {
            tempContinueMap[platformId] = System.currentTimeMillis() + durationMillis
        }
    }
}
