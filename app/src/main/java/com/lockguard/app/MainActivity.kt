package com.lockguard.app

import android.os.Bundle
import android.os.SystemClock
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lockguard.app.ui.HomeScreen
import com.lockguard.app.ui.SetupPinScreen
import com.lockguard.app.ui.UnlockScreen
import com.lockguard.core.designsystem.LockGuardTheme
import com.lockguard.feature.auth.VerifyResult
import com.lockguard.feature.biometric.BiometricAuthenticator
import com.lockguard.feature.biometric.BiometricAvailability
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {
    private val unlocked = mutableStateOf(false)
    private var stoppedAt = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        unlocked.value = savedInstanceState?.getBoolean(KEY_UNLOCKED) ?: false
        stoppedAt = savedInstanceState?.getLong(KEY_STOPPED_AT) ?: 0L
        val app = lockGuardApp
        setContent {
            LockGuardTheme {
                val hasPin by app.pinRepository.hasPin.collectAsStateWithLifecycle(initialValue = null)
                when (hasPin) {
                    null -> Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { Box(Modifier.fillMaxSize()) }
                    false -> SetupPinScreen(onPinChosen = { pin ->
                        app.pinRepository.setPin(pin)
                        unlocked.value = true
                    })
                    true -> if (unlocked.value) HomeScreen(app) else Gate { unlocked.value = true }
                }
            }
        }
    }

    @Composable
    private fun Gate(onUnlocked: () -> Unit) {
        var error by remember { mutableStateOf<String?>(null) }
        val scope = rememberCoroutineScope()
        val canUseBiometric = BiometricAuthenticator.availability(this) == BiometricAvailability.AVAILABLE
        val showBiometric = {
            BiometricAuthenticator.authenticate(this, "Unlock LockGuard", null, onSuccess = onUnlocked)
        }
        LaunchedEffect(Unit) { if (canUseBiometric) showBiometric() }
        UnlockScreen(
            title = "LockGuard",
            subtitle = "Enter your PIN to manage protected apps",
            icon = null,
            error = error,
            biometricAvailable = canUseBiometric,
            onPin = { pin ->
                scope.launch {
                    when (val r = lockGuardApp.pinRepository.verify(pin)) {
                        VerifyResult.Success, VerifyResult.NoPin -> onUnlocked()
                        is VerifyResult.Wrong -> error = "Wrong PIN. ${r.attemptsLeft} attempts left."
                        is VerifyResult.LockedOut -> error = "Too many attempts. Try again in ${(r.remainingMs + 999) / 1000}s."
                    }
                }
            },
            onBiometric = { showBiometric() },
        )
    }

    override fun onStart() {
        super.onStart()
        // Short grace period so granting a permission in Settings doesn't force a re-unlock.
        if (unlocked.value && stoppedAt > 0 && SystemClock.elapsedRealtime() - stoppedAt > RELOCK_AFTER_MS) {
            unlocked.value = false
        }
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) stoppedAt = SystemClock.elapsedRealtime()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_UNLOCKED, unlocked.value)
        outState.putLong(KEY_STOPPED_AT, stoppedAt)
    }

    private companion object {
        const val KEY_UNLOCKED = "unlocked"
        const val KEY_STOPPED_AT = "stopped_at"
        const val RELOCK_AFTER_MS = 60_000L
    }
}