package com.lockguard.feature.permissions

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import com.lockguard.core.compat.AndroidCompat

data class PermissionStatus(
    val usageAccess: Boolean,
    val overlay: Boolean,
    val notifications: Boolean,
    val batteryUnrestricted: Boolean,
) {
    /** Needed for locking to work at all. */
    val coreGranted: Boolean get() = usageAccess && overlay
    val allGranted: Boolean get() = coreGranted && notifications && batteryUnrestricted
}

object PermissionChecker {
    fun check(context: Context) = PermissionStatus(
        usageAccess = AndroidCompat.hasUsageAccess(context),
        overlay = AndroidCompat.canDrawOverlays(context),
        notifications = AndroidCompat.hasNotificationPermission(context),
        batteryUnrestricted = AndroidCompat.isIgnoringBatteryOptimizations(context),
    )
}

/** Opens the right system settings screen, with a graceful fallback to app details. */
object PermissionSettings {
    fun openUsageAccess(context: Context) = open(context, Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))

    fun openOverlay(context: Context) = open(
        context,
        Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + context.packageName)),
    )

    fun openBattery(context: Context) = open(context, Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))

    fun openNotificationSettings(context: Context) = open(
        context,
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
    )

    private fun open(context: Context, intent: Intent) {
        try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: ActivityNotFoundException) {
            context.startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + context.packageName))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }
}