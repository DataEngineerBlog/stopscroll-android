package com.stopscroll.app.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.stopscroll.app.core.usage.AppUsageSummary
import com.stopscroll.app.data.db.BlockEventEntity
import com.stopscroll.app.data.db.HourCountRow
import com.stopscroll.app.data.db.PlatformCountRow
import com.stopscroll.app.data.model.Platform
import com.stopscroll.app.ui.components.MetricCard
import com.stopscroll.app.ui.components.PlatformIconBadge
import com.stopscroll.app.ui.components.SectionHeader
import com.stopscroll.app.ui.components.formatDurationSeconds
import com.stopscroll.app.ui.components.platformAccent
import com.stopscroll.app.ui.state.DailyChartPoint
import com.stopscroll.app.ui.theme.SageEmerald
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun InsightsScreen(
    totalBlocked: Int,
    totalSavedSeconds: Int,
    totalFocusCompleted: Int,
    streakDays: Int,
    weeklySeries: List<DailyChartPoint>,
    platformBreakdown: List<PlatformCountRow>,
    hourlyDistribution: List<HourCountRow>,
    recentEvents: List<BlockEventEntity>,
    usageStatsEnabled: Boolean,
    usageSummaries: List<AppUsageSummary>,
    onRequestEnableUsageStats: () -> Unit
) {
    val maxDayCount = (weeklySeries.maxOfOrNull { it.count } ?: 1).coerceAtLeast(1)
    val maxPlatformCount = (platformBreakdown.maxOfOrNull { it.count } ?: 1).coerceAtLeast(1)
    val peakHour = hourlyDistribution.maxByOrNull { it.count }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Insights",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "100% on-device analytics from your local Room database",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Lifetime KPIs
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricCard(
                    label = "Total Blocked",
                    value = totalBlocked.toString(),
                    caption = "All-time impulses",
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    label = "Time Reclaimed",
                    value = formatDurationSeconds(totalSavedSeconds),
                    caption = "All-time estimate",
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
                    label = "Current Streak",
                    value = "${streakDays}d",
                    caption = "Active protection",
                    modifier = Modifier.weight(1f),
                    accentColor = MaterialTheme.colorScheme.tertiary
                )
                MetricCard(
                    label = "Focus Sessions",
                    value = totalFocusCompleted.toString(),
                    caption = "Completed",
                    modifier = Modifier.weight(1f),
                    accentColor = MaterialTheme.colorScheme.secondary
                )
            }
        }

        // 7-Day Bar Chart
        item {
            SectionHeader(title = "Last 7 Days", subtitle = "Blocked Shorts & Reels attempts per day")
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val primary = MaterialTheme.colorScheme.primary
                    val track = MaterialTheme.colorScheme.surfaceVariant
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                    ) {
                        val barCount = weeklySeries.size.coerceAtLeast(1)
                        val spacing = 12.dp.toPx()
                        val barWidth = (size.width - spacing * (barCount - 1)) / barCount
                        weeklySeries.forEachIndexed { idx, point ->
                            val left = idx * (barWidth + spacing)
                            // Track bar
                            drawRoundRect(
                                color = track,
                                topLeft = Offset(left, 0f),
                                size = Size(barWidth, size.height),
                                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                            )
                            // Data bar
                            val fraction = (point.count.toFloat() / maxDayCount).coerceIn(0f, 1f)
                            if (fraction > 0f) {
                                val h = (size.height * fraction).coerceAtLeast(8.dp.toPx())
                                drawRoundRect(
                                    color = primary,
                                    topLeft = Offset(left, size.height - h),
                                    size = Size(barWidth, h),
                                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        weeklySeries.forEach { point ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = point.count.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = point.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Peak Trigger Hour Callout
        if (peakHour != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Peak Scroll Impulse Window",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Most impulses happen around %02d:00 (%d blocked in the last 7 days). Consider enabling a strict Schedule during that hour.".format(
                                peakHour.hourOfDay,
                                peakHour.count
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Platform Breakdown
        item {
            SectionHeader(title = "By Platform (7 Days)")
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (platformBreakdown.isEmpty()) {
                        Text(
                            text = "No blocked events recorded yet. Once protection stops a Short or Reel, your breakdown appears here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        platformBreakdown.forEach { row ->
                            val platform = Platform.fromId(row.platformId) ?: return@forEach
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = platform.displayName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "${row.count} · ${formatDurationSeconds(row.savedSeconds)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { row.count.toFloat() / maxPlatformCount },
                                    color = platformAccent(platform),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                            }
                        }
                    }
                }
            }
        }

        // Optional Usage Stats Comparison Card
        item {
            SectionHeader(
                title = "App Time Comparison",
                subtitle = "Optional on-device UsageStatsManager summary"
            )
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!usageStatsEnabled) {
                        Text(
                            text = "Compare total YouTube / Instagram time against blocked Shorts & Reels. Optional and strictly local.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(onClick = onRequestEnableUsageStats) {
                            Text("Enable Usage Insights")
                        }
                    } else if (usageSummaries.isEmpty()) {
                        Text(
                            text = "No foreground usage recorded for supported apps today yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        usageSummaries.forEach { summary ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    PlatformIconBadge(summary.platform, size = 34.dp)
                                    Text(
                                        text = summary.platform.displayName,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                Text(
                                    text = "${summary.totalMinutesToday}m today",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recent Events Log
        item {
            SectionHeader(title = "Recent Interventions")
        }

        if (recentEvents.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(18.dp)
                ) {
                    Text(
                        text = "Your recent blocked Shorts & Reels will appear here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            val formatter = DateTimeFormatter.ofPattern("HH:mm · MMM d")
            items(recentEvents, key = { it.id }) { ev ->
                val platform = Platform.fromId(ev.platformId)
                val ts = Instant.ofEpochMilli(ev.timestampMillis)
                    .atZone(ZoneId.systemDefault())
                    .format(formatter)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = platform?.displayName ?: ev.platformId,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${ev.actionTaken.replace('_', ' ')} · $ts",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "+${formatDurationSeconds(ev.savedSeconds)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = SageEmerald
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}
