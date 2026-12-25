package com.lockguard.feature.discovery

import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import com.lockguard.core.compat.AndroidCompat

data class InstalledApp(val packageName: String, val label: String)

/** Finds apps the user can open from the launcher. Call off the main thread. */
class AppDiscovery(context: Context) {
    private val appContext = context.applicationContext
    private val pm = appContext.packageManager

    fun launchableApps(): List<InstalledApp> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return AndroidCompat.queryIntentActivities(pm, intent)
            .map { it.activityInfo }
            .filter { it.packageName != appContext.packageName }
            .distinctBy { it.packageName }
            .map { InstalledApp(it.packageName, it.applicationInfo.loadLabel(pm).toString()) }
            .sortedBy { it.label.lowercase() }
    }

    fun labelFor(packageName: String): String =
        runCatching { pm.getApplicationLabel(AndroidCompat.getApplicationInfo(pm, packageName)).toString() }
            .getOrDefault(packageName)

    fun iconFor(packageName: String): Drawable? =
        runCatching { pm.getApplicationIcon(packageName) }.getOrNull()
}