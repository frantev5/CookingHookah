package com.example.practicafinalandroid.ui.recetario

import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.practicafinalandroid.datos.RepositorioRecetasPropias
import com.example.practicafinalandroid.ui.theme.TemaCookingHookah
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EditorMezclaTest {
    @get:Rule
    val pantalla = createComposeRule()

    private val idCuentaPrueba = "prueba-editor-${UUID.randomUUID()}"

    @After
    fun retirarRecetasDePrueba() = runBlocking {
        val contexto = InstrumentationRegistry.getInstrumentation().targetContext
        val repositorio = RepositorioRecetasPropias(contexto)
        repositorio.observarRecetas(idCuentaPrueba).first().forEach { receta ->
            repositorio.eliminar(idCuentaPrueba, receta.id)
        }
    }

    @Test
    fun creaEditaYBorraDesdeElRecetario() {
        pantalla.setContent {
            TemaCookingHookah {
                val navegacion = rememberNavController()
                NavHost(navegacion, startDestination = RUTA_RECETARIO) {
                    destinosRecetario(navegacion, idCuentaPrueba, favoritas = { emptyList() },
                        alAbrirFavorita = {}, alVolver = {})
                }
            }
        }

        esperarTexto("Nueva mezcla")
        pantalla.onNodeWithText("Nueva mezcla").performClick()
        pantalla.onNodeWithText("Nombre de la mezcla").performTextReplacement("Prueba frutal")
        pantalla.onNodeWithText("Frutal").performScrollTo().performClick()
        elegirProducto(1, "Forever Gold", "Wake Up")
        elegirProducto(2, "Dozaj", "R.I.P. Nairobi")
        escribirPorcentaje(1, "40")
        escribirPorcentaje(2, "50")
        pantalla.onNodeWithText("Guardar mezcla").performScrollTo().performClick()
        pantalla.onNodeWithText("Falta repartir 10 %.").assertExists()

        escribirPorcentaje(2, "60")
        pantalla.onNodeWithText("Guardar mezcla").performScrollTo().performClick()
        esperarTexto("Mis mezclas")
        esperarTexto("Prueba frutal")
        pantalla.onNodeWithText("40 % Forever Gold Wake Up · 60 % Dozaj R.I.P. Nairobi").assertExists()
        pantalla.onNodeWithContentDescription("Editar mezcla Prueba frutal").performClick()

        pantalla.onNodeWithText("Nombre de la mezcla").performTextReplacement("Frutal editada")
        pantalla.onNodeWithText("Guardar cambios").performScrollTo().performClick()
        esperarTexto("Mis mezclas")
        esperarTexto("Frutal editada")
        pantalla.onNodeWithContentDescription("Eliminar mezcla Frutal editada").performClick()
        pantalla.onNode(hasText("Eliminar") and hasClickAction() and hasAnyAncestor(isDialog())).performClick()
        esperarTexto("Todavía no has creado ninguna mezcla.")
    }

    private fun elegirProducto(numero: Int, marca: String, nombre: String) {
        pantalla.onNodeWithText("Producto $numero").performScrollTo().performTouchInput { click() }
        pantalla.onNode(hasText(nombre) and hasText(marca) and hasClickAction()).performScrollTo().performClick()
    }

    private fun escribirPorcentaje(numero: Int, porcentaje: String) {
        val campo = pantalla.onNodeWithText("Porcentaje $numero").performScrollTo()
        campo.performTextReplacement(porcentaje)
        campo.performImeAction()
    }

    private fun esperarTexto(texto: String) {
        pantalla.waitUntil(15_000) {
            pantalla.onAllNodesWithText(texto).fetchSemanticsNodes().isNotEmpty()
        }
    }
}
