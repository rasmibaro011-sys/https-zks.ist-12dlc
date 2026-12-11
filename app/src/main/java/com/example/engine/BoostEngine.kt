package com.example.engine

import android.app.ActivityManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import com.example.data.model.BoostResult
import com.example.data.model.PerformanceMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

class BoostEngine(private val context: Context) {

    private val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    suspend fun runTurboBoost(
        mode: PerformanceMode,
        enableDnd: Boolean
    ): BoostResult = withContext(Dispatchers.IO) {
        val beforeInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(beforeInfo)
        val beforeAvailMb = beforeInfo.availMem / (1024L * 1024L)

        // Trim background processes where Android permits
        val pm = context.packageManager
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolvedApps = pm.queryIntentActivities(launcherIntent, 0)
        var clearedCount = 0
        val selfPkg = context.packageName

        for (info in resolvedApps) {
            val pkg = info.activityInfo?.packageName ?: continue
            if (pkg != selfPkg) {
                runCatching {
                    activityManager.killBackgroundProcesses(pkg)
                    clearedCount++
                }
            }
        }

        // Encourage VM memory reclamation & clear internal temp cache
        runCatching {
            context.cacheDir.listFiles()?.forEach { file ->
                if (file.isFile && file.name.endsWith(".tmp")) {
                    file.delete()
                }
            }
            System.gc()
        }

        delay(450L)

        val afterInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(afterInfo)
        val afterAvailMb = afterInfo.availMem / (1024L * 1024L)
        val deltaMb = (afterAvailMb - beforeAvailMb).toInt().coerceAtLeast(0)

        val dndApplied = if (enableDnd && notificationManager.isNotificationPolicyAccessGranted) {
            runCatching {
                notificationManager.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY)
                true
            }.getOrDefault(false)
        } else {
            false
        }

        BoostResult(
            ramFreedMb = deltaMb,
            processesCleared = clearedCount.coerceAtMost(99),
            modeApplied = mode,
            dndApplied = dndApplied
        )
    }

    fun isDndPolicyGranted(): Boolean = notificationManager.isNotificationPolicyAccessGranted

    fun setDndActive(active: Boolean): Boolean {
        if (!notificationManager.isNotificationPolicyAccessGranted) return false
        return runCatching {
            notificationManager.setInterruptionFilter(
                if (active) NotificationManager.INTERRUPTION_FILTER_PRIORITY
                else NotificationManager.INTERRUPTION_FILTER_ALL
            )
            true
        }.getOrDefault(false)
    }

    fun launchGame(packageName: String): Boolean {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(launchIntent)
            true
        }.getOrDefault(false)
    }
}
