package com.lockguard.feature.auth

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.Base64

private val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(name = "auth")

sealed interface VerifyResult {
    data object Success : VerifyResult
    data object NoPin : VerifyResult
    data class Wrong(val attemptsLeft: Int) : VerifyResult
    data class LockedOut(val remainingMs: Long) : VerifyResult
}

class PinRepository(context: Context) {
    private val store = context.applicationContext.authDataStore
    private val data = store.data.catch { if (it is IOException) emit(emptyPreferences()) else throw it }

    val hasPin: Flow<Boolean> = data.map { it[HASH] != null }

    suspend fun setPin(pin: String) {
        require(PinPolicy.isValid(pin)) { "PIN must be 4-8 digits" }
        val salt = PinHasher.newSalt()
        val hash = withContext(Dispatchers.Default) { PinHasher.hash(pin, salt) }
        store.edit {
            it[HASH] = encode(hash)
            it[SALT] = encode(salt)
            it[FAILS] = 0
            it.remove(LOCKED_UNTIL)
        }
    }

    suspend fun verify(pin: String, now: Long = System.currentTimeMillis()): VerifyResult {
        val prefs = data.first()
        val until = prefs[LOCKED_UNTIL] ?: 0L
        if (now < until) return VerifyResult.LockedOut(until - now)
        val hash = prefs[HASH] ?: return VerifyResult.NoPin
        val salt = prefs[SALT] ?: return VerifyResult.NoPin
        val ok = withContext(Dispatchers.Default) { PinHasher.verify(pin, decode(salt), decode(hash)) }
        if (ok) {
            store.edit { it[FAILS] = 0; it.remove(LOCKED_UNTIL) }
            return VerifyResult.Success
        }
        val fails = (prefs[FAILS] ?: 0) + 1
        return if (fails >= MAX_ATTEMPTS) {
            store.edit { it[FAILS] = 0; it[LOCKED_UNTIL] = now + LOCKOUT_MS }
            VerifyResult.LockedOut(LOCKOUT_MS)
        } else {
            store.edit { it[FAILS] = fails }
            VerifyResult.Wrong(MAX_ATTEMPTS - fails)
        }
    }

    private fun encode(b: ByteArray) = Base64.getEncoder().encodeToString(b)
    private fun decode(s: String) = Base64.getDecoder().decode(s)

    companion object {
        const val MAX_ATTEMPTS = 5
        const val LOCKOUT_MS = 30_000L
        private val HASH = stringPreferencesKey("pin_hash")
        private val SALT = stringPreferencesKey("pin_salt")
        private val FAILS = intPreferencesKey("failed_attempts")
        private val LOCKED_UNTIL = longPreferencesKey("locked_until")
    }
}