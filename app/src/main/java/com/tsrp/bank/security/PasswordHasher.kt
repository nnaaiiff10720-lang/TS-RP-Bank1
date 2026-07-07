package com.tsrp.bank.security

import java.security.MessageDigest
import java.security.SecureRandom
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Salted SHA-256 password hasher. Sufficient for local-only credentials.
 * For real backend integration, replace with bcrypt/argon2 server-side.
 */
@Singleton
class PasswordHasher @Inject constructor() {

    private val rng = SecureRandom()

    fun hash(plain: String): String {
        val salt = ByteArray(SALT_LEN).also { rng.nextBytes(it) }
        val digest = digest(plain.toByteArray(), salt)
        return "v1$${toHex(salt)}$${toHex(digest)}"
    }

    fun verify(plain: String, stored: String): Boolean {
        if (!stored.startsWith("v1$")) return false
        val parts = stored.removePrefix("v1$").split("$")
        if (parts.size != 2) return false
        val salt = fromHex(parts[0])
        val expected = fromHex(parts[1])
        val candidate = digest(plain.toByteArray(), salt)
        return constantTimeEquals(expected, candidate)
    }

    private fun digest(payload: ByteArray, salt: ByteArray): ByteArray {
        val md = MessageDigest.getInstance("SHA-256")
        // Stretching: 10k rounds of sha256(salt || payload)
        var current = payload
        repeat(STRETCH_ROUNDS) {
            md.update(salt); md.update(current)
            current = md.digest()
        }
        return current
    }

    private fun toHex(bytes: ByteArray): String =
        bytes.joinToString("") { "%02x".format(it) }

    private fun fromHex(s: String): ByteArray =
        ByteArray(s.length / 2) { ((Character.digit(s[it * 2], 16) shl 4) + Character.digit(s[it * 2 + 1], 16)).toByte() }

    private fun constantTimeEquals(a: ByteArray, b: ByteArray): Boolean {
        if (a.size != b.size) return false
        var r = 0
        for (i in a.indices) r = r or (a[i].toInt() xor b[i].toInt())
        return r == 0
    }

    companion object {
        private const val SALT_LEN = 16
        private const val STRETCH_ROUNDS = 10_000
    }
}