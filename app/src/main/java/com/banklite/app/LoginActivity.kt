package com.banklite.app

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {

    var intentos = 0
    var ultimoUsuario = ""
    val USUARIO_DEMO = "demo"
    val CLAVE_DEMO = "Banca2026"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val etUsuario = findViewById<EditText>(R.id.etUsuario)
        val etClave = findViewById<EditText>(R.id.etClave)
        val btnEntrar = findViewById<Button>(R.id.btnEntrar)
        val tvMensaje = findViewById<TextView>(R.id.tvMensaje)

        btnEntrar.setOnClickListener {
            val usuario = etUsuario.text.toString()
            val clave = etClave.text.toString()
            Log.d("BankLite", "Intento de login: " + usuario + " / " + clave)
            if (usuario == "" || clave == "") {
                tvMensaje.text = "Llena todos los campos"
            } else {
                intentos = intentos + 1
                ultimoUsuario = usuario
                val claveCodificada = codificar(clave)
                val claveGuardada = codificar(CLAVE_DEMO)
                if (usuario == USUARIO_DEMO && claveCodificada == claveGuardada) {
                    val prefs = getSharedPreferences("sesion", MODE_PRIVATE)
                    val editor = prefs.edit()
                    editor.putString("usuario", usuario)
                    editor.putString("clave", clave)
                    editor.putString("token", "TKN-" + usuario + "-" + System.currentTimeMillis())
                    editor.putBoolean("activa", true)
                    editor.apply()
                    startActivity(Intent(this, InicioActivity::class.java))
                    finish()
                } else {
                    tvMensaje.text = "Usuario o contraseña incorrectos"
                }
            }
        }
    }

    fun codificar(texto: String): String {
        val tabla = IntArray(75)
        for (i in 0 until 75) {
            tabla[i] = (i * 7 + 3) % 75
        }
        var resultado = ""
        for (c in texto) {
            val indice = c.code - 48
            resultado = resultado + tabla[indice]
        }
        return resultado
    }

    fun validarFormato(texto: String): Boolean {
        var valido = true
        if (texto.length < 4) {
            valido = false
        }
        return valido
    }
}
