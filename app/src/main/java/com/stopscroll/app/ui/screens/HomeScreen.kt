package com.stopscroll.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.stopscroll.app.core.engine.ScheduleEvaluator
import com.stopscroll.app.data.model.AppPreferences
import com.stopscroll.app.data.model.Platform
import com.stopscroll.app.data.model.PlatformRule
import com.stopscroll.app.ui.components.MetricCard
import com.stopscroll.app.ui.components.PlatformIconBadge
import com.stopscroll.app.ui.components.SectionHeader
import com.stopscroll.app.ui.components.StatusPill
import com.stopscroll.app.ui.components.formatDurationSeconds
import com.stopscroll.app.ui.theme.SageEmerald
import com.stopscroll.app.ui.theme.WarmAmber
import java.time.ZonedDateTime

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    prefs: AppPreferences,
    accessibilityEnabled: Boolean,
    showEnabledSuccessBanner: Boolean,
    blockedToday: Int,
    savedSecondsToday: Int,
    streakDays: Int,
    focusMinutesToday: Int,
    nowMillis: Long,
    onRequestEnableAccessibility: () -> Unit,
    onOpenAccessibilityDirectly: () -> Unit,
    onShowAccessibilityGuide: () -> Unit,
    onShowRestrictedGuide: () -> Unit,
    onRefreshStatus: () -> Unit,
    onDismissEnabledBanner: () -> Unit,
    onToggleGlobal: (Boolean) -> Unit,
    onTogglePlatform: (PlatformRule) -> Unit,
    onStartQuickFocus: (Int) -> Unit,
    onTakeBreakPass: () -> Unit,
    onNavigateToRules: () -> Unit,
    onNavigateToFocus: () -> Unit
) {
    val isPaused = prefs.pausedUntilMillis > nowMillis
    val focusActive = prefs.focusSession.isActive && prefs.focusSession.endsAtMillis > nowMillis
    val activeSchedules = ScheduleEvaluator.activeSchedules(prefs.schedules, ZonedDateTime.now())
    val strictLocked = focusActive || prefs.strictModeUntilMillis > nowMillis ||
        activeSchedules.any { it.strictOverride }
    val protectionActive = accessibilityEnabled && prefs.globalProtectionEnabled && !isPaused

    val quickPlatforms = listOf(
        Platform.YOUTUBE_SHORTS,
        Platform.INSTAGRAM_REELS,
        Platform.TIKTOK,
        Platform.FACEBOOK_REELS,
        Platform.BROWSER_SHORTS
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "StopScroll",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Reclaim your focus — keep useful videos",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(
                    text = if (streakDays > 0) "🔥 ${streakDays}d streak" else "Day 1",
                    color = if (streakDays > 0) SageEmerald else MaterialTheme.colorScheme.secondary
                )
            }
        }

        // Persistent Guided Accessibility Setup Card — stays visible until Accessibility is enabled
        if (!accessibilityEnabled) {
            item {
                val disclosureDone = prefs.accessibilityDisclosureAccepted
                val currentStepLabel = if (disclosureDone) "Step 2 of 3" else "Step 1 of 3"
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Warning,
                                    contentDescription = null,
                                    tint = WarmAmber
                                )
                                Text(
                                    text = "Finish Setup: Enable Accessibility",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            StatusPill(text = currentStepLabel, color = WarmAmber)
                        }
                        Text(
                            text = "For your security, Android requires you to turn this toggle on manually — StopScroll cannot enable it for you. This guide stays here until it is active.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SetupStepRow(
                                    done = disclosureDone,
                                    text = "Accept the Accessibility Service disclosure"
                                )
                                SetupStepRow(
                                    done = false,
                                    text = "Open Settings → Downloaded apps → StopScroll Feed Blocker"
                                )
                                SetupStepRow(
                                    done = false,
                                    text = "Toggle \"Use StopScroll Feed Blocker\" ON & tap Allow"
                                )
                            }
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (disclosureDone) onOpenAccessibilityDirectly()
                                    else onRequestEnableAccessibility()
                                }
                            ) {
                                Text(if (disclosureDone) "Open Settings" else "Review & Enable")
                            }
                            OutlinedButton(onClick = onShowAccessibilityGuide) {
                                Text("Step-by-step guide")
                            }
                            TextButton(onClick = onRefreshStatus) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.size(4.dp))
                                Text("Check status")
                            }
                            TextButton(onClick = onShowRestrictedGuide) {
                                Text("Sideload help?")
                            }
                        }
                    }
                }
            }
        } else if (showEnabledSuccessBanner) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SageEmerald.copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = SageEmerald
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Accessibility Active — You're Protected!",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Shorts & Reels are blocked. Regular YouTube videos stay allowed.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = onDismissEnabledBanner) {
                            Text("OK")
                        }
                    }
                }
            }
        }

        // Hero Protection Shield Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = if (protectionActive) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f).padding(end = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (protectionActive) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outline
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when {
                                        isPaused -> Icons.Rounded.PauseCircle
                                        protectionActive -> Icons.Rounded.Shield
                                        else -> Icons.Rounded.PlayArrow
                                    },
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = when {
                                        !accessibilityEnabled -> "Service Off"
                                        focusActive -> "Deep Focus Active"
                                        isPaused -> "Break Pass Active"
                                        protectionActive -> "Shield Active"
                                        else -> "Protection Paused"
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = when {
                                        focusActive -> {
                                            val rem = ((prefs.focusSession.endsAtMillis - nowMillis) / 1000L).coerceAtLeast(0L)
                                            "${prefs.focusSession.label} · ${rem / 60}m ${rem % 60}s left"
                                        }
                                        isPaused -> {
                                            val rem = ((prefs.pausedUntilMillis - nowMillis) / 1000L).coerceAtLeast(0L)
                                            "Auto-resumes in ${rem / 60}m ${rem % 60}s"
                                        }
                                        activeSchedules.isNotEmpty() -> "Schedule: ${activeSchedules.first().name}"
                                        protectionActive -> "YouTube videos allowed · Shorts & Reels blocked"
                                        else -> "Tap switch to resume short-feed blocking"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Switch(
                            checked = prefs.globalProtectionEnabled && !isPaused,
                            onCheckedChange = { onToggleGlobal(it) },
                            enabled = accessibilityEnabled
                        )
                    }

                    // Active guarantee pills
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        StatusPill(
                            text = "✓ Normal YT Allowed",
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (strictLocked) {
                            StatusPill(text = "🔒 Strict Lock", color = WarmAmber)
                        } else if (activeSchedules.isNotEmpty()) {
                            StatusPill(text = "${activeSchedules.size} schedule on", color = MaterialTheme.colorScheme.secondary)
                        }
                    }

                    // Quick action buttons
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = { if (focusActive) onNavigateToFocus() else onStartQuickFocus(25) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text(if (focusActive) "View Focus" else "25m Focus")
                        }
                        val remainingPasses = (prefs.dailyBreakPassesTotal - prefs.dailyBreakPassesUsed).coerceAtLeast(0)
                        OutlinedButton(
                            onClick = onTakeBreakPass,
                            enabled = protectionActive && !strictLocked && remainingPasses > 0,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("5m Break ($remainingPasses left)")
                        }
                    }
                }
            }
        }

        // KPI Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricCard(
                    label = "Blocked Today",
                    value = blockedToday.toString(),
                    caption = "Scroll impulses stopped",
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    label = "Time Reclaimed",
                    value = formatDurationSeconds(savedSecondsToday),
                    caption = "Estimated today",
                    modifier = Modifier.weight(1f),
                    accentColor = SageEmerald
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricCard(
                    label = "Focus Minutes",
                    value = "${focusMinutesToday}m",
                    caption = "Completed today",
                    modifier = Modifier.weight(1f),
                    accentColor = MaterialTheme.colorScheme.secondary
                )
                MetricCard(
                    label = "Active Rules",
                    value = prefs.rules.values.count { it.enabled }.toString(),
                    caption = "Of ${Platform.entries.size} platforms",
                    modifier = Modifier.weight(1f),
                    accentColor = MaterialTheme.colorScheme.tertiary
                )
            }
        }

        // YouTube Video Guarantee Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = SageEmerald,
                        modifier = Modifier.size(28.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "YouTube Videos Stay Unlocked",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "StopScroll separates watch_player from Shorts containers — educational videos, playlists & search never get blocked.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Quick Platform Toggles
        item {
            SectionHeader(
                title = "Quick Guards",
                subtitle = "Tap Rules for One Reel, Quota, DM-share & Schedules",
                trailing = {
                    TextButton(onClick = onNavigateToRules) {
                        Text("All Rules")
                    }
                }
            )
        }

        items(quickPlatforms) { platform ->
            val rule = prefs.rules[platform] ?: PlatformRule(platform)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PlatformIconBadge(platform)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = platform.displayName,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (rule.enabled) "${rule.mode.shortLabel} · ${platform.feedLabel}"
                            else "Paused",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = rule.enabled,
                        onCheckedChange = { enabled -> onTogglePlatform(rule.copy(enabled = enabled)) }
                    )
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun SetupStepRow(done: Boolean, text: String) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (done) SageEmerald else WarmAmber,
            modifier = Modifier
                .padding(top = 1.dp)
                .size(16.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = if (done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (done) FontWeight.Normal else FontWeight.Medium
        )
    }
}
