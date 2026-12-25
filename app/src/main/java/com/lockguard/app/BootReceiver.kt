package com.lockguard.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.lockguard.feature.monitoring.AppMonitorService
import com.lockguard.feature.permissions.PermissionChecker
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Restarts protection after a reboot or app update, if the user had it on. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED && intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        val pending = goAsync()
        val app = context.lockGuardApp
        app.appScope.launch {
            try {
                if (app.lockedAppsRepository.protectionEnabled.first() && PermissionChecker.check(app).coreGranted) {
                    AppMonitorService.start(app)
                }
            } finally {
                pending.finish()
            }
        }
    }
}