package com.upn.nutriupn.data.local

import java.security.MessageDigest
import java.security.SecureRandom

object Seguridad {
    fun generarSal(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.toHex()
    }

    fun hash(password: String, sal: String): String =
        MessageDigest.getInstance("SHA-256").digest((sal + password).toByteArray()).toHex()

    private fun ByteArray.toHex() = joinToString("") { "%02x".format(it) }
}
