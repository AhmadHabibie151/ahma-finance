package com.example.data.local

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom

object PasswordSecurity {
    private const val SALT_BYTES = 16

    fun generateSalt(): String {
        val bytes = ByteArray(SALT_BYTES)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun hashPassword(password: String, saltBase64: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(saltBase64.toByteArray(Charsets.UTF_8))
        val hashed = digest.digest(password.toByteArray(Charsets.UTF_8))
        return hashed.joinToString(separator = "") { "%02x".format(it) }
    }

    fun verifyPassword(password: String, saltBase64: String, expectedHashHex: String): Boolean {
        if (password.isEmpty() || saltBase64.isEmpty() || expectedHashHex.isEmpty()) return false
        val actual = hashPassword(password, saltBase64)
        return MessageDigest.isEqual(
            actual.toByteArray(Charsets.UTF_8),
            expectedHashHex.toByteArray(Charsets.UTF_8),
        )
    }
}
