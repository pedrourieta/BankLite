package com.banklite.app

import com.banklite.app.seguridad.HashContrasena
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HashContrasenaTest {

    @Test
    fun aceptaCaracteresEspeciales() {
        val claves = arrayOf("Banca#2026", "Ñandú\$€2026", "p@ss~!¿?😀x", "  espacios  ")
        for (clave in claves) {
            val sal = HashContrasena.generarSal()
            val hash = HashContrasena.calcular(clave.toCharArray(), sal)
            assertTrue(HashContrasena.verificar(clave.toCharArray(), sal, hash))
        }
    }

    @Test
    fun rechazaContrasenaDistinta() {
        val sal = HashContrasena.generarSal()
        val hash = HashContrasena.calcular("Banca#2026".toCharArray(), sal)
        assertFalse(HashContrasena.verificar("Banca#2027".toCharArray(), sal, hash))
    }

    @Test
    fun mismaContrasenaConSalDistintaGeneraHashDistinto() {
        val hash1 = HashContrasena.calcular("Banca2026".toCharArray(), HashContrasena.generarSal())
        val hash2 = HashContrasena.calcular("Banca2026".toCharArray(), HashContrasena.generarSal())
        assertFalse(hash1.contentEquals(hash2))
    }
}
