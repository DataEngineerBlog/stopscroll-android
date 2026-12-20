package com.stopscroll.app.data.model

/**
 * Supported short-form video platforms.
 * Each platform maps to explicit package names declared in <queries> — never QUERY_ALL_PACKAGES.
 */
enum class Platform(
    val id: String,
    val displayName: String,
    val feedLabel: String,
    val allowedLabel: String,
    val packageNames: Set<String>,
    val defaultEnabled: Boolean,
    val estimatedSecondsSavedPerBlock: Int
) {
    YOUTUBE_SHORTS(
        id = "youtube_shorts",
        displayName = "YouTube Shorts",
        feedLabel = "Shorts vertical feed",
        allowedLabel = "Regular YouTube videos, search, subscriptions & comments stay allowed",
        packageNames = setOf("com.google.android.youtube"),
        defaultEnabled = true,
        estimatedSecondsSavedPerBlock = 150
    ),
    INSTAGRAM_REELS(
        id = "instagram_reels",
        displayName = "Instagram Reels",
        feedLabel = "Reels tab & endless scroll",
        allowedLabel = "DMs, Stories, regular posts & profiles stay allowed",
        packageNames = setOf("com.instagram.android"),
        defaultEnabled = true,
        estimatedSecondsSavedPerBlock = 150
    ),
    TIKTOK(
        id = "tiktok",
        displayName = "TikTok",
        feedLabel = "For You & Following video feed",
        allowedLabel = "Messages & profile access when using One Reel or Quota mode",
        packageNames = setOf("com.zhiliaoapp.musically", "com.ss.android.ugc.trill"),
        defaultEnabled = true,
        estimatedSecondsSavedPerBlock = 180
    ),
    FACEBOOK_REELS(
        id = "facebook_reels",
        displayName = "Facebook Reels",
        feedLabel = "Reels player & Watch feed",
        allowedLabel = "Groups, Marketplace, Events & regular feed stay allowed",
        packageNames = setOf("com.facebook.katana", "com.facebook.lite"),
        defaultEnabled = true,
        estimatedSecondsSavedPerBlock = 120
    ),
    SNAPCHAT_SPOTLIGHT(
        id = "snapchat_spotlight",
        displayName = "Snapchat Spotlight",
        feedLabel = "Spotlight short video feed",
        allowedLabel = "Snaps, Chats & Camera stay allowed",
        packageNames = setOf("com.snapchat.android"),
        defaultEnabled = false,
        estimatedSecondsSavedPerBlock = 120
    ),
    REDDIT_WATCH(
        id = "reddit_watch",
        displayName = "Reddit Watch",
        feedLabel = "Short vertical video swipe feed",
        allowedLabel = "Text posts, comments & communities stay allowed",
        packageNames = setOf("com.reddit.frontpage"),
        defaultEnabled = false,
        estimatedSecondsSavedPerBlock = 90
    ),
    X_VIDEO(
        id = "x_video",
        displayName = "X / Twitter Video",
        feedLabel = "Immersive vertical video feed",
        allowedLabel = "Timeline posts, replies & DMs stay allowed",
        packageNames = setOf("com.twitter.android"),
        defaultEnabled = false,
        estimatedSecondsSavedPerBlock = 90
    ),
    BROWSER_SHORTS(
        id = "browser_shorts",
        displayName = "Browser Shorts & Reels",
        feedLabel = "youtube.com/shorts, instagram.com/reels & tiktok.com in browsers",
        allowedLabel = "Normal youtube.com/watch videos & regular browsing stay allowed",
        packageNames = setOf(
            "com.android.chrome",
            "org.mozilla.firefox",
            "com.brave.browser",
            "com.microsoft.emmx"
        ),
        defaultEnabled = true,
        estimatedSecondsSavedPerBlock = 120
    );

    companion object {
        fun fromId(id: String): Platform? = entries.find { it.id == id }

        fun fromPackage(packageName: String): Platform? =
            entries.find { packageName in it.packageNames }

        val allTargetPackages: Set<String>
            get() = entries.flatMap { it.packageNames }.toSet()
    }
}

/**
 * Intervention modes combining NoScroll, one sec, ScreenZen, and ScrollGuard mechanics.
 */
enum class BlockingMode(
    val id: String,
    val title: String,
    val shortLabel: String,
    val description: String
) {
    BLOCK_ALL(
        id = "block_all",
        title = "Block All",
        shortLabel = "Strict Exit",
        description = "Immediately exits the short-form video feed while keeping the rest of the app open."
    ),
    ONE_REEL(
        id = "one_reel",
        title = "One Reel Mode",
        shortLabel = "1 Video Only",
        description = "Lets you view 1 short video intentionally, then blocks the moment you swipe to the next."
    ),
    DAILY_QUOTA(
        id = "daily_quota",
        title = "Daily Quota",
        shortLabel = "Capped",
        description = "Allows a small daily allowance of short videos, then blocks for the rest of the day."
    ),
    MINDFUL_PAUSE(
        id = "mindful_pause",
        title = "Mindful Pause",
        shortLabel = "Breathing",
        description = "Shows a calm breathing exercise before deciding whether to return or briefly continue."
    );

    companion object {
        fun fromId(id: String): BlockingMode = entries.find { it.id == id } ?: BLOCK_ALL
    }
}

enum class FrictionType(val id: String, val title: String, val description: String) {
    HOLD_BUTTON(
        id = "hold",
        title = "Hold to Unlock (5s)",
        description = "Press and hold a commitment button for 5 seconds to pause or exit Strict Mode."
    ),
    TYPING_PHRASE(
        id = "phrase",
        title = "Grounding Phrase",
        description = "Type a short mindful sentence to break autopilot habits."
    ),
    PIN_CODE(
        id = "pin",
        title = "4-Digit PIN",
        description = "Require your personal 4-digit PIN (hashed locally) to weaken strict rules."
    );

    companion object {
        fun fromId(id: String): FrictionType = entries.find { it.id == id } ?: HOLD_BUTTON
    }
}

enum class ThemePreference(val id: String, val label: String) {
    SYSTEM("system", "System"),
    LIGHT("light", "Light"),
    DARK("dark", "Dark");

    companion object {
        fun fromId(id: String): ThemePreference = entries.find { it.id == id } ?: SYSTEM
    }
}

data class PlatformRule(
    val platform: Platform,
    val enabled: Boolean = platform.defaultEnabled,
    val mode: BlockingMode = BlockingMode.BLOCK_ALL,
    val dailyQuotaLimit: Int = 5,
    val allowDmSharedSingle: Boolean = platform == Platform.INSTAGRAM_REELS
)

/**
 * Recurring blocking schedule (daysOfWeek: 1 = Monday .. 7 = Sunday).
 */
data class BlockSchedule(
    val id: String,
    val name: String,
    val startHour: Int,
    val startMinute: Int,
    val endHour: Int,
    val endMinute: Int,
    val daysOfWeek: Set<Int>,
    val enabled: Boolean = true,
    val strictOverride: Boolean = true
) {
    fun formatTimeRange(): String = "%02d:%02d – %02d:%02d".format(startHour, startMinute, endHour, endMinute)

    fun formatDays(): String {
        val names = mapOf(1 to "Mon", 2 to "Tue", 3 to "Wed", 4 to "Thu", 5 to "Fri", 6 to "Sat", 7 to "Sun")
        return when {
            daysOfWeek.size == 7 -> "Every day"
            daysOfWeek == setOf(1, 2, 3, 4, 5) -> "Weekdays"
            daysOfWeek == setOf(6, 7) -> "Weekends"
            else -> daysOfWeek.sorted().mapNotNull { names[it] }.joinToString(", ")
        }
    }

    /** Pure-Kotlin serialization so unit tests run cleanly without Android org.json stubs. */
    fun encode(): String {
        val safeName = name.replace("|", " ").replace(";", " ")
        val days = daysOfWeek.sorted().joinToString(",")
        return "$id|$safeName|$startHour|$startMinute|$endHour|$endMinute|$days|$enabled|$strictOverride"
    }

    companion object {
        fun decode(raw: String): BlockSchedule? {
            val parts = raw.split("|")
            if (parts.size < 9) return null
            val days = parts[6].split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
            if (days.isEmpty()) return null
            return BlockSchedule(
                id = parts[0],
                name = parts[1],
                startHour = parts[2].toIntOrNull() ?: 9,
                startMinute = parts[3].toIntOrNull() ?: 0,
                endHour = parts[4].toIntOrNull() ?: 17,
                endMinute = parts[5].toIntOrNull() ?: 0,
                daysOfWeek = days,
                enabled = parts[7].toBooleanStrictOrNull() ?: true,
                strictOverride = parts[8].toBooleanStrictOrNull() ?: true
            )
        }

        val defaultSchedules: List<BlockSchedule> = listOf(
            BlockSchedule(
                id = "work",
                name = "Work & Study Hours",
                startHour = 9,
                startMinute = 0,
                endHour = 17,
                endMinute = 0,
                daysOfWeek = setOf(1, 2, 3, 4, 5),
                enabled = false,
                strictOverride = true
            ),
            BlockSchedule(
                id = "bedtime",
                name = "Bedtime Wind-Down",
                startHour = 22,
                startMinute = 0,
                endHour = 7,
                endMinute = 0,
                daysOfWeek = setOf(1, 2, 3, 4, 5, 6, 7),
                enabled = false,
                strictOverride = true
            ),
            BlockSchedule(
                id = "morning",
                name = "Morning Detox",
                startHour = 6,
                startMinute = 0,
                endHour = 9,
                endMinute = 0,
                daysOfWeek = setOf(1, 2, 3, 4, 5, 6, 7),
                enabled = false,
                strictOverride = false
            )
        )
    }
}

data class FocusSessionState(
    val isActive: Boolean = false,
    val label: String = "Deep Focus",
    val totalSeconds: Int = 25 * 60,
    val endsAtMillis: Long = 0L
)

data class AppPreferences(
    val onboardingCompleted: Boolean = false,
    val accessibilityDisclosureAccepted: Boolean = false,
    val usageStatsDisclosureAccepted: Boolean = false,
    val globalProtectionEnabled: Boolean = true,
    val pausedUntilMillis: Long = 0L,
    val strictModeUntilMillis: Long = 0L,
    val frictionType: FrictionType = FrictionType.HOLD_BUTTON,
    val pinHash: String = "",
    val breathingDurationSeconds: Int = 6,
    val dailyBreakPassesTotal: Int = 3,
    val dailyBreakPassesUsed: Int = 0,
    val breakPassesDayKey: String = "",
    val schedulesEnabledOnlyMode: Boolean = false,
    val showInterventionScreen: Boolean = false,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val focusSession: FocusSessionState = FocusSessionState(),
    val rules: Map<Platform, PlatformRule> = Platform.entries.associateWith { PlatformRule(it) },
    val schedules: List<BlockSchedule> = BlockSchedule.defaultSchedules
)
