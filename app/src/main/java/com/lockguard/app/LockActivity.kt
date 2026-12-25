package com.lockguard.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.lockguard.app.ui.UnlockScreen
import com.lockguard.core.compat.AndroidCompat
import com.lockguard.core.designsystem.LockGuardTheme
import com.lockguard.feature.auth.VerifyResult
import com.lockguard.feature.biometric.BiometricAuthenticator
import com.lockguard.feature.biometric.BiometricAvailability
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Full-screen lock shown on top of a protected app. */
class LockActivity : FragmentActivity() {
    private val targetPackage = mutableStateOf<String?>(null)
    private val error = mutableStateOf<String?>(null)
    private var biometricShownFor: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        targetPackage.value = intent.getStringExtra(EXTRA_PACKAGE)
        if (targetPackage.value == null) {
            finish()
            return
        }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = goHome()
        })
        val app = lockGuardApp
        setContent {
            LockGuardTheme {
                val pkg = targetPackage.value ?: return@LockGuardTheme
                val label = remember(pkg) { app.discovery.labelFor(pkg) }
                val icon by produceState<ImageBitmap?>(null, pkg) {
                    value = withContext(Dispatchers.IO) {
                        app.discovery.iconFor(pkg)?.toBitmap(144, 144)?.asImageBitmap()
                    }
                }
                UnlockScreen(
                    title = "Unlock $label",
                    subtitle = "Enter your LockGuard PIN",
                    icon = icon,
                    error = error.value,
                    biometricAvailable = BiometricAuthenticator.availability(this) == BiometricAvailability.AVAILABLE,
                    onPin = ::verifyPin,
                    onBiometric = ::showBiometric,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val pkg = intent.getStringExtra(EXTRA_PACKAGE) ?: return
        if (pkg != targetPackage.value) {
            targetPackage.value = pkg
            error.value = null
            biometricShownFor = null
        }
    }

    override fun onResume() {
        super.onResume()
        val pkg = targetPackage.value ?: return
        if (biometricShownFor != pkg) {
            biometricShownFor = pkg
            showBiometric()
        }
    }

    private fun showBiometric() {
        val pkg = targetPackage.value ?: return
        BiometricAuthenticator.authenticate(
            activity = this,
            title = "Unlock ${lockGuardApp.discovery.labelFor(pkg)}",
            subtitle = null,
            onSuccess = ::unlock,
        )
    }

    private fun verifyPin(pin: String) {
        lifecycleScope.launch {
            when (val r = lockGuardApp.pinRepository.verify(pin)) {
                VerifyResult.Success, VerifyResult.NoPin -> unlock()
                is VerifyResult.Wrong -> error.value = "Wrong PIN. ${r.attemptsLeft} attempts left."
                is VerifyResult.LockedOut -> error.value = "Too many attempts. Try again in ${(r.remainingMs + 999) / 1000}s."
            }
        }
    }

    private fun unlock() {
        targetPackage.value?.let { lockGuardApp.lockEngine.markUnlocked(it) }
        AndroidCompat.disableCloseTransition(this)
        finish()
    }

    private fun goHome() {
        startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        finish()
    }

    companion object {
        const val EXTRA_PACKAGE = "com.lockguard.extra.PACKAGE"
    }
}