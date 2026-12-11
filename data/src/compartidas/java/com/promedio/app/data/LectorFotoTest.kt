package com.promedio.app.data

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.promedio.app.data.foto.LectorFoto
import com.promedio.app.domain.Escala
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Los archivos temporales de la cámara no sobreviven a la lectura, salga bien o mal. */
@RunWith(AndroidJUnit4::class)
class LectorFotoTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val foto = File(context.cacheDir, "fotos/foto.jpg")

    private fun leerYComprobar() {
        assertTrue(foto.exists())
        // En la PC no hay ML Kit: la lectura falla y aun así el archivo debe borrarse.
        runCatching {
            runBlocking {
                withTimeout(20_000) { LectorFoto(context).leer(Uri.fromFile(foto).toString(), Escala.PREDETERMINADA) }
            }
        }
        assertFalse("quedó la foto", foto.exists())
        assertFalse("quedó la carpeta", foto.parentFile!!.exists())
    }

    @Test
    fun seBorraUnaImagenLegible() {
        foto.parentFile!!.mkdirs()
        foto.outputStream().use {
            Bitmap.createBitmap(400, 300, Bitmap.Config.ARGB_8888).compress(Bitmap.CompressFormat.JPEG, 90, it)
        }
        leerYComprobar()
    }

    @Test
    fun seBorraTambienSiLaImagenNoSePuedeLeer() {
        foto.parentFile!!.mkdirs()
        foto.writeText("esto no es una imagen")
        leerYComprobar()
    }
}
