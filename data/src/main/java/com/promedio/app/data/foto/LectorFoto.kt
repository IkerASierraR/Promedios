package com.promedio.app.data.foto

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.core.content.FileProvider
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.promedio.app.domain.Escala
import com.promedio.app.domain.LectorDeFotos
import com.promedio.app.domain.LectorTabla
import com.promedio.app.domain.Palabra
import com.promedio.app.domain.UnidadLeida
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.hypot

/** Lee una tabla de notas de una imagen. Todo ocurre en el celular, sin internet. */
class LectorFoto @Inject constructor(@ApplicationContext private val context: Context) : LectorDeFotos {

    private val carpeta get() = File(context.cacheDir, "fotos")

    override fun uriParaCamara(): String {
        carpeta.mkdirs()
        return FileProvider.getUriForFile(context, "${context.packageName}.fotos", File(carpeta, "foto.jpg")).toString()
    }

    override suspend fun leer(uri: String, escala: Escala): List<UnidadLeida> = try {
        interpretar(Uri.parse(uri), escala)
    } finally {
        carpeta.deleteRecursively()
    }

    private suspend fun interpretar(uri: Uri, escala: Escala): List<UnidadLeida> = withContext(Dispatchers.Default) {
        val texto = reconocer(cargar(uri))
        val lineas = texto.textBlocks.flatMap { it.lines }
        val angulos = lineas.filter { it.text.length >= 5 }.map { it.angle }.sorted()
        val angulo = angulos.getOrNull(angulos.size / 2) ?: 0f
        LectorTabla.leer(lineas.flatMap { it.elements }.mapNotNull { it.aPalabra() }, escala, angulo)
    }

    private fun Text.Element.aPalabra(): Palabra? {
        val b = boundingBox ?: return null
        // En una foto inclinada la caja crece; las esquinas dan el alto real del texto.
        val alto = cornerPoints?.takeIf { it.size == 4 }
            ?.let { hypot((it[3].x - it[0].x).toFloat(), (it[3].y - it[0].y).toFloat()) }
            ?: b.height().toFloat()
        return Palabra(text, b.exactCenterX(), b.exactCenterY(), b.left.toFloat(), b.right.toFloat(), alto)
    }

    private suspend fun reconocer(bitmap: Bitmap): Text {
        val lector = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        return try {
            suspendCancellableCoroutine { cont ->
                lector.process(InputImage.fromBitmap(bitmap, 0))
                    .addOnSuccessListener { cont.resume(it) }
                    .addOnFailureListener { cont.resumeWithException(it) }
            }
        } finally {
            lector.close()
        }
    }

    /** Carga la imagen derecha y a un tamaño legible: las capturas pequeñas se amplían y las fotos enormes se reducen. */
    private fun cargar(uri: Uri): Bitmap {
        val cr = context.contentResolver
        fun abrir() = cr.openInputStream(uri) ?: throw IOException("No se pudo abrir la imagen")

        val medidas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        abrir().use { BitmapFactory.decodeStream(it, null, medidas) }
        val mayor = maxOf(medidas.outWidth, medidas.outHeight)
        if (mayor <= 0) throw IOException("Imagen no válida")

        var muestra = 1
        while (mayor / (muestra * 2) >= LADO_MAX) muestra *= 2
        val original = abrir().use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = muestra })
        } ?: throw IOException("Imagen no válida")

        val giro = runCatching { abrir().use { ExifInterface(it) } }.getOrNull()
            ?.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        val grados = when (giro) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        val escala = (LADO_MIN / maxOf(original.width, original.height)).coerceIn(1f, 3f)
        if (grados == 0f && escala == 1f) return original
        val matriz = Matrix().apply { postScale(escala, escala); postRotate(grados) }
        return Bitmap.createBitmap(original, 0, 0, original.width, original.height, matriz, true)
    }

    private companion object {
        const val LADO_MIN = 2600f
        const val LADO_MAX = 3000
    }
}
