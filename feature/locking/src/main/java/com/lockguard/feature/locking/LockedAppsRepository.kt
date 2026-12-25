package com.lockguard.feature.locking

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.lockDataStore: DataStore<Preferences> by preferencesDataStore(name = "lock_settings")

class LockedAppsRepository(context: Context) {
    private val store = context.applicationContext.lockDataStore
    private val data = store.data.catch { if (it is IOException) emit(emptyPreferences()) else throw it }

    val lockedApps: Flow<Set<String>> = data.map { it[LOCKED] ?: emptySet() }.distinctUntilChanged()
    val protectionEnabled: Flow<Boolean> = data.map { it[ENABLED] ?: false }.distinctUntilChanged()

    suspend fun setLocked(packageName: String, locked: Boolean) {
        store.edit {
            val current = it[LOCKED] ?: emptySet()
            it[LOCKED] = if (locked) current + packageName else current - packageName
        }
    }

    suspend fun setProtectionEnabled(enabled: Boolean) {
        store.edit { it[ENABLED] = enabled }
    }

    private companion object {
        val LOCKED = stringSetPreferencesKey("locked_packages")
        val ENABLED = booleanPreferencesKey("protection_enabled")
    }
}