package com.example.sleeptrack

import java.security.MessageDigest
import java.security.SecureRandom

object PinSecurity {

    private val random = SecureRandom()

    fun isValidPinFormat(pin: String): Boolean =
        Regex("""^\d{4}$""").matches(pin)

    fun generateSalt(): String {
        val bytes = ByteArray(16)
        random.nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun hashPin(pin: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest("$salt:$pin".toByteArray(Charsets.UTF_8))
        return hashBytes.joinToString("") { "%02x".format(it) }
    }

    fun verifyPin(inputPin: String, salt: String, expectedHash: String): Boolean {
        if (!isValidPinFormat(inputPin)) return false
        return hashPin(inputPin, salt) == expectedHash
    }
}