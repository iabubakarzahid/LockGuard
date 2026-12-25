package com.lockguard.feature.locking

sealed interface LockDecision {
    data object Ignore : LockDecision
    data object Allow : LockDecision
    data class Lock(val packageName: String) : LockDecision
}

/**
 * Pure decision logic, no Android types, so it is fully unit tested.
 * An unlocked app stays unlocked until the user switches to a different app
 * or the screen turns off.
 */
class LockEngine(private val ownPackage: String) {
    @Volatile private var lockedApps: Set<String> = emptySet()
    @Volatile var enabled: Boolean = true
    private val unlocked = mutableSetOf<String>()

    fun updateLockedApps(packages: Set<String>) {
        lockedApps = packages
    }

    @Synchronized
    fun onForegroundChanged(packageName: String): LockDecision {
        if (packageName == ownPackage) return LockDecision.Ignore
        unlocked.retainAll(setOf(packageName))
        if (!enabled || packageName !in lockedApps) return LockDecision.Allow
        return if (packageName in unlocked) LockDecision.Allow else LockDecision.Lock(packageName)
    }

    @Synchronized
    fun markUnlocked(packageName: String) {
        unlocked.add(packageName)
    }

    @Synchronized
    fun onScreenOff() {
        unlocked.clear()
    }
}