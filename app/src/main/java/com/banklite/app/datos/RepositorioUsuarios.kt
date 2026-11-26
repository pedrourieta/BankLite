package com.banklite.app.datos

import java.util.Base64

data class CuentaRegistrada(val usuario: String, val sal: ByteArray, val hash: ByteArray)

class RepositorioUsuarios {

    private val cuentas = listOf(
        CuentaRegistrada(
            usuario = "demo",
            sal = Base64.getDecoder().decode("U5J1nkzTqr2HjArcF9cRAg=="),
            hash = Base64.getDecoder().decode("cfJLzqg/X6qqH9FcH6XPLZfGcvOHWT8w7xtC0lOqp3E=")
        )
    )

    fun buscar(usuario: String): CuentaRegistrada? = cuentas.firstOrNull { it.usuario == usuario }
}
