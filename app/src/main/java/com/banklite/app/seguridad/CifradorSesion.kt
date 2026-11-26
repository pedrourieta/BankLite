package com.banklite.app.seguridad

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class CifradorSesion : Cifrador {

    private val almacen = KeyStore.getInstance(PROVEEDOR).apply { load(null) }

    override fun cifrar(texto: String): String {
        val cipher = Cipher.getInstance(TRANSFORMACION)
        cipher.init(Cipher.ENCRYPT_MODE, obtenerLlave())
        val cifrado = cipher.doFinal(texto.toByteArray(Charsets.UTF_8))
        return Base64.getEncoder().encodeToString(cipher.iv + cifrado)
    }

    override fun descifrar(texto: String): String {
        val datos = Base64.getDecoder().decode(texto)
        val cipher = Cipher.getInstance(TRANSFORMACION)
        val spec = GCMParameterSpec(BITS_ETIQUETA, datos, 0, LONGITUD_IV)
        cipher.init(Cipher.DECRYPT_MODE, obtenerLlave(), spec)
        val plano = cipher.doFinal(datos, LONGITUD_IV, datos.size - LONGITUD_IV)
        return String(plano, Charsets.UTF_8)
    }

    private fun obtenerLlave(): SecretKey {
        (almacen.getEntry(ALIAS, null) as? KeyStore.SecretKeyEntry)?.let { return it.secretKey }
        val generador = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, PROVEEDOR)
        generador.init(
            KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return generador.generateKey()
    }

    private companion object {
        const val PROVEEDOR = "AndroidKeyStore"
        const val ALIAS = "banklite_sesion"
        const val TRANSFORMACION = "AES/GCM/NoPadding"
        const val LONGITUD_IV = 12
        const val BITS_ETIQUETA = 128
    }
}
