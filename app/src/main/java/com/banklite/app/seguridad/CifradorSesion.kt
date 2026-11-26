package com.banklite.app.seguridad

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

object CifradorSesion {

    private const val ALIAS = "banklite_sesion"
    private const val ALGORITMO = "AES/GCM/NoPadding"

    fun cifrar(texto: String): String {
        val cipher = Cipher.getInstance(ALGORITMO)
        cipher.init(Cipher.ENCRYPT_MODE, obtenerLlave())
        val cifrado = cipher.doFinal(texto.toByteArray())
        return Base64.getEncoder().encodeToString(cipher.iv + cifrado)
    }

    fun descifrar(texto: String): String {
        val datos = Base64.getDecoder().decode(texto)
        val iv = datos.copyOfRange(0, 12)
        val cifrado = datos.copyOfRange(12, datos.size)
        val cipher = Cipher.getInstance(ALGORITMO)
        cipher.init(Cipher.DECRYPT_MODE, obtenerLlave(), GCMParameterSpec(128, iv))
        return String(cipher.doFinal(cifrado))
    }

    // La llave se crea y se guarda dentro del Android Keystore; nunca sale del dispositivo.
    private fun obtenerLlave(): SecretKey {
        val almacen = KeyStore.getInstance("AndroidKeyStore")
        almacen.load(null)
        if (almacen.containsAlias(ALIAS)) {
            return almacen.getKey(ALIAS, null) as SecretKey
        }
        val spec = KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        val generador = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generador.init(spec)
        return generador.generateKey()
    }
}
