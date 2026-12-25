package com.lockguard.feature.monitoring

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import com.lockguard.core.compat.AndroidCompat

/** Reads UsageStats events to find the app currently in front. Requires usage access. */
class ForegroundAppDetector(context: Context) {
    private val usm = context.getSystemService(UsageStatsManager::class.java)
    private var lastQuery = System.currentTimeMillis() - LOOKBACK_MS
    private var current: String? = null
    private val event = UsageEvents.Event()

    fun poll(): String? {
        val manager = usm ?: return null
        val now = System.currentTimeMillis()
        val events = manager.queryEvents(lastQuery, now) ?: return current
        val type = AndroidCompat.foregroundEventType
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType == type) current = event.packageName
        }
        lastQuery = now
        return current
    }

    private companion object {
        const val LOOKBACK_MS = 10_000L
    }
}