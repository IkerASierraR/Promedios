package com.promedio.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.promedio.app.ui.Acceso
import com.promedio.app.ui.PromedioAppUi
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    /** Acceso directo con el que se abrió la app, hasta que la interfaz lo atiende. */
    private var acceso by mutableStateOf<Acceso?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // Al recrearse la pantalla, el intent es el mismo: solo queda pendiente si no llegó a atenderse.
        acceso = if (savedInstanceState == null) Acceso.de(intent.action) else Acceso.de(savedInstanceState.getString(PENDIENTE))
        setContent { PromedioAppUi(acceso, onAccesoAtendido = { acceso = null }) }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(PENDIENTE, acceso?.accion)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        Acceso.de(intent.action)?.let { acceso = it }
    }

    private companion object {
        const val PENDIENTE = "acceso"
    }
}
