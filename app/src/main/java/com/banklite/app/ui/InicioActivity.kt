package com.banklite.app.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.banklite.app.R
import com.banklite.app.datos.Sesion

class InicioActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        protegerPantalla(this)

        val usuario = Sesion.usuarioActivo(this)
        if (usuario == null) {
            abrirLogin()
            return
        }

        setContentView(R.layout.activity_inicio)
        findViewById<TextView>(R.id.tvBienvenida).text = getString(R.string.msg_bienvenida, usuario)
        findViewById<Button>(R.id.btnSalir).setOnClickListener {
            Sesion.cerrar(this)
            abrirLogin()
        }
    }

    private fun abrirLogin() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}
