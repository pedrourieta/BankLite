package com.banklite.app.seguridad

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object HashContrasena {

    private const val ALGORITMO = "PBKDF2WithHmacSHA256"
    private const val ITERACIONES = 120_000
    private const val LONGITUD_BITS = 256
    private const val LONGITUD_SAL = 16

    fun generarSal(): ByteArray = ByteArray(LONGITUD_SAL).also { SecureRandom().nextBytes(it) }

    fun derivar(clave: CharArray, sal: ByteArray): ByteArray {
        val spec = PBEKeySpec(clave, sal, ITERACIONES, LONGITUD_BITS)
        try {
            return SecretKeyFactory.getInstance(ALGORITMO).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    fun verificar(clave: CharArray, sal: ByteArray, hashEsperado: ByteArray): Boolean =
        MessageDigest.isEqual(derivar(clave, sal), hashEsperado)
}
