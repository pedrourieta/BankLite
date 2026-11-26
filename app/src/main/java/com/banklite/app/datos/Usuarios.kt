package com.banklite.app.datos

import com.banklite.app.seguridad.HashContrasena
import java.util.Base64

object Usuarios {

    private val nombres = arrayOf("demo")
    private val sales = arrayOf("U5J1nkzTqr2HjArcF9cRAg==")
    private val hashes = arrayOf("cfJLzqg/X6qqH9FcH6XPLZfGcvOHWT8w7xtC0lOqp3E=")

    fun verificar(usuario: String, clave: CharArray): Boolean {
        val i = nombres.indexOf(usuario)
        if (i == -1) {
            return false
        }
        val sal = Base64.getDecoder().decode(sales[i])
        val hash = Base64.getDecoder().decode(hashes[i])
        return HashContrasena.verificar(clave, sal, hash)
    }
}
