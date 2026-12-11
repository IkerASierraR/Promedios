package com.promedio.app.ui.pantallas

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.promedio.app.BuildConfig
import com.promedio.app.R
import com.promedio.app.ui.componentes.IconoCuadro
import com.promedio.app.ui.componentes.Tarjeta
import com.promedio.app.ui.theme.EstiloNumero
import com.promedio.app.ui.theme.LocalColoresEstado

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcercaDeScreen(onVolver: () -> Unit) {
    val esquema = MaterialTheme.colorScheme
    val c = LocalColoresEstado.current
    Scaffold(
        containerColor = esquema.background,
        topBar = {
            TopAppBar(
                title = { Text("Acerca de", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = esquema.background),
            )
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // El mismo ícono del launcher: fondo y barras.
            Box(
                Modifier
                    .padding(top = 8.dp)
                    .size(96.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(colorResource(R.color.ic_launcher_background)),
                contentAlignment = Alignment.Center,
            ) {
                Image(painterResource(R.drawable.ic_launcher_foreground), null, Modifier.requiredSize(150.dp))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Versión ${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.bodyMedium.merge(EstiloNumero),
                    color = esquema.onSurfaceVariant,
                )
            }
            Text(
                "Calcula el promedio exacto de tus cursos y la nota que necesitas para aprobar.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            Box(
                Modifier.fillMaxWidth().background(c.tinta, RoundedCornerShape(28.dp)).padding(horizontal = 20.dp, vertical = 28.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text("Creado por pikerby7", style = MaterialTheme.typography.headlineSmall, color = c.sobreTinta)
            }
            Tarjeta {
                Row(Modifier.padding(16.dp)) {
                    IconoCuadro(Icons.Outlined.Lock, tamano = 40.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Tus datos solo se guardan en este celular", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "La app no usa internet ni hace copias de seguridad. Las fotos de notas se leen en el celular y " +
                                "la copia temporal se borra al terminar.",
                            style = MaterialTheme.typography.bodyMedium, color = esquema.onSurfaceVariant,
                        )
                        Text(
                            "Si desinstalas la app o cambias de celular, tus notas no se pueden recuperar.",
                            style = MaterialTheme.typography.bodyMedium, color = esquema.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
