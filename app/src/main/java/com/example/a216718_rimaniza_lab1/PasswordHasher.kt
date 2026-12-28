package com.example.a216718_rimaniza_lab1

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

internal object PasswordHasher {
    const val MODERN_ALGORITHM = "PBKDF2WithHmacSHA256"
    const val MODERN_ITERATIONS = 600_000
    // Android 24/25 have only the legacy PBKDF2-HMAC-SHA1 provider.
    const val LEGACY_ALGORITHM = "PBKDF2WithHmacSHA1"
    const val LEGACY_ITERATIONS = 1_400_000

    fun newSalt(): ByteArray = ByteArray(16).also { SecureRandom().nextBytes(it) }

    fun derive(password: String, salt: ByteArray, algorithm: String, iterations: Int): ByteArray {
        require(algorithm == MODERN_ALGORITHM || algorithm == LEGACY_ALGORITHM)
        require(iterations > 0)
        val chars = password.toCharArray()
        val spec = PBEKeySpec(chars, salt, iterations, 256)
        chars.fill('\u0000')
        return try {
            SecretKeyFactory.getInstance(algorithm).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    fun verify(password: String, expected: ByteArray, salt: ByteArray, algorithm: String, iterations: Int): Boolean {
        val candidate = derive(password, salt, algorithm, iterations)
        return try {
            MessageDigest.isEqual(expected, candidate)
        } finally {
            candidate.fill(0)
        }
    }
}
