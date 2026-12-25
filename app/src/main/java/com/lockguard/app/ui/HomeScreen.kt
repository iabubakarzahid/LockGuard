package com.lockguard.app.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lockguard.app.LockGuardApp
import com.lockguard.core.compat.AndroidCompat
import com.lockguard.feature.biometric.BiometricAuthenticator
import com.lockguard.feature.biometric.BiometricAvailability
import com.lockguard.feature.discovery.AppDiscovery
import com.lockguard.feature.discovery.InstalledApp
import com.lockguard.feature.monitoring.AppMonitorService
import com.lockguard.feature.permissions.PermissionChecker
import com.lockguard.feature.permissions.PermissionSettings
import com.lockguard.feature.permissions.PermissionStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(app: LockGuardApp) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var permissions by remember { mutableStateOf(PermissionChecker.check(context)) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { permissions = PermissionChecker.check(context) }
    val notificationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        permissions = PermissionChecker.check(context)
    }

    val locked by app.lockedAppsRepository.lockedApps.collectAsStateWithLifecycle(initialValue = emptySet())
    val enabled by app.lockedAppsRepository.protectionEnabled.collectAsStateWithLifecycle(initialValue = null)
    val running by AppMonitorService.running.collectAsStateWithLifecycle()
    val apps by produceState<List<InstalledApp>?>(null) {
        value = withContext(Dispatchers.IO) { app.discovery.launchableApps() }
    }
    var query by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(enabled, permissions.coreGranted) {
        when (enabled) {
            true -> if (permissions.coreGranted) AppMonitorService.start(context)
            false -> AppMonitorService.stop(context)
            null -> Unit
        }
    }

    Scaffold(topBar = { CenterAlignedTopAppBar(title = { Text("LockGuard") }) }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = padding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                ProtectionCard(
                    enabled = enabled == true,
                    running = running,
                    canEnable = permissions.coreGranted,
                    lockedCount = locked.size,
                    biometric = BiometricAuthenticator.availability(context),
                    onToggle = { on -> scope.launch { app.lockedAppsRepository.setProtectionEnabled(on) } },
                )
            }
            if (!permissions.allGranted) {
                item {
                    PermissionsCard(
                        status = permissions,
                        onUsage = { PermissionSettings.openUsageAccess(context) },
                        onOverlay = { PermissionSettings.openOverlay(context) },
                        onNotifications = {
                            if (AndroidCompat.needsNotificationRuntimePermission) {
                                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                PermissionSettings.openNotificationSettings(context)
                            }
                        },
                        onBattery = { PermissionSettings.openBattery(context) },
                    )
                }
            }
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    placeholder = { Text("Search apps") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                )
            }
            val list = apps
            when {
                list == null -> item {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                else -> {
                    val filtered = list.filter {
                        query.isBlank() || it.label.contains(query, ignoreCase = true) ||
                            it.packageName.contains(query, ignoreCase = true)
                    }.sortedByDescending { it.packageName in locked }
                    if (filtered.isEmpty()) {
                        item {
                            Text(
                                "No apps match \"$query\".",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(16.dp),
                            )
                        }
                    }
                    items(filtered, key = { it.packageName }) { item ->
                        val isLocked = item.packageName in locked
                        AppRow(item, isLocked, app.discovery) { lock ->
                            scope.launch { app.lockedAppsRepository.setLocked(item.packageName, lock) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProtectionCard(
    enabled: Boolean,
    running: Boolean,
    canEnable: Boolean,
    lockedCount: Int,
    biometric: BiometricAvailability,
    onToggle: (Boolean) -> Unit,
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("App protection", style = MaterialTheme.typography.titleMedium)
                    Text(
                        when {
                            !canEnable -> "Grant the permissions below to turn this on."
                            enabled && running -> "On Â· $lockedCount app${if (lockedCount == 1) "" else "s"} protected"
                            enabled -> "Startingâ€¦"
                            else -> "Off"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Switch(checked = enabled && canEnable, onCheckedChange = onToggle, enabled = canEnable)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                when (biometric) {
                    BiometricAvailability.AVAILABLE -> "Fingerprint or face unlock is available."
                    BiometricAvailability.NOT_ENROLLED -> "Add a fingerprint or face in system Settings to unlock faster."
                    else -> "Biometric unlock isn't available on this device. Your PIN is used instead."
                },
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun PermissionsCard(
    status: PermissionStatus,
    onUsage: () -> Unit,
    onOverlay: () -> Unit,
    onNotifications: () -> Unit,
    onBattery: () -> Unit,
) {
    Card {
        Column(Modifier.padding(vertical = 8.dp)) {
            Text(
                "Permissions",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            PermissionRow("Usage access", "Required: tells LockGuard which app is open.", status.usageAccess, onUsage)
            PermissionRow("Display over other apps", "Required: lets the lock screen appear on top.", status.overlay, onOverlay)
            PermissionRow("Notifications", "Shows that protection is running.", status.notifications, onNotifications)
            PermissionRow("Unrestricted battery", "Stops the system from pausing protection.", status.batteryUnrestricted, onBattery)
        }
    }
}

@Composable
private fun PermissionRow(title: String, description: String, granted: Boolean, onGrant: () -> Unit) {
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = { Text(description) },
        leadingContent = {
            Icon(
                if (granted) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                contentDescription = if (granted) "Granted" else "Not granted",
                tint = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            )
        },
        trailingContent = { if (!granted) FilledTonalButton(onClick = onGrant) { Text("Grant") } },
    )
}

@Composable
private fun AppRow(item: InstalledApp, isLocked: Boolean, discovery: AppDiscovery, onToggle: (Boolean) -> Unit) {
    val icon by produceState<ImageBitmap?>(null, item.packageName) {
        value = withContext(Dispatchers.IO) { discovery.iconFor(item.packageName)?.toBitmap(96, 96)?.asImageBitmap() }
    }
    ListItem(
        headlineContent = { Text(item.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        supportingContent = { Text(item.packageName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingContent = {
            val bmp = icon
            if (bmp != null) Image(bmp, contentDescription = null, modifier = Modifier.size(40.dp))
            else Spacer(Modifier.width(40.dp))
        },
        trailingContent = { Switch(checked = isLocked, onCheckedChange = onToggle) },
        modifier = Modifier.clickable { onToggle(!isLocked) },
    )
}