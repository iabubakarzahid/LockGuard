package com.lockguard.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lockguard.core.designsystem.PinEntry
import kotlinx.coroutines.launch

@Composable
fun SetupPinScreen(onPinChosen: suspend (String) -> Unit) {
    var first by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(Icons.Filled.Lock, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(56.dp))
            Spacer(Modifier.height(8.dp))
            Text("Welcome to LockGuard", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(16.dp))
            key(first) {
                PinEntry(
                    title = if (first == null) "Create a PIN" else "Confirm your PIN",
                    subtitle = if (first == null) "4 to 8 digits. You'll use it to unlock protected apps." else "Enter the same PIN again.",
                    error = error,
                    onSubmit = { pin ->
                        val chosen = first
                        when {
                            chosen == null -> { first = pin; error = null }
                            chosen == pin -> scope.launch { onPinChosen(pin) }
                            else -> { first = null; error = "PINs didn't match. Start again." }
                        }
                    },
                )
            }
        }
    }
}