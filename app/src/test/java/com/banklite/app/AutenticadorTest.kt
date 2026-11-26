package com.banklite.app

import com.banklite.app.logica.Autenticador
import com.banklite.app.logica.Resultado
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AutenticadorTest {

    private var ahora = 0L
    private val autenticador = Autenticador { ahora }

    @Test
    fun credencialesCorrectas() {
        assertEquals(Resultado.EXITOSO, autenticador.iniciarSesion("demo", "Banca2026".toCharArray()))
    }

    @Test
    fun caracteresEspecialesNoProvocanCierre() {
        val claves = arrayOf("Banca#2026", "!@#\$%^&*()", "contraseña€", "~~~~~~~~", "😀😀😀😀😀")
        for (clave in claves) {
            assertEquals(Resultado.INCORRECTO, autenticador.iniciarSesion("demo", clave.toCharArray()))
            ahora += 31000
        }
    }

    @Test
    fun camposVaciosYFormato() {
        assertEquals(Resultado.CAMPOS_VACIOS, autenticador.iniciarSesion("", "Banca2026".toCharArray()))
        assertEquals(Resultado.CAMPOS_VACIOS, autenticador.iniciarSesion("demo", CharArray(0)))
        assertEquals(Resultado.FORMATO_INVALIDO, autenticador.iniciarSesion("demo", "abc".toCharArray()))
    }

    @Test
    fun bloqueaTrasCincoIntentosFallidos() {
        for (i in 1..5) {
            autenticador.iniciarSesion("demo", "incorrecta".toCharArray())
        }
        assertEquals(Resultado.BLOQUEADO, autenticador.iniciarSesion("demo", "Banca2026".toCharArray()))
        ahora += 30000
        assertEquals(Resultado.EXITOSO, autenticador.iniciarSesion("demo", "Banca2026".toCharArray()))
    }

    @Test
    fun borraLaContrasenaDeMemoria() {
        val clave = "Banca2026".toCharArray()
        autenticador.iniciarSesion("demo", clave)
        assertTrue(clave.all { it == ' ' })
    }
}
