package com.banklite.app

import com.banklite.app.seguridad.HashContrasena
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HashContrasenaTest {

    @Test
    fun aceptaCaracteresEspeciales() {
        listOf("Banca#2026", "Ñandú\$€2026", "p@ss~!¿?😀x", "  espacios  ").forEach { clave ->
            val sal = HashContrasena.generarSal()
            val hash = HashContrasena.derivar(clave.toCharArray(), sal)
            assertEquals(32, hash.size)
            assertTrue(HashContrasena.verificar(clave.toCharArray(), sal, hash))
        }
    }

    @Test
    fun rechazaContrasenaDistinta() {
        val sal = HashContrasena.generarSal()
        val hash = HashContrasena.derivar("Banca#2026".toCharArray(), sal)
        assertFalse(HashContrasena.verificar("Banca#2027".toCharArray(), sal, hash))
    }

    @Test
    fun mismaContrasenaConSalDistintaGeneraHashDistinto() {
        val clave = "Banca2026".toCharArray()
        val hash1 = HashContrasena.derivar(clave, HashContrasena.generarSal())
        val hash2 = HashContrasena.derivar(clave, HashContrasena.generarSal())
        assertNotEquals(hash1.toList(), hash2.toList())
    }
}
