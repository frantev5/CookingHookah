package com.example.practicafinalandroid.datos

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.nio.file.attribute.FileTime
import java.security.MessageDigest
import java.util.UUID

class ProveedorCapturas : FileProvider()

class FotosLaboratorio(contexto: Context) {
    private val aplicacion = contexto.applicationContext
    private val autoridad = "${aplicacion.packageName}.fotoslaboratorio"
    private val capturas = File(aplicacion.cacheDir, "capturas_laboratorio")
    private val fotos = File(aplicacion.filesDir, "fotos_laboratorio")

    fun fotoActual(idUsuario: String, esPropia: Boolean, idMezcla: String): File? {
        val carpeta = carpetaMezcla(fotos, idUsuario, esPropia, idMezcla)
        return File(carpeta, "foto.jpg").takeIf { it.isFile }
    }

    fun prepararCaptura(idUsuario: String, esPropia: Boolean, idMezcla: String): String = synchronized(bloqueo) {
        val token = UUID.randomUUID().toString()
        val archivo = archivoCaptura(idUsuario, esPropia, idMezcla, token)
        Files.createDirectories(archivo.toPath().parent)
        Files.createFile(archivo.toPath())
        token
    }

    fun uriCaptura(idUsuario: String, esPropia: Boolean, idMezcla: String, token: String): Uri {
        val archivo = archivoCaptura(idUsuario, esPropia, idMezcla, token)
        if (!archivo.isFile) throw FileNotFoundException("Ya no está disponible la captura.")
        return FileProvider.getUriForFile(aplicacion, autoridad, archivo)
    }

    fun terminarCaptura(
        idUsuario: String,
        esPropia: Boolean,
        idMezcla: String,
        token: String,
        aceptada: Boolean
    ): File? = synchronized(bloqueo) {
        val captura = archivoCaptura(idUsuario, esPropia, idMezcla, token)
        val carpeta = carpetaMezcla(fotos, idUsuario, esPropia, idMezcla)
        val destino = File(carpeta, "foto.jpg")
        try {
            if (aceptada) {
                Files.createDirectories(carpeta.toPath())
                val copia = File.createTempFile("foto-", ".tmp", carpeta)
                try {
                    captura.copyTo(copia, overwrite = true)
                    comprobarImagen(copia)
                    // La ruta se conserva. La fecha distingue también dos fotos tomadas en el mismo instante.
                    val version = maxOf(System.currentTimeMillis(), destino.lastModified() + 1L)
                    Files.setLastModifiedTime(copia.toPath(), FileTime.fromMillis(version))
                    Files.move(copia.toPath(), destino.toPath(), StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING)
                } finally {
                    copia.delete()
                }
            }
            destino.takeIf { it.isFile }
        } finally {
            val uri = FileProvider.getUriForFile(aplicacion, autoridad, captura)
            aplicacion.revokeUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            captura.delete()
        }
    }

    fun eliminarFotos(idUsuario: String, esPropia: Boolean, idMezcla: String) = synchronized(bloqueo) {
        for (raiz in listOf(capturas, fotos)) {
            val carpeta = carpetaMezcla(raiz, idUsuario, esPropia, idMezcla)
            if (carpeta.exists() && !carpeta.deleteRecursively()) {
                throw IOException("No se pudieron eliminar las fotos de la mezcla.")
            }
        }
    }

    private fun archivoCaptura(idUsuario: String, esPropia: Boolean, idMezcla: String, token: String): File {
        require(UUID.fromString(token).toString() == token) { "Identificador de captura inválido." }
        return File(carpetaMezcla(capturas, idUsuario, esPropia, idMezcla), "$token.jpg")
    }

    private fun carpetaMezcla(raiz: File, idUsuario: String, esPropia: Boolean, idMezcla: String): File {
        val usuario = File(raiz, claveDirectorio(idUsuario))
        val tipo = File(usuario, if (esPropia) "propias" else "catalogo")
        return File(tipo, claveDirectorio(idMezcla))
    }

    private fun claveDirectorio(id: String): String {
        require(id.isNotBlank())
        val resumen = MessageDigest.getInstance("SHA-256").digest(id.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(resumen, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
    }

    private fun comprobarImagen(archivo: File) {
        val opciones = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(archivo.path, opciones)
        if (opciones.outWidth <= 0 || opciones.outHeight <= 0) throw IOException("La cámara no devolvió una imagen válida.")
        val ladoMayor = maxOf(opciones.outWidth, opciones.outHeight)
        opciones.inJustDecodeBounds = false
        opciones.inSampleSize = 1
        while (ladoMayor / opciones.inSampleSize > 512) opciones.inSampleSize *= 2
        val miniatura = BitmapFactory.decodeFile(archivo.path, opciones)
            ?: throw IOException("La captura no se puede leer.")
        miniatura.recycle()
    }

    private companion object {
        val bloqueo = Any()
    }
}
