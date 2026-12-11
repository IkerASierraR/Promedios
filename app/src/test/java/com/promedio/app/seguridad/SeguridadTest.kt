package com.promedio.app.seguridad

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/** Revisa lo que de verdad va en el APK de release: el manifest ya combinado con el de las librerías. */
class SeguridadTest {
    private val raiz = File(System.getProperty("promedio.raiz")!!)
    private val manifest = leer(File(System.getProperty("promedio.manifest")!!))
    private val aplicacion = manifest.hijos("application").single()

    @Test
    fun sinInternet() {
        val permisos = manifest.hijos("uses-permission").map { it.android("name") }
        assertFalse(permisos.toString(), "android.permission.INTERNET" in permisos)
        assertFalse(permisos.toString(), "android.permission.ACCESS_NETWORK_STATE" in permisos)
    }

    @Test
    fun soloSePidenLosPermisosConocidos() {
        val esperados = setOf(
            // WorkManager, para refrescar los widgets.
            "android.permission.WAKE_LOCK", "android.permission.RECEIVE_BOOT_COMPLETED", "android.permission.FOREGROUND_SERVICE",
            "com.promedio.app.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
        )
        assertEquals(esperados, manifest.hijos("uses-permission").map { it.android("name") }.toSet())
    }

    @Test
    fun sinCopiasDeSeguridad() {
        assertEquals("false", aplicacion.android("allowBackup"))
        assertEquals("@xml/backup_rules", aplicacion.android("fullBackupContent"))
        assertEquals("@xml/data_extraction_rules", aplicacion.android("dataExtractionRules"))

        val dominios = setOf(
            "root", "file", "database", "sharedpref", "external",
            "device_root", "device_file", "device_database", "device_sharedpref",
        )
        val reglas = leer(File(raiz, "app/src/main/res/xml/data_extraction_rules.xml"))
        val secciones = listOf(
            leer(File(raiz, "app/src/main/res/xml/backup_rules.xml")),
            reglas.hijos("cloud-backup").single(),
            reglas.hijos("device-transfer").single(),
        )
        secciones.forEach { s ->
            assertTrue("${s.tagName} no debe incluir nada", s.hijos("include").isEmpty())
            assertEquals(s.tagName, dominios, s.hijos("exclude").filter { it.getAttribute("path") == "." }.map { it.getAttribute("domain") }.toSet())
        }
    }

    @Test
    fun soloMainActivityEstaExportada() {
        val componentes = listOf("activity", "activity-alias", "service", "receiver", "provider").flatMap { aplicacion.hijos(it) }
        // Sin el atributo, Android exporta los que tienen intent-filter.
        val exportados = componentes.filter {
            it.android("exported") == "true" || (it.android("exported").isEmpty() && it.hijos("intent-filter").isNotEmpty())
        }
        assertEquals(listOf("com.promedio.app.MainActivity"), exportados.map { it.android("name") })
    }

    @Test
    fun elFileProviderSoloExponeLaFotoTemporal() {
        val proveedor = aplicacion.hijos("provider").single { it.android("name") == "androidx.core.content.FileProvider" }
        assertEquals("false", proveedor.android("exported"))
        assertEquals("@xml/rutas_fotos", proveedor.hijos("meta-data").single().android("resource"))
        val rutas = leer(File(raiz, "data/src/main/res/xml/rutas_fotos.xml"))
        val unica = rutas.todos().single()
        assertEquals("cache-path", unica.tagName)
        assertEquals("fotos/", unica.getAttribute("path"))
    }

    @Test
    fun releaseConR8YSinRegistros() {
        assertEquals("true", System.getProperty("promedio.minificado"))
        val reglas = File(raiz, "app/proguard-rules.pro").readText()
        assertTrue("-assumenosideeffects class android.util.Log" in reglas)

        val registro = Regex("""\bLog\.(v|d|i|w|e|wtf)\(|\bprint(ln)?\(|printStackTrace\(|System\.(out|err)\b""")
        val encontrados = listOf("app", "data", "domain", "widget").flatMap { m ->
            File(raiz, "$m/src/main").walk().filter { it.extension == "kt" || it.extension == "java" }
                .filter { registro.containsMatchIn(it.readText()) }.toList()
        }
        assertTrue("Código que escribe en logcat: $encontrados", encontrados.isEmpty())
    }

    private fun leer(archivo: File): Element =
        DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }.newDocumentBuilder().parse(archivo).documentElement

    private fun Element.todos(): List<Element> =
        (0 until childNodes.length).map { childNodes.item(it) }.filterIsInstance<Element>()

    private fun Element.hijos(etiqueta: String) = todos().filter { it.tagName == etiqueta }
    private fun Element.android(atributo: String): String = getAttributeNS("http://schemas.android.com/apk/res/android", atributo)
}
