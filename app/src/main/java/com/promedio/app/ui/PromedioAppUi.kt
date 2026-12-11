package com.promedio.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.promedio.app.domain.Tema
import com.promedio.app.ui.pantallas.AcercaDeScreen
import com.promedio.app.ui.pantallas.AjustesScreen
import com.promedio.app.ui.pantallas.CicloScreen
import com.promedio.app.ui.pantallas.CursoScreen
import com.promedio.app.ui.pantallas.EvolucionCicloScreen
import com.promedio.app.ui.pantallas.EvolucionCursoScreen
import com.promedio.app.ui.pantallas.HistorialScreen
import com.promedio.app.ui.pantallas.PrimerArranqueScreen
import com.promedio.app.ui.pantallas.ResumenScreen
import com.promedio.app.ui.theme.PromedioTheme

object Rutas {
    const val INICIO = "inicio"
    const val HISTORIAL = "historial"
    const val AJUSTES = "ajustes"
    const val CURSO = "curso/{id}"
    const val CICLO = "ciclo/{id}"
    const val EVOLUCION = "evolucion"
    const val EVOLUCION_CICLO = "evolucion/ciclo/{id}"
    const val EVOLUCION_CURSO = "evolucion/curso/{id}"
    const val ACERCA_DE = "acerca-de"
    const val RESUMEN = "resumen/{id}"
    fun resumen(id: Long) = "resumen/$id"
    fun evolucionCiclo(id: Long) = "evolucion/ciclo/$id"
    fun evolucionCurso(id: Long) = "evolucion/curso/$id"
    fun curso(id: Long) = "curso/$id"
    fun ciclo(id: Long) = "ciclo/$id"
}

private data class Pestana(val ruta: String, val titulo: String, val icono: ImageVector, val iconoActivo: ImageVector)

private val PESTANAS = listOf(
    Pestana(Rutas.INICIO, "Inicio", Icons.Outlined.Home, Icons.Filled.Home),
    Pestana(Rutas.HISTORIAL, "Historial", Icons.Outlined.History, Icons.Filled.History),
    Pestana(Rutas.AJUSTES, "Ajustes", Icons.Outlined.Tune, Icons.Filled.Tune),
)

/** [acceso]: acceso directo por atender, o null. */
@Composable
fun PromedioAppUi(acceso: Acceso? = null, onAccesoAtendido: () -> Unit = {}) {
    val vm: AjustesViewModel = hiltViewModel()
    val ajustes by vm.ajustes.collectAsStateWithLifecycle()
    val a = ajustes

    PromedioTheme(tema = a?.tema ?: Tema.SISTEMA, colorDinamico = a?.colorDinamico ?: false) {
        when {
            a == null -> Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
            a.notaAprobatoriaMil == null -> PrimerArranqueScreen(onGuardar = { vm.guardarReglas(it) })
            else -> CompositionLocalProvider(LocalReglas provides a.reglas) {
                NavegacionPrincipal(acceso, onAccesoAtendido)
            }
        }
    }
}

@Composable
private fun NavegacionPrincipal(acceso: Acceso?, onAccesoAtendido: () -> Unit) {
    val nav = rememberNavController()
    val accesos: AccesosViewModel = hiltViewModel()
    var crearCiclo by rememberSaveable { mutableStateOf(false) }
    var agregarNota by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(acceso) {
        if (acceso == null) return@LaunchedEffect
        nav.navigate(Rutas.INICIO) {
            popUpTo(nav.graph.findStartDestination().id)
            launchSingleTop = true
        }
        agregarNota = false
        when {
            !accesos.hayCicloActivo() -> crearCiclo = true
            acceso == Acceso.AGREGAR_NOTA -> agregarNota = true
            acceso == Acceso.EVOLUCION -> nav.navigate(Rutas.EVOLUCION)
        }
        onAccesoAtendido()
    }
    val entrada by nav.currentBackStackEntryAsState()
    val destino = entrada?.destination
    val mostrarBarra = PESTANAS.any { p -> destino?.route == p.ruta }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (mostrarBarra) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                    PESTANAS.forEach { p ->
                        val seleccionada = destino?.hierarchy?.any { it.route == p.ruta } == true
                        NavigationBarItem(
                            selected = seleccionada,
                            onClick = {
                                nav.navigate(p.ruta) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(if (seleccionada) p.iconoActivo else p.icono, contentDescription = null) },
                            label = { Text(p.titulo) },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                            ),
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Rutas.INICIO,
            modifier = Modifier.padding(padding).consumeWindowInsets(padding),
        ) {
            composable(Rutas.INICIO) {
                CicloScreen(
                    cicloId = null,
                    crearCiclo = crearCiclo,
                    onCrearCicloAbierto = { crearCiclo = false },
                    onAbrirCurso = { nav.navigate(Rutas.curso(it)) },
                    onEvolucion = { nav.navigate(Rutas.EVOLUCION) },
                    onResumen = { nav.navigate(Rutas.resumen(it)) },
                )
            }
            composable(Rutas.HISTORIAL) {
                HistorialScreen(
                    onAbrirCiclo = { nav.navigate(Rutas.ciclo(it)) },
                    onResumen = { nav.navigate(Rutas.resumen(it)) },
                )
            }
            composable(Rutas.AJUSTES) { AjustesScreen(onAcercaDe = { nav.navigate(Rutas.ACERCA_DE) }) }
            composable(Rutas.ACERCA_DE) { AcercaDeScreen(onVolver = { nav.popBackStack() }) }
            composable(Rutas.CURSO, arguments = listOf(navArgument("id") { type = NavType.LongType })) { e ->
                val id = e.arguments!!.getLong("id")
                CursoScreen(
                    cursoId = id,
                    onEvolucion = { nav.navigate(Rutas.evolucionCurso(id)) },
                    onVolver = { nav.popBackStack() },
                )
            }
            composable(Rutas.RESUMEN, arguments = listOf(navArgument("id") { type = NavType.LongType })) { e ->
                ResumenScreen(e.arguments!!.getLong("id"), onListo = { nav.popBackStack() })
            }
            composable(Rutas.EVOLUCION) { EvolucionCicloScreen(cicloId = null, onVolver = { nav.popBackStack() }) }
            composable(Rutas.EVOLUCION_CICLO, arguments = listOf(navArgument("id") { type = NavType.LongType })) { e ->
                EvolucionCicloScreen(e.arguments!!.getLong("id"), onVolver = { nav.popBackStack() })
            }
            composable(Rutas.EVOLUCION_CURSO, arguments = listOf(navArgument("id") { type = NavType.LongType })) { e ->
                EvolucionCursoScreen(e.arguments!!.getLong("id"), onVolver = { nav.popBackStack() })
            }
            composable(Rutas.CICLO, arguments = listOf(navArgument("id") { type = NavType.LongType })) { e ->
                val id = e.arguments!!.getLong("id")
                CicloScreen(
                    cicloId = id,
                    onAbrirCurso = { nav.navigate(Rutas.curso(it)) },
                    onEvolucion = { nav.navigate(Rutas.evolucionCiclo(id)) },
                    onResumen = { nav.navigate(Rutas.resumen(it)) },
                    onVolver = { nav.popBackStack() },
                )
            }
        }
    }
    if (agregarNota) AgregarNotaSheet(accesos, onCerrar = { agregarNota = false })
}
