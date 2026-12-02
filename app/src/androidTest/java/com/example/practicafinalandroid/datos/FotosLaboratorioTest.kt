package com.example.practicafinalandroid.datos

import android.graphics.Bitmap
import android.graphics.Color
import androidx.core.content.FileProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.IOException
import java.util.UUID
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FotosLaboratorioTest {
    @Test
    fun conservaLaFotoAisladaYReemplazaSoloCapturasValidas() {
        val contexto = InstrumentationRegistry.getInstrumentation().targetContext
        val fotos = FotosLaboratorio(contexto)
        val cuenta = "prueba-${UUID.randomUUID()}"
        val otraCuenta = "$cuenta-otra"
        val idMezcla = "receta/con/barra"

        fun capturar(usuario: String, propia: Boolean, color: Int): String {
            val token = fotos.prepararCaptura(usuario, propia, idMezcla)
            val uri = fotos.uriCaptura(usuario, propia, idMezcla, token)
            assertEquals("content", uri.scheme)
            val imagen = Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888)
            try {
                imagen.eraseColor(color)
                contexto.contentResolver.openOutputStream(uri)!!.use { salida ->
                    assertTrue(imagen.compress(Bitmap.CompressFormat.JPEG, 95, salida))
                }
            } finally {
                imagen.recycle()
            }
            return token
        }

        try {
            val inicial = capturar(cuenta, true, Color.RED)
            assertTrue(runCatching { fotos.uriCaptura(otraCuenta, true, idMezcla, inicial) }.isFailure)
            assertNull(fotos.fotoActual(cuenta, true, idMezcla))
            val primera = fotos.terminarCaptura(cuenta, true, idMezcla, inicial, true)!!
            val original = primera.readBytes()
            val versionInicial = primera.lastModified()
            assertTrue(runCatching {
                FileProvider.getUriForFile(contexto, "${contexto.packageName}.fotoslaboratorio", primera)
            }.exceptionOrNull() is IllegalArgumentException)
            assertNull(fotos.fotoActual(otraCuenta, true, idMezcla))
            assertNull(fotos.fotoActual(cuenta, false, idMezcla))

            val cancelada = capturar(cuenta, true, Color.GREEN)
            val trasCancelar = fotos.terminarCaptura(cuenta, true, idMezcla, cancelada, false)!!
            assertArrayEquals(original, trasCancelar.readBytes())
            assertTrue(runCatching { fotos.uriCaptura(cuenta, true, idMezcla, cancelada) }.isFailure)

            val vacia = fotos.prepararCaptura(cuenta, true, idMezcla)
            assertTrue(runCatching {
                fotos.terminarCaptura(cuenta, true, idMezcla, vacia, true)
            }.exceptionOrNull() is IOException)
            assertArrayEquals(original, fotos.fotoActual(cuenta, true, idMezcla)!!.readBytes())

            val nueva = capturar(cuenta, true, Color.BLUE)
            val reemplazo = fotos.terminarCaptura(cuenta, true, idMezcla, nueva, true)!!
            assertEquals(primera, reemplazo)
            assertTrue(reemplazo.lastModified() > versionInicial)
            assertFalse(original.contentEquals(reemplazo.readBytes()))
            val alReabrir = FotosLaboratorio(contexto).fotoActual(cuenta, true, idMezcla)!!
            assertArrayEquals(reemplazo.readBytes(), alReabrir.readBytes())

            val catalogo = capturar(cuenta, false, Color.WHITE)
            val ajena = capturar(otraCuenta, true, Color.BLACK)
            val fotoCatalogo = fotos.terminarCaptura(cuenta, false, idMezcla, catalogo, true)!!
            val fotoAjena = fotos.terminarCaptura(otraCuenta, true, idMezcla, ajena, true)!!
            val pendiente = fotos.prepararCaptura(cuenta, true, idMezcla)

            fotos.eliminarFotos(cuenta, true, idMezcla)
            assertNull(fotos.fotoActual(cuenta, true, idMezcla))
            assertTrue(runCatching { fotos.uriCaptura(cuenta, true, idMezcla, pendiente) }.isFailure)
            assertTrue(fotoCatalogo.isFile && fotoAjena.isFile)
        } finally {
            fotos.eliminarFotos(cuenta, true, idMezcla)
            fotos.eliminarFotos(cuenta, false, idMezcla)
            fotos.eliminarFotos(otraCuenta, true, idMezcla)
        }
    }
}
