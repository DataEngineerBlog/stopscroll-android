package com.stopscroll.app.core.security

import java.security.MessageDigest

/**
 * Local-only SHA-256 PIN hasher for voluntary Strict Mode commitment locks.
 */
object PinHasher {
    private const val SALT = "stopscroll_local_salt_v1"

    fun hash(pin: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest("$SALT:$pin".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun verify(pin: String, storedHash: String): Boolean {
        if (storedHash.isBlank() || pin.length < 4) return false
        return hash(pin) == storedHash
    }
}
