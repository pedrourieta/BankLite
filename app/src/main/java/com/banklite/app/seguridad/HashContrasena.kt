package com.banklite.app.seguridad

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object HashContrasena {

    private const val ITERACIONES = 120000

    fun generarSal(): ByteArray {
        val sal = ByteArray(16)
        SecureRandom().nextBytes(sal)
        return sal
    }

    fun calcular(clave: CharArray, sal: ByteArray): ByteArray {
        val spec = PBEKeySpec(clave, sal, ITERACIONES, 256)
        val hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        spec.clearPassword()
        return hash
    }

    fun verificar(clave: CharArray, sal: ByteArray, hashGuardado: ByteArray): Boolean {
        return MessageDigest.isEqual(calcular(clave, sal), hashGuardado)
    }
}
