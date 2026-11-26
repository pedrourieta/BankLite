package com.banklite.app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class InicioActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inicio)

        val prefs = getSharedPreferences("sesion", MODE_PRIVATE)
        val usuario = prefs.getString("usuario", "")
        findViewById<TextView>(R.id.tvBienvenida).text = "Bienvenido, " + usuario

        findViewById<Button>(R.id.btnSalir).setOnClickListener {
            prefs.edit().clear().apply()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}
