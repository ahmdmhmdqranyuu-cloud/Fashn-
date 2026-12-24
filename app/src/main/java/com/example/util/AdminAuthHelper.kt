package com.example.util

import android.os.SystemClock
import java.security.MessageDigest

object AdminAuthHelper {
    private const val SALT = "alfashn_v1_9b72"
    private const val EXPECTED_HASH_HEX = "8c0fd87fb4243b3e019236b3cd4cd3b423f27115cb7d6b7a69878e4bc96c578e"

    fun verifyPassword(input: String): Boolean {
        return verifyHash(input, EXPECTED_HASH_HEX)
    }

    fun hashSecret(input: String): String {
        val bytes = sha256Bytes("$SALT:$input")
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun verifyHash(input: String, expectedHashHex: String): Boolean {
        if (input.isEmpty() || expectedHashHex.length != 64) return false
        return try {
            val candidateBytes = sha256Bytes("$SALT:$input")
            val expectedBytes = hexToBytes(expectedHashHex)
            MessageDigest.isEqual(candidateBytes, expectedBytes)
        } catch (_: Exception) {
            false
        }
    }

    private fun sha256Bytes(value: String): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        return digest.digest(value.toByteArray(Charsets.UTF_8))
    }

    private fun hexToBytes(hex: String): ByteArray {
        val result = ByteArray(hex.length / 2)
        for (i in result.indices) {
            val high = hex[i * 2].digitToInt(16)
            val low = hex[i * 2 + 1].digitToInt(16)
            result[i] = ((high shl 4) + low).toByte()
        }
        return result
    }
}

/**
 * Requires two consecutive taps within [windowMs] before triggering an action.
 * A single tap never triggers the hidden admin panel.
 */
class DoubleTapDetector(
    private val windowMs: Long = 550L,
    private val clock: () -> Long = { SystemClock.elapsedRealtime() }
) {
    private var lastTapTimestampMs: Long = -windowMs - 1L

    fun onTap(): Boolean {
        val now = clock()
        val elapsed = now - lastTapTimestampMs
        return if (elapsed in 0L..windowMs) {
            lastTapTimestampMs = -windowMs - 1L
            true
        } else {
            lastTapTimestampMs = now
            false
        }
    }

    fun reset() {
        lastTapTimestampMs = -windowMs - 1L
    }
}
