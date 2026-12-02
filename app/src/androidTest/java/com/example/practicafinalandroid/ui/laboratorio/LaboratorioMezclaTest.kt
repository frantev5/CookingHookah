package com.example.practicafinalandroid.ui.laboratorio

import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.practicafinalandroid.R
import com.example.practicafinalandroid.datos.PerfilMezcla
import com.example.practicafinalandroid.datos.RecetaPropia
import com.example.practicafinalandroid.datos.RepositorioRecetasPropias
import com.example.practicafinalandroid.datos.SaborMezcla
import com.example.practicafinalandroid.datos.mezclasComunidad
import com.example.practicafinalandroid.datos.productosCatalogo
import com.example.practicafinalandroid.ui.recetario.RUTA_RECETARIO
import com.example.practicafinalandroid.ui.recetario.destinosRecetario
import com.example.practicafinalandroid.ui.theme.TemaCookingHookah
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LaboratorioMezclaTest {
    @get:Rule
    val pantalla = createComposeRule()

    private val contexto = InstrumentationRegistry.getInstrumentation().targetContext
    private val repositorio = RepositorioRecetasPropias(contexto)
    private val cuenta = "prueba-laboratorio-${UUID.randomUUID()}"
    // Compartir el identificador con una mezcla pública comprueba que la ruta respeta el origen.
    private val receta = RecetaPropia(
        id = mezclasComunidad.first().id,
        nombre = "Mezcla de laboratorio",
        perfiles = listOf(PerfilMezcla.FRUTAL),
        sabores = listOf(SaborMezcla(productosCatalogo[0], 35), SaborMezcla(productosCatalogo[1], 65))
    )

    @After
    fun retirarRecetaDePrueba() = runBlocking {
        repositorio.eliminar(cuenta, receta.id)
    }

    @Test
    fun muestraElNuevoRepartoAlReabrirLaMezclaPropia() {
        runBlocking { repositorio.guardar(cuenta, receta) }
        pantalla.setContent {
            TemaCookingHookah {
                val navegacion = rememberNavController()
                NavHost(navegacion, startDestination = RUTA_RECETARIO) {
                    destinosRecetario(
                        navegacion, cuenta, favoritas = { emptyList() },
                        alAbrirFavorita = {}, alVolver = {}
                    )
                }
            }
        }

        val abrir = contexto.getString(R.string.laboratorio_abrir_nombre, receta.nombre)
        esperar(hasContentDescription(abrir))
        pantalla.onNodeWithText(contexto.getString(PerfilMezcla.FRUTAL.nombre)).assertExists()
        pantalla.onNodeWithContentDescription(abrir).performClick()
        comprobarReparto(receta)
        pantalla.onNodeWithText(contexto.getString(R.string.laboratorio_volver)).performClick()
        esperar(hasContentDescription(abrir))

        val actualizada = receta.copy(
            sabores = listOf(receta.sabores[0].copy(porcentaje = 70), receta.sabores[1].copy(porcentaje = 30))
        )
        runBlocking { repositorio.guardar(cuenta, actualizada) }
        pantalla.onNodeWithContentDescription(abrir).performClick()
        comprobarReparto(actualizada)
        pantalla.onNodeWithText(contexto.getString(R.string.inicio_porcentaje, 35)).assertDoesNotExist()
    }

    private fun comprobarReparto(mezcla: RecetaPropia) {
        val reparto = mezcla.sabores.joinToString(". ") {
            contexto.getString(R.string.laboratorio_reparto_sabor, it.producto.marca, it.producto.nombre, it.porcentaje)
        }
        val grafico = contexto.getString(R.string.laboratorio_grafico_descripcion, mezcla.nombre, reparto)
        esperar(hasContentDescription(grafico))
        pantalla.onNodeWithText(mezcla.nombre).assertExists()
        mezcla.sabores.forEach { sabor ->
            pantalla.onNodeWithText(sabor.producto.nombre).assertExists()
            pantalla.onNodeWithText(contexto.getString(R.string.inicio_porcentaje, sabor.porcentaje)).assertExists()
        }
    }

    private fun esperar(condicion: SemanticsMatcher) {
        pantalla.waitUntil(15_000) {
            pantalla.onAllNodes(condicion).fetchSemanticsNodes().isNotEmpty()
        }
    }
}
