package com.stopscroll.app.core.usage

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Process
import com.stopscroll.app.data.model.Platform
import java.time.LocalDate
import java.time.ZoneId

data class AppUsageSummary(
    val platform: Platform,
    val totalMinutesToday: Int
)

/**
 * Optional, disclosure-gated wrapper around UsageStatsManager.
 * Compares total app time (e.g., regular YouTube / Instagram) alongside blocked Shorts/Reels.
 */
object UsageStatsHelper {

    fun hasUsageStatsPermission(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun getTodayUsage(context: Context): List<AppUsageSummary> {
        if (!hasUsageStatsPermission(context)) return emptyList()

        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val startOfDay = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val now = System.currentTimeMillis()
        val stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, startOfDay, now)
            ?: return emptyList()

        val millisByPkg = mutableMapOf<String, Long>()
        for (stat in stats) {
            millisByPkg[stat.packageName] = (millisByPkg[stat.packageName] ?: 0L) + stat.totalTimeInForeground
        }

        return Platform.entries
            .filter { it != Platform.BROWSER_SHORTS }
            .map { platform ->
                val totalMs = platform.packageNames.sumOf { millisByPkg[it] ?: 0L }
                AppUsageSummary(
                    platform = platform,
                    totalMinutesToday = (totalMs / 60_000L).toInt()
                )
            }
            .filter { it.totalMinutesToday > 0 }
            .sortedByDescending { it.totalMinutesToday }
    }
}
