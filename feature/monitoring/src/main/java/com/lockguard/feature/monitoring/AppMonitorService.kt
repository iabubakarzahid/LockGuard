package com.lockguard.feature.monitoring

import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.IBinder
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.lockguard.core.compat.AndroidCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

interface ForegroundAppListener {
    fun onForegroundAppChanged(packageName: String)
    fun onScreenOff()
}

/** Set once by the Application; keeps monitoring independent of the locking UI. */
object MonitoringBridge {
    @Volatile var listener: ForegroundAppListener? = null
}

class AppMonitorService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == Intent.ACTION_SCREEN_OFF) MonitoringBridge.listener?.onScreenOff()
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        NotificationManagerCompat.from(this).createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_LOW)
                .setName("App protection")
                .setDescription("Shown while LockGuard protects your apps")
                .build()
        )
        AndroidCompat.startForegroundSpecialUse(this, NOTIFICATION_ID, buildNotification())
        ContextCompat.registerReceiver(
            this, screenReceiver, IntentFilter(Intent.ACTION_SCREEN_OFF), ContextCompat.RECEIVER_NOT_EXPORTED
        )
        _running.value = true
        scope.launch {
            val detector = ForegroundAppDetector(this@AppMonitorService)
            var last: String? = null
            while (isActive) {
                val pkg = runCatching { detector.poll() }.getOrNull()
                if (pkg != null && pkg != last) {
                    last = pkg
                    MonitoringBridge.listener?.onForegroundAppChanged(pkg)
                }
                delay(POLL_INTERVAL_MS)
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        runCatching { unregisterReceiver(screenReceiver) }
        _running.value = false
        super.onDestroy()
    }

    private fun buildNotification() = NotificationCompat.Builder(this, CHANNEL_ID)
        .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
        .setContentTitle("App protection is on")
        .setContentText("LockGuard is watching for protected apps")
        .setOngoing(true)
        .setPriority(NotificationCompat.PRIORITY_LOW)
        .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
        .apply {
            packageManager.getLaunchIntentForPackage(packageName)?.let {
                setContentIntent(PendingIntent.getActivity(this@AppMonitorService, 0, it, PendingIntent.FLAG_IMMUTABLE))
            }
        }
        .build()

    companion object {
        private const val CHANNEL_ID = "protection"
        private const val NOTIFICATION_ID = 1001
        private const val POLL_INTERVAL_MS = 300L
        private const val ACTION_STOP = "com.lockguard.action.STOP_MONITOR"

        private val _running = MutableStateFlow(false)
        val running: StateFlow<Boolean> = _running.asStateFlow()

        fun start(context: Context): Boolean =
            AndroidCompat.startForegroundServiceSafely(context, Intent(context, AppMonitorService::class.java))

        fun stop(context: Context) {
            context.stopService(Intent(context, AppMonitorService::class.java))
        }
    }
}