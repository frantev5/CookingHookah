package com.example.practicafinalandroid.ui.laboratorio

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityOptionsCompat
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.practicafinalandroid.R
import com.example.practicafinalandroid.datos.FotosLaboratorio
import com.example.practicafinalandroid.ui.theme.TemaCookingHookah
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FotoLaboratorioUiTest {
    @get:Rule
    val pantalla = createComposeRule()

    private val contexto = InstrumentationRegistry.getInstrumentation().targetContext
    private val fotos = FotosLaboratorio(contexto)
    private val cuenta = "prueba-foto-ui-" + UUID.randomUUID()
    private val idMezcla = "receta-foto-ui-" + UUID.randomUUID()
    private val registro = RegistroCamaraDePrueba(contexto)
    private var navegacion: NavHostController? = null

    @After
    fun retirarFotosDePrueba() {
        try {
            pantalla.runOnIdle { navegacion?.popBackStack("inicio_prueba", false) }
            pantalla.waitForIdle()
        } finally {
            fotos.eliminarFotos(cuenta, true, idMezcla)
        }
    }

    @Test
    fun conservaLaFotoAlCancelarOSiFaltaCamaraYLaRecuperaAlReabrir() {
        val propietario = object : ActivityResultRegistryOwner {
            override val activityResultRegistry: ActivityResultRegistry = registro
        }
        pantalla.setContent {
            CompositionLocalProvider(LocalActivityResultRegistryOwner provides propietario) {
                TemaCookingHookah {
                    val control = rememberNavController()
                    SideEffect { navegacion = control }
                    NavHost(control, startDestination = "inicio_prueba") {
                        composable("inicio_prueba") {
                            Button(onClick = { control.navigate("foto_prueba") }) {
                                Text("Abrir foto de prueba")
                            }
                        }
                        composable("foto_prueba") {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(24.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Button(onClick = { control.popBackStack() }) {
                                    Text("Salir de prueba")
                                }
                                FotoLaboratorio(cuenta, esPropia = true, idMezcla = idMezcla)
                            }
                        }
                    }
                }
            }
        }

        val hacerFoto = contexto.getString(R.string.foto_hacer)
        val cambiarFoto = contexto.getString(R.string.foto_cambiar)
        val fotoGuardada = contexto.getString(R.string.foto_guardada)

        pantalla.onNodeWithText("Abrir foto de prueba").performClick()
        esperar(hasText(hacerFoto) and isEnabled())
        pantalla.onNodeWithText(hacerFoto).performClick()
        esperarRespuestaPendiente()
        pantalla.onNodeWithText(hacerFoto).assertIsNotEnabled()
        pantalla.runOnIdle { registro.responder(aceptada = true) }
        esperar(hasText(cambiarFoto) and isEnabled())
        comprobarImagenRoja(fotoGuardada)
        val original = checkNotNull(fotos.fotoActual(cuenta, true, idMezcla)).readBytes()

        pantalla.runOnIdle { registro.resultadoSiguiente = ResultadoSimulado.CANCELADA }
        pantalla.onNodeWithText(cambiarFoto).performClick()
        esperarRespuestaPendiente()
        pantalla.onNodeWithText(cambiarFoto).assertIsNotEnabled()
        pantalla.runOnIdle { registro.responder(aceptada = false) }
        esperar(hasText(contexto.getString(R.string.foto_cancelada)))
        esperar(hasText(cambiarFoto) and isEnabled())
        assertArrayEquals(original, checkNotNull(fotos.fotoActual(cuenta, true, idMezcla)).readBytes())
        comprobarImagenRoja(fotoGuardada)

        pantalla.runOnIdle { registro.resultadoSiguiente = ResultadoSimulado.SIN_CAMARA }
        pantalla.onNodeWithText(cambiarFoto).performClick()
        esperar(hasText(contexto.getString(R.string.foto_sin_camara)))
        pantalla.onNodeWithText(cambiarFoto).assertIsEnabled()
        assertArrayEquals(original, checkNotNull(fotos.fotoActual(cuenta, true, idMezcla)).readBytes())
        comprobarImagenRoja(fotoGuardada)

        pantalla.onNodeWithText("Salir de prueba").performClick()
        esperar(hasText("Abrir foto de prueba"))
        pantalla.onNodeWithContentDescription(fotoGuardada).assertDoesNotExist()
        pantalla.onNodeWithText("Abrir foto de prueba").performClick()
        esperar(hasText(cambiarFoto) and isEnabled())
        comprobarImagenRoja(fotoGuardada)
        assertArrayEquals(original, checkNotNull(fotos.fotoActual(cuenta, true, idMezcla)).readBytes())
        assertEquals(3, registro.lanzamientos.get())
    }

    private fun esperar(condicion: SemanticsMatcher) {
        pantalla.waitUntil(15_000) {
            pantalla.onAllNodes(condicion).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun esperarRespuestaPendiente() {
        pantalla.waitUntil(15_000) { registro.tieneRespuestaPendiente() }
    }

    private fun comprobarImagenRoja(descripcion: String) {
        esperar(hasContentDescription(descripcion))
        pantalla.onNodeWithContentDescription(descripcion).assertIsDisplayed()
        pantalla.waitUntil(15_000) {
            val pixeles = pantalla.onNodeWithContentDescription(descripcion).captureToImage().toPixelMap()
            val centro = pixeles[pixeles.width / 2, pixeles.height / 2]
            centro.red > 0.85f && centro.green < 0.15f && centro.blue < 0.15f
        }
    }
}

private enum class ResultadoSimulado { ACEPTADA, CANCELADA, SIN_CAMARA }

private class RegistroCamaraDePrueba(private val contexto: Context) : ActivityResultRegistry() {
    var resultadoSiguiente = ResultadoSimulado.ACEPTADA
    val lanzamientos = AtomicInteger()
    private val codigoPendiente = AtomicInteger(-1)

    override fun <I, O> onLaunch(
        requestCode: Int,
        contract: ActivityResultContract<I, O>,
        input: I,
        options: ActivityOptionsCompat?
    ) {
        check(contract is ActivityResultContracts.TakePicture)
        lanzamientos.incrementAndGet()
        if (resultadoSiguiente == ResultadoSimulado.SIN_CAMARA) {
            throw ActivityNotFoundException("No hay cámara en esta prueba.")
        }
        val uri = input as Uri
        val imagen = Bitmap.createBitmap(24, 16, Bitmap.Config.ARGB_8888)
        try {
            imagen.eraseColor(if (resultadoSiguiente == ResultadoSimulado.ACEPTADA) Color.RED else Color.BLUE)
            checkNotNull(contexto.contentResolver.openOutputStream(uri, "w")).use { salida ->
                assertTrue(imagen.compress(Bitmap.CompressFormat.JPEG, 95, salida))
            }
        } finally {
            imagen.recycle()
        }
        // El resultado se entrega más tarde desde el test, después de comprobar el estado ocupado.
        check(codigoPendiente.compareAndSet(-1, requestCode))
    }

    fun tieneRespuestaPendiente(): Boolean = codigoPendiente.get() != -1

    fun responder(aceptada: Boolean) {
        val codigo = codigoPendiente.getAndSet(-1)
        check(codigo >= 0)
        val resultado = if (aceptada) Activity.RESULT_OK else Activity.RESULT_CANCELED
        check(dispatchResult(codigo, resultado, null))
    }
}
