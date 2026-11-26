package com.banklite.app.datos

import android.content.Context
import android.content.SharedPreferences
import com.banklite.app.seguridad.CifradorSesion
import java.security.SecureRandom
import java.util.Base64

object Sesion {

    private const val CLAVE = "sesion_cifrada"
    private const val DURACION_MS = 15 * 60 * 1000L
    private val clavesAntiguas = arrayOf("usuario", "clave", "token", "activa")

    fun guardar(context: Context, usuario: String) {
        val expira = System.currentTimeMillis() + DURACION_MS
        val texto = usuario + "|" + generarToken() + "|" + expira
        preferencias(context).edit().putString(CLAVE, CifradorSesion.cifrar(texto)).apply()
    }

    fun usuarioActivo(context: Context): String? {
        val guardado = preferencias(context).getString(CLAVE, null) ?: return null
        val partes = try {
            CifradorSesion.descifrar(guardado).split("|")
        } catch (e: Exception) {
            emptyList()
        }
        if (partes.size == 3 && partes[2].toLong() > System.currentTimeMillis()) {
            return partes[0]
        }
        cerrar(context)
        return null
    }

    fun cerrar(context: Context) {
        preferencias(context).edit().remove(CLAVE).apply()
    }

    fun limpiarDatosAntiguos(context: Context) {
        val editor = preferencias(context).edit()
        for (clave in clavesAntiguas) {
            editor.remove(clave)
        }
        editor.apply()
    }

    private fun generarToken(): String {
        val bytes = ByteArray(32)
        SecureRandom().nextBytes(bytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }

    private fun preferencias(context: Context): SharedPreferences {
        return context.getSharedPreferences("sesion", Context.MODE_PRIVATE)
    }
}
