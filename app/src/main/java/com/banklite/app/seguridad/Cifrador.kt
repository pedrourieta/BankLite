package com.banklite.app.seguridad

interface Cifrador {
    fun cifrar(texto: String): String
    fun descifrar(texto: String): String
}
