package com.banklite.app

import com.banklite.app.datos.RepositorioUsuarios
import com.banklite.app.logica.Autenticador
import com.banklite.app.logica.ResultadoLogin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AutenticadorTest {

    private var ahora = 0L
    private val autenticador = Autenticador(RepositorioUsuarios()) { ahora }

    @Test
    fun credencialesCorrectas() {
        assertEquals(ResultadoLogin.Exitoso("demo"), autenticador.iniciarSesion("demo", "Banca2026".toCharArray()))
    }

    @Test
    fun caracteresEspecialesNoProvocanCierre() {
        listOf("Banca#2026", "!@#\$%^&*()", "contraseña€", "~~~~~~~~", "😀😀😀😀😀").forEach {
            assertEquals(ResultadoLogin.CredencialesInvalidas, autenticador.iniciarSesion("demo", it.toCharArray()))
            ahora += 31_000
        }
    }

    @Test
    fun camposVaciosYFormato() {
        assertEquals(ResultadoLogin.CamposVacios, autenticador.iniciarSesion("", "Banca2026".toCharArray()))
        assertEquals(ResultadoLogin.CamposVacios, autenticador.iniciarSesion("demo", CharArray(0)))
        assertEquals(ResultadoLogin.FormatoInvalido, autenticador.iniciarSesion("demo", "abc".toCharArray()))
    }

    @Test
    fun bloqueaTrasCincoIntentosFallidos() {
        repeat(5) { autenticador.iniciarSesion("demo", "incorrecta".toCharArray()) }
        val resultado = autenticador.iniciarSesion("demo", "Banca2026".toCharArray())
        assertTrue(resultado is ResultadoLogin.Bloqueado)
        ahora += 30_000
        assertEquals(ResultadoLogin.Exitoso("demo"), autenticador.iniciarSesion("demo", "Banca2026".toCharArray()))
    }

    @Test
    fun limpiaLaContrasenaDeMemoria() {
        val clave = "Banca2026".toCharArray()
        autenticador.iniciarSesion("demo", clave)
        assertTrue(clave.all { it == '\u0000' })
    }
}
