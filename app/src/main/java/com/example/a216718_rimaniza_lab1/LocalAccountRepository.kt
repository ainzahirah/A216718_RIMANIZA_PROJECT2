package com.example.a216718_rimaniza_lab1

import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.UUID

data class AccountSession(val accountId: String, val name: String, val email: String)

internal fun normalizeEmail(email: String) = email.trim().lowercase(Locale.ROOT)

internal class LocalAccountRepository(private val database: LocalAccountDatabase) {
    private val dao = database.accountDao()

    private fun LocalUserEntity.toSession() = AccountSession(id, name, email)

    suspend fun restoreSession(): AccountSession? = dao.currentUser()

    suspend fun register(name: String, email: String, password: String) {
        val salt = PasswordHasher.newSalt()
        val modern = Build.VERSION.SDK_INT >= 26
        val algorithm = if (modern) PasswordHasher.MODERN_ALGORITHM else PasswordHasher.LEGACY_ALGORITHM
        val iterations = if (modern) PasswordHasher.MODERN_ITERATIONS else PasswordHasher.LEGACY_ITERATIONS
        val hash = withContext(Dispatchers.Default) {
            PasswordHasher.derive(password, salt, algorithm, iterations)
        }
        val user = LocalUserEntity(UUID.randomUUID().toString(), name, normalizeEmail(email), hash, salt,
            algorithm, iterations, System.currentTimeMillis())
        try {
            // Registration only creates the user. Login alone creates a session.
            dao.insertUser(user)
        } finally {
            hash.fill(0)
        }
    }

    suspend fun login(email: String, password: String): AccountSession? {
        val user = dao.findByEmail(normalizeEmail(email)) ?: return null
        val valid = try {
            withContext(Dispatchers.Default) {
                PasswordHasher.verify(password, user.passwordHash, user.passwordSalt,
                    user.passwordAlgorithm, user.passwordIterations)
            }
        } finally {
            user.passwordHash.fill(0)
        }
        if (!valid) return null
        dao.saveSession(LocalSessionEntity(accountId = user.id))
        return user.toSession()
    }

    suspend fun logout() = dao.clearSession()
}
