package com.lume.tracker.tracking

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Process
import android.provider.Settings
import java.util.Calendar

data class AppUsageInfo(
    val packageName: String,
    val label: String,
    val category: String,
    val minutes: Int,
    val icon: Drawable?,
    val limitMinutes: Int
)

object UsageTracker {

    fun hasUsagePermission(context: Context): Boolean = runCatching {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager
            ?: return@runCatching false
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        }
        mode == AppOpsManager.MODE_ALLOWED
    }.getOrDefault(false)

    fun openUsageAccessSettings(context: Context) {
        runCatching {
            val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    fun queryAppUsage(
        context: Context,
        daysBack: Int,
        limits: Map<String, Int>
    ): List<AppUsageInfo> = runCatching {
        if (!hasUsagePermission(context)) return@runCatching emptyList()

        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: return@runCatching emptyList()
        val pm = context.packageManager

        val cal = Calendar.getInstance()
        val endMs = cal.timeInMillis
        if (daysBack <= 1) {
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
        } else {
            cal.add(Calendar.DAY_OF_YEAR, -daysBack)
        }
        val startMs = cal.timeInMillis

        val interval = if (daysBack <= 1) UsageStatsManager.INTERVAL_DAILY else UsageStatsManager.INTERVAL_WEEKLY
        val stats = runCatching { usm.queryAndAggregateUsageStats(startMs, endMs) }
            .getOrNull()
            .orEmpty()
            .ifEmpty {
                runCatching { usm.queryUsageStats(interval, startMs, endMs) }
                    .getOrNull()
                    .orEmpty()
                    .associateBy { it.packageName }
            }

        val defaultLimits = mapOf(
            "com.instagram.android" to 60,
            "com.google.android.youtube" to 75,
            "com.whatsapp" to 90,
            "com.android.chrome" to 60
        )

        stats.values
            .filter { it.packageName != context.packageName && it.totalTimeInForeground >= 60_000L }
            .mapNotNull { stat ->
                val pkg = stat.packageName ?: return@mapNotNull null
                val appInfo = runCatching { pm.getApplicationInfo(pkg, 0) }.getOrNull() ?: return@mapNotNull null
                if (runCatching { pm.getLaunchIntentForPackage(pkg) }.getOrNull() == null) return@mapNotNull null

                val label = runCatching { pm.getApplicationLabel(appInfo).toString() }.getOrDefault(pkg)
                val icon = runCatching { pm.getApplicationIcon(pkg) }.getOrNull()
                val mins = (stat.totalTimeInForeground / 60_000L).toInt()
                val cat = classifyCategory(pkg, appInfo)
                val baseLimit = limits[pkg] ?: defaultLimits[pkg] ?: 120
                val scaledLimit = if (daysBack <= 1) baseLimit else baseLimit * daysBack

                AppUsageInfo(
                    packageName = pkg,
                    label = label,
                    category = cat,
                    minutes = mins,
                    icon = icon,
                    limitMinutes = scaledLimit
                )
            }
            .sortedByDescending { it.minutes }
    }.getOrDefault(emptyList())

    private fun classifyCategory(pkg: String, info: ApplicationInfo): String {
        val lower = pkg.lowercase()
        return when {
            lower.contains("instagram") || lower.contains("whatsapp") || lower.contains("snapchat") ||
                lower.contains("telegram") || lower.contains("twitter") || lower.contains("facebook") ||
                lower.contains("reddit") || lower.contains("discord") -> "Social"
            lower.contains("youtube") || lower.contains("netflix") || lower.contains("spotify") ||
                lower.contains("hotstar") || lower.contains("primevideo") || lower.contains("music") -> "Media"
            lower.contains("slack") || lower.contains("teams") || lower.contains("gmail") ||
                lower.contains("docs") || lower.contains("chrome") || lower.contains("notion") ||
                lower.contains("office") || lower.contains("zoom") -> "Work"
            info.category == ApplicationInfo.CATEGORY_SOCIAL -> "Social"
            info.category == ApplicationInfo.CATEGORY_VIDEO || info.category == ApplicationInfo.CATEGORY_AUDIO -> "Media"
            info.category == ApplicationInfo.CATEGORY_PRODUCTIVITY -> "Work"
            else -> "Utility"
        }
    }
}
