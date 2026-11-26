package com.banklite.app.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.banklite.app.R
import com.banklite.app.datos.RepositorioSesion
import com.banklite.app.seguridad.CifradorSesion

class InicioActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        protegerPantalla()
        val sesion = RepositorioSesion(getSharedPreferences("sesion", MODE_PRIVATE), CifradorSesion())
        val activa = sesion.obtener()
        if (activa == null) {
            volverALogin()
            return
        }
        setContentView(R.layout.activity_inicio)
        findViewById<TextView>(R.id.tvBienvenida).text = getString(R.string.msg_bienvenida, activa.usuario)
        findViewById<Button>(R.id.btnSalir).setOnClickListener {
            sesion.cerrar()
            volverALogin()
        }
    }

    private fun volverALogin() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}
