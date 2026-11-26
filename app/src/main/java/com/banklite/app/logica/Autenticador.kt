package com.banklite.app.logica

import com.banklite.app.datos.Usuarios

enum class Resultado { EXITOSO, CAMPOS_VACIOS, FORMATO_INVALIDO, INCORRECTO, BLOQUEADO }

class Autenticador(private val reloj: () -> Long = { System.currentTimeMillis() }) {

    private val longitudMinima = 8
    private val longitudMaxima = 64
    private val maxIntentos = 5
    private val bloqueoMs = 30000L

    private var intentosFallidos = 0
    private var bloqueadoHasta = 0L

    fun iniciarSesion(usuario: String, clave: CharArray): Resultado {
        try {
            if (segundosDeBloqueo() > 0) return Resultado.BLOQUEADO
            if (usuario.isBlank() || clave.isEmpty()) return Resultado.CAMPOS_VACIOS
            if (clave.size < longitudMinima || clave.size > longitudMaxima) return Resultado.FORMATO_INVALIDO

            if (Usuarios.verificar(usuario.trim(), clave)) {
                intentosFallidos = 0
                return Resultado.EXITOSO
            }
            intentosFallidos++
            if (intentosFallidos >= maxIntentos) {
                intentosFallidos = 0
                bloqueadoHasta = reloj() + bloqueoMs
            }
            return Resultado.INCORRECTO
        } finally {
            clave.fill(' ')
        }
    }

    fun segundosDeBloqueo(): Long {
        val restante = bloqueadoHasta - reloj()
        return if (restante > 0) (restante + 999) / 1000 else 0
    }
}
