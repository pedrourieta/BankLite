package com.banklite.app.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.banklite.app.R
import com.banklite.app.datos.Sesion
import com.banklite.app.logica.Autenticador
import com.banklite.app.logica.Resultado

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        protegerPantalla(this)
        setContentView(R.layout.activity_login)
        Sesion.limpiarDatosAntiguos(this)

        val etUsuario = findViewById<EditText>(R.id.etUsuario)
        val etClave = findViewById<EditText>(R.id.etClave)
        val btnEntrar = findViewById<Button>(R.id.btnEntrar)
        val tvMensaje = findViewById<TextView>(R.id.tvMensaje)

        btnEntrar.setOnClickListener {
            val usuario = etUsuario.text.toString().trim()
            val clave = CharArray(etClave.length())
            etClave.text.getChars(0, clave.size, clave, 0)
            etClave.text.clear()
            btnEntrar.isEnabled = false

            Thread {
                val resultado = autenticador.iniciarSesion(usuario, clave)
                runOnUiThread {
                    btnEntrar.isEnabled = true
                    mostrarResultado(resultado, usuario, tvMensaje)
                }
            }.start()
        }
    }

    private fun mostrarResultado(resultado: Resultado, usuario: String, tvMensaje: TextView) {
        when (resultado) {
            Resultado.EXITOSO -> {
                Sesion.guardar(this, usuario)
                startActivity(Intent(this, InicioActivity::class.java))
                finish()
            }
            Resultado.CAMPOS_VACIOS -> tvMensaje.setText(R.string.msg_campos_vacios)
            Resultado.FORMATO_INVALIDO -> tvMensaje.setText(R.string.msg_formato)
            Resultado.INCORRECTO -> tvMensaje.setText(R.string.msg_credenciales)
            Resultado.BLOQUEADO -> tvMensaje.text = getString(R.string.msg_bloqueo, autenticador.segundosDeBloqueo())
        }
    }

    companion object {
        private val autenticador = Autenticador()
    }
}
