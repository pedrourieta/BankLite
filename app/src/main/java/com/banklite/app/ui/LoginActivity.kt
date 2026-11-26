package com.banklite.app.ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.banklite.app.R
import com.banklite.app.datos.RepositorioSesion
import com.banklite.app.datos.RepositorioUsuarios
import com.banklite.app.logica.Autenticador
import com.banklite.app.logica.ResultadoLogin
import com.banklite.app.seguridad.CifradorSesion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginActivity : AppCompatActivity() {

    private val autenticador = Autenticador(RepositorioUsuarios())
    private lateinit var sesion: RepositorioSesion

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        protegerPantalla()
        setContentView(R.layout.activity_login)
        sesion = RepositorioSesion(getSharedPreferences("sesion", MODE_PRIVATE), CifradorSesion())

        val etUsuario = findViewById<EditText>(R.id.etUsuario)
        val etClave = findViewById<EditText>(R.id.etClave)
        val btnEntrar = findViewById<Button>(R.id.btnEntrar)
        val tvMensaje = findViewById<TextView>(R.id.tvMensaje)

        btnEntrar.setOnClickListener {
            val usuario = etUsuario.text.toString()
            val clave = extraerClave(etClave.text)
            etClave.text.clear()
            btnEntrar.isEnabled = false
            lifecycleScope.launch {
                val resultado = withContext(Dispatchers.Default) { autenticador.iniciarSesion(usuario, clave) }
                btnEntrar.isEnabled = true
                when (resultado) {
                    is ResultadoLogin.Exitoso -> abrirInicio(resultado.usuario)
                    is ResultadoLogin.Bloqueado -> tvMensaje.text = getString(R.string.msg_bloqueo, resultado.segundosRestantes)
                    ResultadoLogin.CamposVacios -> tvMensaje.setText(R.string.msg_campos_vacios)
                    ResultadoLogin.FormatoInvalido -> tvMensaje.setText(R.string.msg_formato)
                    ResultadoLogin.CredencialesInvalidas -> tvMensaje.setText(R.string.msg_credenciales)
                }
            }
        }
    }

    private fun extraerClave(texto: Editable): CharArray = CharArray(texto.length).also { texto.getChars(0, texto.length, it, 0) }

    private fun abrirInicio(usuario: String) {
        sesion.guardar(usuario)
        startActivity(Intent(this, InicioActivity::class.java))
        finish()
    }
}
