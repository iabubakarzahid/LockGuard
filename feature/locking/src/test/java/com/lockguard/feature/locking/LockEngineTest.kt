package com.lockguard.feature.locking

import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class LockEngineTest {
    private lateinit var engine: LockEngine

    @Before fun setUp() {
        engine = LockEngine(ownPackage = "com.lockguard.app")
        engine.updateLockedApps(setOf("com.bank", "com.chat"))
    }

    @Test fun locksProtectedApp() =
        assertEquals(LockDecision.Lock("com.bank"), engine.onForegroundChanged("com.bank"))

    @Test fun allowsUnprotectedApp() =
        assertEquals(LockDecision.Allow, engine.onForegroundChanged("com.maps"))

    @Test fun ignoresOwnLockScreen() =
        assertEquals(LockDecision.Ignore, engine.onForegroundChanged("com.lockguard.app"))

    @Test fun staysUnlockedAfterReturningFromLockScreen() {
        engine.onForegroundChanged("com.bank")
        engine.onForegroundChanged("com.lockguard.app")
        engine.markUnlocked("com.bank")
        assertEquals(LockDecision.Allow, engine.onForegroundChanged("com.bank"))
    }

    @Test fun switchingAppsRelocks() {
        engine.markUnlocked("com.bank")
        assertEquals(LockDecision.Allow, engine.onForegroundChanged("com.bank"))
        engine.onForegroundChanged("com.launcher")
        assertEquals(LockDecision.Lock("com.bank"), engine.onForegroundChanged("com.bank"))
    }

    @Test fun switchingBetweenTwoProtectedAppsLocksEach() {
        engine.markUnlocked("com.bank")
        engine.onForegroundChanged("com.bank")
        assertEquals(LockDecision.Lock("com.chat"), engine.onForegroundChanged("com.chat"))
    }

    @Test fun screenOffRelocks() {
        engine.markUnlocked("com.bank")
        engine.onScreenOff()
        assertEquals(LockDecision.Lock("com.bank"), engine.onForegroundChanged("com.bank"))
    }

    @Test fun disabledEngineAllowsEverything() {
        engine.enabled = false
        assertEquals(LockDecision.Allow, engine.onForegroundChanged("com.bank"))
    }

    @Test fun unprotectingAppStopsLocking() {
        engine.updateLockedApps(setOf("com.chat"))
        assertEquals(LockDecision.Allow, engine.onForegroundChanged("com.bank"))
    }
}