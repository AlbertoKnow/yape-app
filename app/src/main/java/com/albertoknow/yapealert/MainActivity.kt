package com.albertoknow.yapealert

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val prefs = getSharedPreferences("yapealert", Context.MODE_PRIVATE)
        val etToken = findViewById<EditText>(R.id.etToken)
        val etNegocio = findViewById<EditText>(R.id.etNegocio)
        val etDispositivo = findViewById<EditText>(R.id.etDispositivo)
        val tvEstado = findViewById<TextView>(R.id.tvTokenEstado)

        etToken.setText(prefs.getString("token", ""))
        etNegocio.setText(prefs.getString("negocio", ""))
        etDispositivo.setText(prefs.getString("dispositivo", ""))

        if (prefs.getString("token", "").isNullOrEmpty().not()) {
            tvEstado.text = "Configuración guardada"
        }

        findViewById<Button>(R.id.btnActivarPermiso).setOnClickListener {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }

        findViewById<Button>(R.id.btnGuardarToken).setOnClickListener {
            val token = etToken.text.toString().trim()
            if (token.isEmpty()) {
                tvEstado.text = "El token no puede estar vacío"
                return@setOnClickListener
            }
            prefs.edit()
                .putString("token", token)
                .putString("negocio", etNegocio.text.toString().trim())
                .putString("dispositivo", etDispositivo.text.toString().trim())
                .apply()
            tvEstado.text = "Configuración guardada"
        }
    }
}
