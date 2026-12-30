package com.needora.app.data.auth

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom

private val Context.needoraAuthDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "needora_auth",
)

data class AuthUser(
    val fullName: String,
    val email: String,
    val phone: String,
)

data class AuthSession(
    val isLoggedIn: Boolean = false,
    val user: AuthUser? = null,
)

sealed interface AuthResult {
    data class Success(val user: AuthUser) : AuthResult
    data class Error(val message: String) : AuthResult
}

object AuthValidator {
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun validateFullName(name: String): String? {
        val trimmed = name.trim()
        return when {
            trimmed.isEmpty() -> "Full name is required."
            trimmed.length < 2 -> "Enter at least 2 characters."
            else -> null
        }
    }

    fun validateEmail(email: String): String? {
        val trimmed = email.trim()
        return when {
            trimmed.isEmpty() -> "Email address is required."
            !EMAIL_REGEX.matches(trimmed) -> "Enter a valid email address."
            else -> null
        }
    }

    fun validatePhone(phone: String): String? {
        val digits = phone.filter { it.isDigit() }
        return when {
            phone.trim().isEmpty() -> "Phone number is required."
            digits.length < 10 || digits.length > 15 -> "Enter a valid 10 to 15 digit phone number."
            else -> null
        }
    }

    fun validatePassword(password: String): String? {
        return when {
            password.isEmpty() -> "Password is required."
            password.length < 8 -> "Use at least 8 characters."
            !password.any { it.isLetter() } || !password.any { it.isDigit() } ->
                "Include at least one letter and one number."
            else -> null
        }
    }

    fun validateLoginPassword(password: String): String? {
        return if (password.isEmpty()) "Password is required." else null
    }

    fun validateConfirmPassword(password: String, confirmPassword: String): String? {
        return when {
            confirmPassword.isEmpty() -> "Please confirm your password."
            confirmPassword != password -> "Passwords do not match."
            else -> null
        }
    }
}

object PasswordHasher {
    private const val SALT_BYTES = 16
    private const val HASH_ALGORITHM = "SHA-256"

    fun hashPassword(password: String): String {
        val salt = ByteArray(SALT_BYTES)
        SecureRandom().nextBytes(salt)
        val digest = computeDigest(salt, password)
        return "${salt.toHex()}:${digest.toHex()}"
    }

    fun verifyPassword(password: String, storedValue: String): Boolean {
        val parts = storedValue.split(":")
        if (parts.size != 2) return false
        return try {
            val salt = parts[0].fromHex()
            val expectedHash = parts[1].fromHex()
            val actualHash = computeDigest(salt, password)
            MessageDigest.isEqual(expectedHash, actualHash)
        } catch (_: IllegalArgumentException) {
            false
        }
    }

    private fun computeDigest(salt: ByteArray, password: String): ByteArray {
        val md = MessageDigest.getInstance(HASH_ALGORITHM)
        md.update(salt)
        return md.digest(password.toByteArray(Charsets.UTF_8))
    }

    private fun ByteArray.toHex(): String =
        joinToString(separator = "") { byte -> "%02x".format(byte) }

    private fun String.fromHex(): ByteArray {
        require(length % 2 == 0) { "Invalid hex length" }
        return ByteArray(length / 2) { i ->
            substring(i * 2, i * 2 + 2).toInt(16).toByte()
        }
    }
}

private data class StoredAccount(
    val fullName: String,
    val email: String,
    val phone: String,
    val passwordHash: String,
)

class AuthRepository(private val context: Context) {
    private object Keys {
        val ACCOUNTS_JSON = stringPreferencesKey("registered_accounts_json")
        val ACTIVE_EMAIL = stringPreferencesKey("active_session_email")
    }

    val sessionFlow: Flow<AuthSession> =
        context.needoraAuthDataStore.data.map { prefs ->
            val activeEmail = prefs[Keys.ACTIVE_EMAIL]?.trim()?.lowercase().orEmpty()
            if (activeEmail.isEmpty()) {
                AuthSession(isLoggedIn = false, user = null)
            } else {
                val account = parseAccounts(prefs[Keys.ACCOUNTS_JSON])
                    .firstOrNull { it.email.equals(activeEmail, ignoreCase = true) }
                if (account != null) {
                    AuthSession(
                        isLoggedIn = true,
                        user = AuthUser(
                            fullName = account.fullName,
                            email = account.email,
                            phone = account.phone,
                        ),
                    )
                } else {
                    AuthSession(isLoggedIn = false, user = null)
                }
            }
        }

    suspend fun register(
        fullName: String,
        email: String,
        phone: String,
        password: String,
    ): AuthResult {
        val cleanName = fullName.trim()
        val cleanEmail = email.trim().lowercase()
        val cleanPhone = phone.trim()

        val prefs = context.needoraAuthDataStore.data.first()
        val existing = parseAccounts(prefs[Keys.ACCOUNTS_JSON])
        if (existing.any { it.email.equals(cleanEmail, ignoreCase = true) }) {
            return AuthResult.Error("An account with this email already exists.")
        }

        val newAccount = StoredAccount(
            fullName = cleanName,
            email = cleanEmail,
            phone = cleanPhone,
            passwordHash = PasswordHasher.hashPassword(password),
        )
        val updated = existing + newAccount

        context.needoraAuthDataStore.edit { mutablePrefs ->
            mutablePrefs[Keys.ACCOUNTS_JSON] = serializeAccounts(updated)
            mutablePrefs[Keys.ACTIVE_EMAIL] = cleanEmail
        }

        return AuthResult.Success(
            AuthUser(
                fullName = newAccount.fullName,
                email = newAccount.email,
                phone = newAccount.phone,
            ),
        )
    }

    suspend fun login(email: String, password: String): AuthResult {
        val cleanEmail = email.trim().lowercase()
        val prefs = context.needoraAuthDataStore.data.first()
        val account = parseAccounts(prefs[Keys.ACCOUNTS_JSON])
            .firstOrNull { it.email.equals(cleanEmail, ignoreCase = true) }
            ?: return AuthResult.Error("No account found for this email. Please register first.")

        if (!PasswordHasher.verifyPassword(password, account.passwordHash)) {
            return AuthResult.Error("Incorrect password. Please try again.")
        }

        context.needoraAuthDataStore.edit { mutablePrefs ->
            mutablePrefs[Keys.ACTIVE_EMAIL] = cleanEmail
        }

        return AuthResult.Success(
            AuthUser(
                fullName = account.fullName,
                email = account.email,
                phone = account.phone,
            ),
        )
    }

    suspend fun logout() {
        context.needoraAuthDataStore.edit { mutablePrefs ->
            mutablePrefs.remove(Keys.ACTIVE_EMAIL)
        }
    }

    private fun parseAccounts(json: String?): List<StoredAccount> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(json)
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        StoredAccount(
                            fullName = obj.getString("fullName"),
                            email = obj.getString("email"),
                            phone = obj.getString("phone"),
                            passwordHash = obj.getString("passwordHash"),
                        ),
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun serializeAccounts(accounts: List<StoredAccount>): String {
        val array = JSONArray()
        accounts.forEach { account ->
            array.put(
                JSONObject().apply {
                    put("fullName", account.fullName)
                    put("email", account.email)
                    put("phone", account.phone)
                    put("passwordHash", account.passwordHash)
                },
            )
        }
        return array.toString()
    }
}
