package com.lockguard.app

import android.app.Application
import android.content.Context
import android.content.Intent
import com.lockguard.core.compat.AndroidCompat
import com.lockguard.feature.auth.PinRepository
import com.lockguard.feature.discovery.AppDiscovery
import com.lockguard.feature.locking.LockDecision
import com.lockguard.feature.locking.LockEngine
import com.lockguard.feature.locking.LockedAppsRepository
import com.lockguard.feature.monitoring.ForegroundAppListener
import com.lockguard.feature.monitoring.MonitoringBridge
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Wires the independent modules together. */
class LockGuardApp : Application() {
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    lateinit var pinRepository: PinRepository
        private set
    lateinit var lockedAppsRepository: LockedAppsRepository
        private set
    lateinit var discovery: AppDiscovery
        private set
    lateinit var lockEngine: LockEngine
        private set

    override fun onCreate() {
        super.onCreate()
        pinRepository = PinRepository(this)
        lockedAppsRepository = LockedAppsRepository(this)
        discovery = AppDiscovery(this)
        lockEngine = LockEngine(ownPackage = packageName)

        appScope.launch { lockedAppsRepository.lockedApps.collect { lockEngine.updateLockedApps(it) } }
        appScope.launch { pinRepository.hasPin.collect { lockEngine.enabled = it } }

        MonitoringBridge.listener = object : ForegroundAppListener {
            override fun onForegroundAppChanged(packageName: String) {
                val decision = lockEngine.onForegroundChanged(packageName)
                if (decision is LockDecision.Lock) showLockScreen(decision.packageName)
            }

            override fun onScreenOff() = lockEngine.onScreenOff()
        }
    }

    private fun showLockScreen(target: String) {
        val intent = Intent(this, LockActivity::class.java)
            .putExtra(LockActivity.EXTRA_PACKAGE, target)
            .addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_NO_ANIMATION or
                    Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
            )
        AndroidCompat.startActivityFromBackground(this, intent)
    }
}

val Context.lockGuardApp: LockGuardApp get() = applicationContext as LockGuardApp