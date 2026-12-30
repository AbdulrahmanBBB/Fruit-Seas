package com.example.data

import android.content.Context
import android.util.Base64
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale

data class LocalAuthUser(
    val userId: String,
    val username: String
)

sealed interface LocalAuthResult {
    data class Success(val user: LocalAuthUser) : LocalAuthResult
    data class Error(val message: String) : LocalAuthResult
}

/**
 * On-device local account registry (username + salted SHA-256 password hash)
 * stored in SharedPreferences so players can register, log in, and log out
 * with zero Google sign-in required.
 */
class LocalAuthStorage(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun currentSession(): LocalAuthUser? {
        val uid = prefs.getString(KEY_SESSION_UID, null)?.takeIf { it.isNotBlank() } ?: return null
        val name = prefs.getString(KEY_SESSION_NAME, null)?.takeIf { it.isNotBlank() } ?: return null
        return LocalAuthUser(userId = uid, username = name)
    }

    fun register(rawUsername: String, rawPassword: String): LocalAuthResult {
        val username = rawUsername.trim()
        val password = rawPassword
        if (username.length < 3) {
            return LocalAuthResult.Error("Username must be at least 3 characters.")
        }
        if (username.length > 20) {
            return LocalAuthResult.Error("Username must be 20 characters or fewer.")
        }
        if (!USERNAME_REGEX.matches(username)) {
            return LocalAuthResult.Error("Use letters, numbers, or underscores only.")
        }
        if (password.length < 4) {
            return LocalAuthResult.Error("Password must be at least 4 characters.")
        }

        val accounts = loadAccountsJson()
        val normalizedKey = username.lowercase(Locale.US)
        if (accounts.has(normalizedKey)) {
            return LocalAuthResult.Error("That username is already taken.")
        }

        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val hash = hashPassword(password, salt)
        val userId = "local_$normalizedKey"

        val entry = JSONObject().apply {
            put("userId", userId)
            put("username", username)
            put("salt", Base64.encodeToString(salt, Base64.NO_WRAP))
            put("hash", Base64.encodeToString(hash, Base64.NO_WRAP))
            put("createdAt", System.currentTimeMillis())
        }
        accounts.put(normalizedKey, entry)
        prefs.edit()
            .putString(KEY_ACCOUNTS, accounts.toString())
            .putString(KEY_SESSION_UID, userId)
            .putString(KEY_SESSION_NAME, username)
            .apply()

        return LocalAuthResult.Success(LocalAuthUser(userId = userId, username = username))
    }

    fun login(rawUsername: String, rawPassword: String): LocalAuthResult {
        val username = rawUsername.trim()
        if (username.isEmpty() || rawPassword.isEmpty()) {
            return LocalAuthResult.Error("Enter both username and password.")
        }

        val accounts = loadAccountsJson()
        val normalizedKey = username.lowercase(Locale.US)
        if (!accounts.has(normalizedKey)) {
            return LocalAuthResult.Error("Wrong username or password.")
        }

        val entry = accounts.optJSONObject(normalizedKey)
            ?: return LocalAuthResult.Error("Could not read saved account.")
        val storedSalt = entry.optString("salt", "")
        val storedHash = entry.optString("hash", "")
        if (storedSalt.isEmpty() || storedHash.isEmpty()) {
            return LocalAuthResult.Error("Saved account data is invalid.")
        }

        val saltBytes = Base64.decode(storedSalt, Base64.NO_WRAP)
        val expectedHash = Base64.decode(storedHash, Base64.NO_WRAP)
        val actualHash = hashPassword(rawPassword, saltBytes)
        if (!MessageDigest.isEqual(expectedHash, actualHash)) {
            return LocalAuthResult.Error("Wrong username or password.")
        }

        val userId = entry.optString("userId", "local_$normalizedKey")
        val displayName = entry.optString("username", username)
        prefs.edit()
            .putString(KEY_SESSION_UID, userId)
            .putString(KEY_SESSION_NAME, displayName)
            .apply()

        return LocalAuthResult.Success(LocalAuthUser(userId = userId, username = displayName))
    }

    fun logout() {
        prefs.edit()
            .remove(KEY_SESSION_UID)
            .remove(KEY_SESSION_NAME)
            .apply()
    }

    private fun loadAccountsJson(): JSONObject {
        val raw = prefs.getString(KEY_ACCOUNTS, null) ?: return JSONObject()
        return try {
            JSONObject(raw)
        } catch (_: Exception) {
            JSONObject()
        }
    }

    private fun hashPassword(password: String, salt: ByteArray): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(salt)
        return digest.digest(password.toByteArray(Charsets.UTF_8))
    }

    private companion object {
        const val PREFS_NAME = "fruit_seas_local_auth"
        const val KEY_ACCOUNTS = "accounts_json"
        const val KEY_SESSION_UID = "session_uid"
        const val KEY_SESSION_NAME = "session_username"
        val USERNAME_REGEX = Regex("^[A-Za-z0-9_]+$")
    }
}
