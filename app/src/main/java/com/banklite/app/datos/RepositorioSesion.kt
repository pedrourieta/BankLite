package com.banklite.app.datos

import android.content.SharedPreferences
import com.banklite.app.seguridad.Cifrador
import java.security.SecureRandom
import java.util.Base64

data class Sesion(val usuario: String, val token: String, val expira: Long)

class RepositorioSesion(
    private val prefs: SharedPreferences,
    private val cifrador: Cifrador
) {

    init {
        if (CLAVES_HEREDADAS.any(prefs::contains)) {
            prefs.edit().apply { CLAVES_HEREDADAS.forEach(::remove) }.apply()
        }
    }

    fun guardar(usuario: String, ahora: Long = System.currentTimeMillis()) {
        val token = ByteArray(32).also { SecureRandom().nextBytes(it) }
        val sesion = Sesion(usuario, Base64.getUrlEncoder().withoutPadding().encodeToString(token), ahora + DURACION_MS)
        val plano = listOf(sesion.usuario, sesion.token, sesion.expira).joinToString(SEPARADOR)
        prefs.edit().putString(CLAVE, cifrador.cifrar(plano)).apply()
    }

    fun obtener(ahora: Long = System.currentTimeMillis()): Sesion? {
        val guardado = prefs.getString(CLAVE, null) ?: return null
        val partes = runCatching { cifrador.descifrar(guardado).split(SEPARADOR) }.getOrNull()
        if (partes == null || partes.size != 3) {
            cerrar()
            return null
        }
        val sesion = Sesion(partes[0], partes[1], partes[2].toLong())
        return if (sesion.expira > ahora) sesion else null.also { cerrar() }
    }

    fun cerrar() {
        prefs.edit().remove(CLAVE).apply()
    }

    private companion object {
        const val CLAVE = "sesion_cifrada"
        const val SEPARADOR = "|"
        const val DURACION_MS = 15 * 60 * 1000L
        val CLAVES_HEREDADAS = listOf("usuario", "clave", "token", "activa")
    }
}
