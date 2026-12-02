package com.example.practicafinalandroid.ui.inicio

import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.practicafinalandroid.ui.theme.TemaCookingHookah
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RecomendadorInicioTest {
    @get:Rule
    val pantalla = createComposeRule()

    @Test
    fun recomiendaPorTodasLasEtiquetasYConservaElCatalogo() {
        var idAbierto: String? = null
        pantalla.setContent {
            TemaCookingHookah {
                PantallaInicio(
                    correo = "prueba@example.com",
                    alCerrarSesion = {},
                    alAbrirMezcla = { idAbierto = it }
                )
            }
        }

        val buscar = "Buscar mezcla, marca o sabor"
        val sinEtiquetas = "Elige al menos una etiqueta para ver tus recomendaciones."
        mostrar(buscar).performTextReplacement("Adalya")
        mostrar(buscar).performImeAction()
        mostrar("Dulces").performClick()
        mostrar("1 mezcla").assertExists()
        mostrar("Angel Lips con piña").assertExists()

        mostrar("Recomiéndame una mezcla").performClick()
        mostrar(sinEtiquetas).assertExists()
        mostrar("Frutal").performClick()
        mostrar("Fresca").performClick()
        mostrar("2 mezclas recomendadas").assertExists()
        mostrar("Love 66 y Lady Killer").performClick()
        pantalla.runOnIdle { assertEquals("love-66-lady-killer", idAbierto) }

        mostrar("Dulce").performClick()
        mostrar("No hay mezclas con todas esas etiquetas. Quita o cambia una para probar otra combinación.").assertExists()
        pantalla.onNodeWithText("Love 66 y Lady Killer").assertDoesNotExist()
        mostrar("Dulce").performClick()
        mostrar("2 mezclas recomendadas").assertExists()
        mostrar("Love 66 y Lucid Dream").assertExists()
        mostrar("Quitar todas las etiquetas").performClick()
        mostrar(sinEtiquetas).assertExists()

        mostrar("Volver al catálogo").performClick()
        mostrar(buscar).assertExists()
        pantalla.onNode(hasSetTextAction() and hasText("Adalya")).assertExists()
        mostrar("1 mezcla").assertExists()
        mostrar("Angel Lips con piña").assertExists()
    }

    private fun mostrar(texto: String): SemanticsNodeInteraction {
        if (pantalla.onAllNodesWithText(texto).fetchSemanticsNodes().isEmpty()) {
            pantalla.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(texto))
        }
        return pantalla.onNodeWithText(texto)
    }
}
