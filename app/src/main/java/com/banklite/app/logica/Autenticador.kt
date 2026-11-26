package com.banklite.app.logica

import com.banklite.app.datos.RepositorioUsuarios
import com.banklite.app.seguridad.HashContrasena

sealed class ResultadoLogin {
    data class Exitoso(val usuario: String) : ResultadoLogin()
    object CamposVacios : ResultadoLogin()
    object FormatoInvalido : ResultadoLogin()
    object CredencialesInvalidas : ResultadoLogin()
    data class Bloqueado(val segundosRestantes: Long) : ResultadoLogin()
}

class Autenticador(
    private val usuarios: RepositorioUsuarios,
    private val reloj: () -> Long = System::currentTimeMillis
) {

    private var intentosFallidos = 0
    private var bloqueadoHasta = 0L

    fun iniciarSesion(usuario: String, clave: CharArray): ResultadoLogin {
        val ahora = reloj()
        if (ahora < bloqueadoHasta) return ResultadoLogin.Bloqueado((bloqueadoHasta - ahora + 999) / 1000)
        if (usuario.isBlank() || clave.isEmpty()) return ResultadoLogin.CamposVacios
        if (clave.size !in LONGITUD_MIN..LONGITUD_MAX) return ResultadoLogin.FormatoInvalido

        val cuenta = usuarios.buscar(usuario.trim())
        val valida = cuenta != null && HashContrasena.verificar(clave, cuenta.sal, cuenta.hash)
        clave.fill('\u0000')

        if (valida) {
            intentosFallidos = 0
            return ResultadoLogin.Exitoso(cuenta!!.usuario)
        }
        intentosFallidos++
        if (intentosFallidos >= MAX_INTENTOS) {
            intentosFallidos = 0
            bloqueadoHasta = ahora + BLOQUEO_MS
        }
        return ResultadoLogin.CredencialesInvalidas
    }

    private companion object {
        const val LONGITUD_MIN = 8
        const val LONGITUD_MAX = 64
        const val MAX_INTENTOS = 5
        const val BLOQUEO_MS = 30_000L
    }
}
